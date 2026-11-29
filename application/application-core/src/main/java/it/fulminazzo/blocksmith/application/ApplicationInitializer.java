package it.fulminazzo.blocksmith.application;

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

//TODO: documentation
//TODO: implement initialize
//TODO: test start
//TODO: test stop
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
final class ApplicationInitializer {
    static final @NotNull String DEPENDENCIES_FIELD_NAME = "dependsOn";

    final @NotNull BlocksmithApplication application;
    final @NotNull Set<FieldNode> fieldNodes = new LinkedHashSet<>();
    final @NotNull Set<FieldNode> initializedFieldNodes = new LinkedHashSet<>();

    @NotNull ApplicationState state = ApplicationState.CREATED;

    public void initialize() {

    }

    public void start() throws ApplicationException {
        checkState(ApplicationState.INITIALIZED);

        state = ApplicationState.LOADING_COMPONENTS;
        ApplicationContext context = new ApplicationContext(application, new HashMap<>());
        for (FieldNode fieldNode : fieldNodes) {
            ApplicationContext copy = createFieldContext(fieldNode, context);
            fieldNode.getLifecycleHooks().getOnStartup().execute(copy, fieldNode);
            initializedFieldNodes.add(fieldNode);
            context.addVariable(fieldNode.getName(), fieldNode.get());
        }

        state = ApplicationState.STARTING;
        application.onStartup();

        state = ApplicationState.STARTED;
    }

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
        initializedFieldNodes.forEach(f -> context.addVariable(f.getName(), f.get()));

        List<FieldNode> fields = new ArrayList<>(initializedFieldNodes);
        Collections.reverse(fields);
        for (FieldNode fieldNode : fields)
            try {
                final ApplicationContext copy;
                try {
                    copy = createFieldContext(fieldNode, context);
                } catch (ApplicationException e) {
                    // If an exception occurs, it means something went wrong in the startup phase too.
                    // Do not rethrow the error, just ignore it
                    continue;
                }
                try {
                    fieldNode.getLifecycleHooks().getOnShutdown().execute(copy, fieldNode);
                } catch (ApplicationException e) {
                    errors.add(e);
                }
            } finally {
                initializedFieldNodes.remove(fieldNode);
                context.removeVariable(fieldNode.getName());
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
     * @return the extracted fields (first sorted by the parents and then by the field name)
     * @throws ApplicationException if a duplicate field name is found
     *                              or a field is annotated with more than one extension annotation
     */
    @NotNull Set<FieldNode> extractFields(final @NotNull Map<String, FieldNode> fieldsMap) throws ApplicationException {
        Set<FieldNode> nodes = new LinkedHashSet<>();

        Deque<Collection<FieldNode>> levels = new ArrayDeque<>();

        for (Class<?> clazz = application.getClass(); !Object.class.equals(clazz); clazz = clazz.getSuperclass())
            levels.addFirst(extractFields(clazz, fieldsMap));

        levels.forEach(nodes::addAll);

        return nodes;
    }

    /**
     * Attempts to extract fields as components from the given application class.
     * <br>
     * A field is only considered a component if it is annotated with an extension annotation
     * (an annotation registered in {@link ExtensionAnnotationRegistry}).
     * A component can have only <b>one extension annotation</b>.
     *
     * @param applicationClass the application class to look into
     * @param fields           a map containing the currently extracted fields.
     *                         It is used to avoid repetition of field names across parents and children
     * @return the extracted fields sorted by the field name
     * @throws ApplicationException if a duplicate field name is found
     *                              or a field is annotated with more than one extension annotation
     */
    @NotNull Set<FieldNode> extractFields(
            final @NotNull Class<?> applicationClass,
            final @NotNull Map<String, FieldNode> fields
    ) throws ApplicationException {
        Set<FieldNode> nodes = new TreeSet<>(Comparator.comparing(FieldNode::getName));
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
                else if (fields.containsKey(fieldName))
                    throw new ApplicationException(
                            "Found duplicate field '%s' in class %s. Component names must be unique",
                            fieldName, applicationClass.getTypeName()
                    );
                else {
                    Annotation annotation = annotations.get(0);
                    FieldNode fieldNode = FieldNode.builder()
                            .annotation(annotation)
                            .field(field)
                            .application(application)
                            .lifecycleHooks(ExtensionAnnotationRegistry.getHooks(annotation.annotationType()))
                            .build();
                    fields.put(fieldName, fieldNode);
                    nodes.add(fieldNode);
                }
            }
        }
        return nodes;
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
        Reflect annotation = Reflect.on(applicationComponent.getAnnotation());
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
     * Creates a new application context for the given field node.
     * <br>
     * The context will created based on the given base context,
     * setting all the variables required by the field node dependencies
     * to their respective current values.
     *
     * @param fieldNode   the field node
     * @param baseContext the base context
     * @return the new application context
     * @throws ApplicationException if an error occurs while creating the context
     */
    static @NotNull ApplicationContext createFieldContext(
            final @NotNull FieldNode fieldNode,
            final @NotNull ApplicationContext baseContext
    ) throws ApplicationException {
        ApplicationContext copy = baseContext.copy();
        for (Map.Entry<String, FieldDependency> entry : fieldNode.getDependencies().entrySet())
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
    static @NotNull Set<FieldNode> sortNodes(final @NotNull Set<FieldNode> nodes) throws ApplicationException {
        final Set<FieldNode> sortedNodes = new LinkedHashSet<>();
        final Map<FieldNode, VisitState> nodeStates = new HashMap<>();
        nodes.forEach(n -> nodeStates.put(n, VisitState.WHITE));
        for (FieldNode node : nodes) sortSingleNode(nodeStates, sortedNodes, node);
        return sortedNodes;
    }

    /**
     * Adds the given field dependency to the target field node.
     *
     * @param target         the target field node
     * @param dependencyNode the dependency field node
     * @param path           the path of the dependency
     * @throws ApplicationException if a circular dependency is detected or
     *                              the path is invalid (no such field or method found)
     */
    static void addFieldDependency(
            final @NotNull FieldNode target,
            final @NotNull FieldNode dependencyNode,
            final @NotNull String path
    ) throws ApplicationException {
        FieldDependency dependency = new FieldDependency(dependencyNode, path);
        target.addDependency(path, dependency);
        dependency.get();
    }

    private static void sortSingleNode(
            final @NotNull Map<FieldNode, VisitState> nodeStates,
            final @NotNull Set<FieldNode> sortedNodes,
            final @NotNull FieldNode fieldNode
    ) throws ApplicationException {
        VisitState visitState = nodeStates.get(fieldNode);
        if (visitState == VisitState.BLACK) return;
        else if (visitState == VisitState.GRAY)
            throw new ApplicationException(
                    "Circular dependency detected for component '%s': a component cannot depend on itself",
                    fieldNode.getName()
            );
        nodeStates.put(fieldNode, VisitState.GRAY);
        for (FieldDependency dependency : fieldNode.getDependencies().values())
            sortSingleNode(nodeStates, sortedNodes, dependency.getFieldNode());
        sortedNodes.add(fieldNode);
        nodeStates.put(fieldNode, VisitState.BLACK);
    }

    private enum VisitState {
        WHITE, GRAY, BLACK

    }

}
