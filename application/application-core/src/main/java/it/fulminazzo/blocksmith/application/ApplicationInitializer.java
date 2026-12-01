package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.dependency.ComponentDependency;
import it.fulminazzo.blocksmith.application.dependency.ComponentNodeDependency;
import it.fulminazzo.blocksmith.application.dependency.FieldOrMethodDependency;
import it.fulminazzo.blocksmith.reflect.Reflect;
import it.fulminazzo.blocksmith.reflect.ReflectException;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Initializes the application internal components and handles their lifecycle.
 * For internal use only.
 *
 * @see LifecycleApplication
 * @see ApplicationState
 */
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
final class ApplicationInitializer {
    static final @NotNull String DEPENDENCIES_FIELD_NAME = "dependsOn";

    final @NotNull LifecycleApplication application;
    final @NotNull Set<ComponentNode> componentNodes = new LinkedHashSet<>();
    final @NotNull Set<ComponentNode> initializedComponentNodes = new LinkedHashSet<>();

    @NotNull ApplicationState state = ApplicationState.CREATED;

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

        state = ApplicationState.INITIALIZING;
        final Map<String, ComponentNode> componentsMap = new HashMap<>();
        Set<ComponentNode> components = extractComponents(componentsMap);

        for (ComponentNode componentNode : componentsMap.values())
            populateComponentDependencies(componentNode, componentsMap);

        componentNodes.addAll(sortNodes(components));

        state = ApplicationState.INITIALIZED;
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

        state = ApplicationState.LOADING_COMPONENTS;
        ApplicationContext context = new ApplicationContext(application, new HashMap<>());
        for (ComponentNode componentNode : componentNodes) {
            ApplicationContext copy = createComponentContext(componentNode, context);
            componentNode.getLifecycleHooks().getOnStartup().execute(copy, componentNode);
            initializedComponentNodes.add(componentNode);
            context.addVariable(componentNode.getName(), componentNode.get());
        }

        state = ApplicationState.STARTING;
        application.onStartup();

        state = ApplicationState.STARTED;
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
                state = ApplicationState.STOPPING;
                application.onShutdown();
            } catch (ApplicationException e) {
                errors.add(e);
            }

        state = ApplicationState.UNLOADING_COMPONENTS;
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

        state = ApplicationState.INITIALIZED;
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

        for (Class<?> clazz = application.getClass(); !Object.class.equals(clazz); clazz = clazz.getSuperclass())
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
     * Attempts to extract the declared dependencies of the given application component annotation.
     * <br>
     * The function assumes that the annotation might have a {@link #DEPENDENCIES_FIELD_NAME} field
     * of type {@code String} or {@code String[]}.
     *
     * @param applicationComponent the component
     * @return the dependencies (or empty if the annotation did not have such field)
     * @throws ApplicationException if the field is present but of the wrong type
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
