package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.banner.BannerLines;
import it.fulminazzo.blocksmith.application.banner.BannerPhase;
import it.fulminazzo.blocksmith.application.banner.BannerPlaceholder;
import it.fulminazzo.blocksmith.application.banner.BannerPrinter;
import it.fulminazzo.blocksmith.application.dependency.ComponentDependency;
import it.fulminazzo.blocksmith.application.dependency.ComponentNodeDependency;
import it.fulminazzo.blocksmith.application.dependency.FieldOrMethodDependency;
import it.fulminazzo.blocksmith.reflect.Reflect;
import it.fulminazzo.blocksmith.reflect.ReflectException;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

/**
 * A manager for handling application lifecycle states correctly.
 * <br>
 * It covers:
 * <ul>
 *     <li><b>initialization</b> by discovering all the <b>component fields</b>
 *     (fields with special annotations, check {@link ExtensionAnnotationRegistry} for more)
 *     and ensuring all dependencies are valid and resolved;</li>
 *     <li><b>startup</b> by initializing all the
 *     previously found components and calling {@link LifecycleApplication#onStartup}
 *     to finish off the process;</li>
 *     <li><b>shutdown</b> by calling {@link LifecycleApplication#onShutdown}
 *     and then terminating all the initialized components
 *     through their respective lifecycle hooks.</li>
 * </ul>
 * This class is used as a <b>bridge</b> between a general platform entry point
 * and a Blocksmith {@link LifecycleApplication} instance.
 * It is also advised to use {@link DelegateApplication} so that the application class
 * only has to cover startup and shutdown logic, while the platform adapter provides
 * the necessary metadata.
 * <br>
 * For example, a <b>Bukkit plugin</b> can define:
 * <ul>
 *     <li>the application class:
 *     <pre>{@code
 *     public class MyApplication extends DelegateApplication {
 *         // components here
 *
 *         @Override
 *         public void onStartup() {
 *             // startup logic
 *         }
 *
 *         @Override
 *         public void onShutdown() {
 *             // shutdown logic
 *         }
 *
 *     }
 *     }</pre>
 *     </li>
 *     <li>the application delegate:
 *     <pre>{@code
 *     public class MyDelegate implements Application {
 *         private final Plugin plugin;
 *         private final org.slf4j.Logger logger = LoggerFactory.getLogger(MyDelegate.class);
 *
 *         public MyDelegate(Plugin plugin) {
 *             this.plugin = plugin;
 *         }
 *
 *         @Override
 *         public String getName() {
 *             return plugin.getName();
 *         }
 *
 *         @Override
 *         public String getVersion() {
 *             return plugin.getDescription().getVersion();
 *         }
 *
 *         @Override
 *         public File getDataFolder() {
 *             return plugin.getDataFolder();
 *         }
 *
 *         @Override
 *         public Logger getLogger() {
 *             return logger;
 *         }
 *
 *         @SuppressWarnings("unchecked")
 *         @Override
 *         public <H> H getHost() {
 *             return (H) plugin.getServer();
 *         }
 *
 *     }
 *     }</pre>
 *     </li>
 *     <li>the plugin entry point:
 *     <pre>{@code
 *     public class MyPlugin extends JavaPlugin {
 *         private final MyApplication application;
 *         private final ApplicationInitializer initializer;
 *
 *         public MyPlugin() {
 *             application = new MyApplication();
 *             application.setDelegate(new MyDelegate(this));
 *             initializer = new ApplicationInitializer(application);
 *         }
 *
 *         @Override
 *         public void onLoad() {
 *             try {
 *                 initializer.initialize();
 *             } catch (ApplicationException e) {
 *                 // handle accordingly
 *             }
 *         }
 *
 *         @Override
 *         public void onEnable() {
 *             try {
 *                 initializer.start();
 *             } catch (ApplicationException e) {
 *                 // handle accordingly
 *             }
 *         }
 *
 *         @Override
 *         public void onDisable() {
 *             try {
 *                 initializer.stop();
 *             } catch (ApplicationException e) {
 *                 // handle accordingly
 *             }
 *         }
 *
 *     }
 *     }</pre>
 *     </li>
 * </ul>
 * In this scenario, all lifecycle logic is ultimately delegated to the provided application.
 * <br>
 * <b>WARNING</b>: {@code MyApplication} needs a delegate, which this example provides through
 * {@link DelegateApplication#setDelegate(Application)}. {@code MyDelegate} uses a SLF4J logger from
 * {@code LoggerFactory}. To use the plugin actual {@link java.util.logging.Logger} instead,
 * it is possible to convert it to SLF4J with {@code org.slf4j.jul.JDK14LoggerAdapter}, provided by
 * {@code slf4j-jdk14}.
 * <br>
 * All the previous boilerplate code can be further optimized by using
 * {@code BukkitBlocksmithApplication} in the {@code application-bukkit} module.
 *
 * @see LifecycleApplication
 * @see DelegateApplication
 * @see ApplicationState
 */
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public final class ApplicationInitializer {
    static final @NotNull String DEPENDENCIES_FIELD_NAME = "dependsOn";

    private static final @NotNull Map<ApplicationState, BannerPhase> STATE_PHASE_ASSOCIATION;

    static {
        STATE_PHASE_ASSOCIATION = new EnumMap<>(ApplicationState.class);
        STATE_PHASE_ASSOCIATION.put(ApplicationState.LOADING_COMPONENTS, BannerPhase.INITIALIZATION);
        STATE_PHASE_ASSOCIATION.put(ApplicationState.STARTED, BannerPhase.STARTUP);
        STATE_PHASE_ASSOCIATION.put(ApplicationState.STOPPING, BannerPhase.SHUTDOWN);
    }

    final @NotNull LifecycleApplication application;
    final @NotNull Set<ComponentNode> componentNodes = new LinkedHashSet<>();
    final @NotNull Set<ComponentNode> initializedComponentNodes = new LinkedHashSet<>();

    @Getter
    final @NotNull BannerPrinter bannerPrinter;

    @NotNull ApplicationState state = ApplicationState.CREATED;

    long startupTime = -1;

    /**
     * Instantiates a new Application initializer.
     *
     * @param application the application to initialize
     */
    public ApplicationInitializer(final @NotNull LifecycleApplication application) {
        this.application = application;
        this.bannerPrinter = new BannerPrinter();
    }

    /**
     * Initializes the application internal components.
     * <br>
     * First it looks up all the available {@link ComponentNode}s,
     * then it resolves all the dependencies requested by each one
     * (ensuring they are valid and no circular dependencies are present);
     * finally it adds all the {@link ComponentNode}s to the {@link #componentNodes} set
     * in topological order (so that dependencies are loaded before nodes).
     * <br>
     * Requires the state to be {@link ApplicationState#CREATED}.
     *
     * @throws ApplicationException in case of any error during initialization
     */
    public void initialize() throws ApplicationException {
        checkState(ApplicationState.CREATED);

        setState(ApplicationState.INITIALIZING);

        final Map<String, ComponentNode> componentsMap = new HashMap<>();
        Set<ComponentNode> components = extractComponents(componentsMap);

        for (ComponentNode componentNode : componentsMap.values())
            populateComponentDependencies(componentNode, componentsMap);

        componentNodes.addAll(sortNodes(components));

        bannerPrinter
                .setPlaceholder("name", application::getName)
                .setPlaceholder("version", application::getVersion)
                .setPlaceholder("directory", application.getDataFolder()::getPath)
                .setPlaceholder(BannerPhase.STARTUP, "startup_time", () -> formatMillis(startupTime));
        for (BannerLines bannerLines : extractBannerLines(application.getClass())) {
            List<String> lines = Arrays.asList(bannerLines.lines());
            for (BannerPhase bannerPhase : bannerLines.phases())
                bannerPrinter.setLines(bannerPhase, lines);
        }
        extractPlaceholders();

        setState(ApplicationState.INITIALIZED);
    }

    /**
     * Starts the application.
     * <br>
     * First it loads and initializes all the components.
     * Then it calls {@link LifecycleApplication#onStartup()}.
     * <br>
     * Requires the state to be {@link ApplicationState#INITIALIZED}.
     *
     * @throws ApplicationException in case of any error
     */
    public void start() throws ApplicationException {
        checkState(ApplicationState.INITIALIZED);

        final long startTime = System.currentTimeMillis();

        setState(ApplicationState.LOADING_COMPONENTS);
        ApplicationContext context = new ApplicationContext(application, new HashMap<>());
        for (ComponentNode componentNode : componentNodes) {
            ApplicationContext copy = createComponentContext(componentNode, context);
            componentNode.getLifecycleHooks().getOnStartup().execute(copy, componentNode);
            initializedComponentNodes.add(componentNode);
            context.addVariable(componentNode.getName(), componentNode.get());
        }

        setState(ApplicationState.STARTING);
        application.onStartup();

        startupTime = System.currentTimeMillis() - startTime;

        setState(ApplicationState.STARTED);
    }

    /**
     * Stops the application.
     * <br>
     * If the application has been fully started, first it calls {@link LifecycleApplication#onShutdown()}.
     * Then it unloads the initialized components in reverse order.
     * <br>
     * Requires the state to be {@link ApplicationState#STARTED}, {@link ApplicationState#STARTING},
     * or {@link ApplicationState#LOADING_COMPONENTS}.
     *
     * @throws ApplicationException in case of any error during shutdown
     */
    public void stop() throws ApplicationException {
        checkState(ApplicationState.STARTED, ApplicationState.STARTING, ApplicationState.LOADING_COMPONENTS);

        final List<ApplicationException> errors = new ArrayList<>();

        if (state == ApplicationState.STARTED)
            try {
                setState(ApplicationState.STOPPING);
                application.onShutdown();
            } catch (ApplicationException e) {
                errors.add(e);
            }

        setState(ApplicationState.UNLOADING_COMPONENTS);
        ApplicationContext context = new ApplicationContext(application, new HashMap<>());
        initializedComponentNodes.forEach(f -> context.addVariable(f.getName(), f.get()));

        List<ComponentNode> components = new ArrayList<>(initializedComponentNodes);
        Collections.reverse(components);
        for (ComponentNode componentNode : components)
            try {
                final ApplicationContext copy;
                try {
                    copy = createComponentContext(componentNode, context);
                } catch (ApplicationException e) {
                    // If an exception occurs, it means something went wrong in the startup phase too.
                    // Do not rethrow the error, just ignore it
                    continue;
                }
                try {
                    componentNode.getLifecycleHooks().getOnShutdown().execute(copy, componentNode);
                } catch (ApplicationException e) {
                    errors.add(e);
                }
            } finally {
                initializedComponentNodes.remove(componentNode);
                context.removeVariable(componentNode.getName());
            }

        if (!errors.isEmpty()) {
            ApplicationException exception = new ApplicationException("Errors occurred during startup phase");
            errors.forEach(exception::addSuppressed);
            throw exception;
        }

        setState(ApplicationState.INITIALIZED);
    }

    /**
     * Checks if the application is initialized.
     *
     * @return {@code true} if the application is initialized, {@code false} otherwise
     */
    public boolean isInitialized() {
        return state == ApplicationState.INITIALIZED;
    }

    /**
     * Extracts all the {@link BannerPlaceholder}s fields and methods from the {@link #application} class
     * and its parents.
     * <br>
     * <b>Static</b> and <b>interface</b> components are <b>supported</b>.
     */
    void extractPlaceholders() {
        Reflect reflect = Reflect.on(application);
        for (Field field : reflect.getFields())
            for (BannerPlaceholder placeholder : field.getAnnotationsByType(BannerPlaceholder.class))
                for (BannerPhase phase : placeholder.phases())
                    bannerPrinter.setPlaceholder(
                            phase,
                            placeholder.value(),
                            () -> reflect.get(field).get()
                    );
        for (Method method : reflect.getMethods())
            for (BannerPlaceholder placeholder : method.getAnnotationsByType(BannerPlaceholder.class))
                for (BannerPhase phase : placeholder.phases())
                    bannerPrinter.setPlaceholder(
                            phase,
                            placeholder.value(),
                            () -> reflect.invoke(method).get()
                    );
    }

    /**
     * Attempts to extract fields as components from the {@link #application} class and its parents.
     *
     * @return the extracted components (first sorted by the parents and then by the field name)
     * @throws ApplicationException if a duplicate field name is found
     *                              or a field is annotated with more than one extension annotation
     */
    @NotNull Set<ComponentNode> extractComponents(
            final @NotNull Map<String, ComponentNode> componentsMap
    ) throws ApplicationException {
        Set<ComponentNode> nodes = new LinkedHashSet<>();

        Deque<Collection<ComponentNode>> levels = new ArrayDeque<>();

        for (Class<?> clazz = application.getClass();
                clazz != null && !Object.class.equals(clazz);
                clazz = clazz.getSuperclass())
            levels.addFirst(extractComponents(clazz, componentsMap));

        levels.forEach(nodes::addAll);

        return nodes;
    }

    /**
     * Attempts to extract components as components from the given application class.
     * <br>
     * A field is only considered a component if it is annotated with an extension annotation
     * (an annotation registered in {@link ExtensionAnnotationRegistry}).
     * A component can have only <b>one extension annotation</b>.
     *
     * @param applicationClass the application class to look into
     * @param components       a map containing the currently extracted components.
     *                         It is used to avoid repetition of field names across parents and children
     * @return the extracted components sorted by the field name
     * @throws ApplicationException if a duplicate field name is found
     *                              or a field is annotated with more than one extension annotation
     */
    @NotNull Set<ComponentNode> extractComponents(
            final @NotNull Class<?> applicationClass,
            final @NotNull Map<String, ComponentNode> components
    ) throws ApplicationException {
        Set<ComponentNode> nodes = new TreeSet<>(Comparator.comparing(ComponentNode::getName));
        for (Field field : Reflect.on(applicationClass).getInstanceFields()) {
            List<Annotation> annotations = Arrays.stream(field.getAnnotations())
                    .filter(a -> ExtensionAnnotationRegistry.isRegistered(a.annotationType()))
                    .collect(Collectors.toList());
            if (!annotations.isEmpty()) {
                final String fieldName = field.getName();
                if (annotations.size() > 1)
                    throw new ApplicationException(
                            "Found more than one extension annotation on field '%s', "
                                    + "but only one annotation per field is allowed",
                            fieldName
                    );
                else if (components.containsKey(fieldName))
                    throw new ApplicationException(
                            "Found duplicate field '%s' in class %s. Component names must be unique",
                            fieldName, applicationClass.getTypeName()
                    );
                else {
                    Annotation annotation = annotations.get(0);
                    ComponentNode componentNode = ComponentNode.builder()
                            .annotation(annotation)
                            .field(field)
                            .application(application)
                            .lifecycleHooks(ExtensionAnnotationRegistry.getHooks(annotation.annotationType()))
                            .build();
                    components.put(fieldName, componentNode);
                    nodes.add(componentNode);
                }
            }
        }
        return nodes;
    }

    /**
     * Populates the dependencies of the given component node.
     *
     * @param componentNode the component node
     * @param componentsMap a map containing all the currently available components per name
     * @throws ApplicationException in case of any error (dependency not found, invalid path...)
     */
    void populateComponentDependencies(
            final @NotNull ComponentNode componentNode,
            final @NotNull Map<String, ComponentNode> componentsMap
    ) throws ApplicationException {
        for (String dependency : extractDependencies(componentNode)) {
            String name;
            String path;
            int index = dependency.indexOf('.');
            if (index == -1) {
                name = dependency;
                path = "";
            } else {
                name = dependency.substring(0, index);
                path = dependency.substring(index + 1);
            }
            ComponentNode dependencyNode = componentsMap.get(name);
            if (dependencyNode == null)
                addComponentDependency(componentNode, new FieldOrMethodDependency(dependency, application), dependency);
            else addComponentDependency(componentNode, dependencyNode, dependency, path);
        }
    }

    /**
     * Sets the state of the application.
     * Prints the banner lines related to the current state (if a {@link BannerPhase} is associated to it).
     *
     * @param state the state
     */
    void setState(final @NotNull ApplicationState state) {
        this.state = state;
        BannerPhase bannerPhase = STATE_PHASE_ASSOCIATION.get(state);
        if (bannerPhase != null)
            bannerPrinter.printLines(application.getLogger(), bannerPhase);
    }

    private void checkState(final ApplicationState @NotNull ... states) throws ApplicationException {
        if (!List.of(states).contains(state))
            throw new ApplicationException(
                    "The application is currently in state %s, "
                            + "but expected it to be in one of the following states: %s",
                    state,
                    Arrays.stream(states).map(ApplicationState::name).collect(Collectors.joining(", "))
            );
    }

    /**
     * Extracts {@link BannerLines} annotation from the given type, its superclasses and interfaces.
     *
     * @param type the type
     * @return the banner lines (not repeated)
     */
    static @NotNull Set<BannerLines> extractBannerLines(final @NotNull Class<?> type) {
        Set<BannerLines> bannerLines = new HashSet<>();
        for (Class<?> clazz = type; clazz != null && !Object.class.equals(clazz); clazz = clazz.getSuperclass()) {
            bannerLines.addAll(List.of(clazz.getAnnotationsByType(BannerLines.class)));
            for (Class<?> i : clazz.getInterfaces()) bannerLines.addAll(extractBannerLines(i));
        }
        return bannerLines;
    }

    /**
     * Attempts to extract the declared dependencies of the given application component annotation.
     * <br>
     * The function assumes that the annotation might have an element named
     * {@link #DEPENDENCIES_FIELD_NAME}
     * of type {@code String} or {@code String[]}.
     *
     * @param applicationComponent the component
     * @return the dependencies (or empty if the annotation has no such element)
     * @throws ApplicationException if the element is present but has the wrong type
     */
    static @NotNull List<String> extractDependencies(
            final @NotNull ApplicationComponent applicationComponent
    ) throws ApplicationException {
        Reflect annotation = Reflect.on((Annotation) applicationComponent.getAnnotation());
        final Method dependsOn;
        try {
            dependsOn = annotation.getMethod(DEPENDENCIES_FIELD_NAME);
        } catch (ReflectException e) {
            return Collections.emptyList();
        }
        Object raw = annotation.invoke(dependsOn).get();
        if (raw instanceof String[]) return Arrays.asList((String[]) raw);
        else if (raw instanceof String) return Collections.singletonList(raw.toString());
        else throw new ApplicationException(
                    "Invalid %s type for annotation %s in component '%s': "
                            + "expected either String or String array but got %s",
                    DEPENDENCIES_FIELD_NAME,
                    annotation.getType().getTypeName(),
                    applicationComponent.getName(),
                    raw.getClass().getTypeName()
            );
    }

    /**
     * Creates a new application context for the given component node.
     * <br>
     * The context will created based on the given base context,
     * setting all the variables required by the component node dependencies
     * to their respective current values.
     *
     * @param componentNode the component node
     * @param baseContext   the base context
     * @return the new application context
     * @throws ApplicationException if an error occurs while creating the context
     */
    static @NotNull ApplicationContext createComponentContext(
            final @NotNull ComponentNode componentNode,
            final @NotNull ApplicationContext baseContext
    ) throws ApplicationException {
        ApplicationContext copy = baseContext.copy();
        for (Map.Entry<String, ComponentDependency> entry : componentNode.getDependencies().entrySet())
            copy.addVariable(entry.getKey(), entry.getValue().get());
        return copy;
    }

    /**
     * Sorts the nodes in topological order based on their dependencies.
     *
     * @param nodes the set of nodes to sort
     * @return the sorted set of nodes
     * @throws ApplicationException if a circular dependency is detected
     */
    static @NotNull Set<ComponentNode> sortNodes(final @NotNull Set<ComponentNode> nodes) throws ApplicationException {
        final Set<ComponentNode> sortedNodes = new LinkedHashSet<>();
        final Map<ComponentNode, VisitState> nodeStates = new HashMap<>();
        nodes.forEach(n -> nodeStates.put(n, VisitState.WHITE));
        for (ComponentNode node : nodes) sortSingleNode(nodeStates, sortedNodes, node);
        return sortedNodes;
    }

    /**
     * Formats the given time.
     *
     * @param time the time (in milliseconds)
     * @return the time (in {@code seconds.milliseconds})
     */
    static @NotNull String formatMillis(final long time) {
        if (time < 0) return "N/A";
        long seconds = time / 1000;
        int millis = (int) (time % 1000);
        if (millis == 0) return String.valueOf(seconds);

        String frac = String.format("%03d", millis);
        if (millis % 10 == 0 && millis % 100 != 0)
            frac = frac.substring(0, 2);
        return seconds + "." + frac;
    }

    /**
     * Adds the given component dependency to the target component node.
     *
     * @param target     the target component node
     * @param dependency the dependency
     * @param fullPath   the full path of the dependency
     * @throws ApplicationException if the path is invalid (no such field or method found)
     */
    static void addComponentDependency(
            final @NotNull ComponentNode target,
            final @NotNull ComponentDependency dependency,
            final @NotNull String fullPath
    ) throws ApplicationException {
        target.addDependency(fullPath, dependency);
        dependency.resolve();
    }

    /**
     * Adds the given component dependency to the target component node.
     *
     * @param target         the target component node
     * @param dependencyNode the dependency component node
     * @param fullPath       the full path of the dependency
     * @param path           the path of the dependency (without its component name)
     * @throws ApplicationException if the path is invalid (no such field or method found)
     */
    static void addComponentDependency(
            final @NotNull ComponentNode target,
            final @NotNull ComponentNode dependencyNode,
            final @NotNull String fullPath,
            final @NotNull String path
    ) throws ApplicationException {
        ComponentNodeDependency dependency = new ComponentNodeDependency(path, dependencyNode);
        addComponentDependency(target, dependency, fullPath);
    }

    private static void sortSingleNode(
            final @NotNull Map<ComponentNode, VisitState> nodeStates,
            final @NotNull Set<ComponentNode> sortedNodes,
            final @NotNull ComponentNode componentNode
    ) throws ApplicationException {
        VisitState visitState = nodeStates.get(componentNode);
        if (visitState == VisitState.BLACK) return;
        else if (visitState == VisitState.GRAY)
            throw new ApplicationException(
                    "Circular dependency detected for component '%s': a component cannot depend on itself",
                    componentNode.getName()
            );
        nodeStates.put(componentNode, VisitState.GRAY);
        for (ComponentNodeDependency dependency : componentNode.getNodeDependencies())
            sortSingleNode(nodeStates, sortedNodes, dependency.getComponentNode());
        sortedNodes.add(componentNode);
        nodeStates.put(componentNode, VisitState.BLACK);
    }

    private enum VisitState {
        WHITE, GRAY, BLACK

    }

}
