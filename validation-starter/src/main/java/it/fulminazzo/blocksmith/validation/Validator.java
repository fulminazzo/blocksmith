package it.fulminazzo.blocksmith.validation;

import it.fulminazzo.blocksmith.reflect.Reflect;
import it.fulminazzo.blocksmith.reflect.ReflectException;
import it.fulminazzo.blocksmith.validation.annotation.*;
import lombok.NoArgsConstructor;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.annotation.Annotation;
import java.lang.reflect.*;
import java.net.MalformedURLException;
import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * A registry for collecting all {@link Constraint} annotations and their validation logic.
 * <br>
 * Consider the following class:
 * <pre>{@code
 * class User {
 *     @NonNull @Alphabetical String name;
 *     @NonNull @Positive Integer age
 *
 *     void setName(@NonNull @Alphabetical String name) {
 *         this.name = name;
 *     }
 *
 * }
 * }</pre>
 * It is possible to validate several elements:
 * <ul>
 *     <li>general <b>objects</b> (validating their <b>internal fields</b>):
 *     <pre>{@code
 *     String name = ...;
 *     Integer age = ...;
 *     User user = new User(name, age);
 *     try {
 *         Validator.validate(user);
 *     } catch (ViolationException e) {
 *         // if any violation occurred
 *     }
 *     }</pre>
 *     </li>
 *     <li><b>fields</b>:
 *     <pre>{@code
 *     Field field = User.class.getDeclaredField("name");
 *     Object value = ...; // the value of the field
 *     try {
 *         Validator.validateField(field, value);
 *     } catch (ViolationException e) {
 *         // if any violation occurred
 *     }
 *     }</pre>
 *     This is what {@link Validator#validate(Object)} does internally.
 *     <li><b>parameters of methods</b>:
 *     <pre>{@code
 *     Method method = User.class.getDeclaredMethod("setName", String.class);
 *     Object value = ...; // the value to pass to the method
 *     try {
 *         // A value for each parameter MUST be specified
 *         Validator.validateMethod(method, value);
 *     } catch (ViolationException e) {
 *         // if any violation occurred
 *     }
 *     }</pre>
 *     This can even be done automatically by modifying the method declaration:
 *     <pre>{@code
 *     void setName(@NonNull @Alphabetical String name) {
 *         Validator.validateMethod(name); // ALL parameters required
 *         // rest of logic
 *     }
 *     }</pre>
 *     </li>
 *     </li>
 * </ul>
 * <br>
 * <h3>Custom constraints</h3>
 * Custom validation logic can be provided by defining an annotation marked with {@link Constraint}
 * and registering a {@link ConstraintValidator} for it.
 * <pre>{@code
 * @Constraint
 * @Retention(RetentionPolicy.RUNTIME)
 * @Target({ElementType.FIELD, ElementType.PARAMETER})
 * @interface Even {
 *
 *     String message() default "validation.even";
 *
 *     String exceptionMessage() default "'%1$s' is not an even number";
 *
 * }
 * // ...
 * Validator.getInstance().register(Even.class, new ConstraintValidator() {
 *
 *     @Override
 *     public boolean supports(Object value) {
 *         // whether the value can be verified by the constraint
 *         return value == null || value instanceof Integer;
 *     }
 *
 *     @Override
 *     public String getTypeNames() {
 *         // the name of the supported types
 *         return Integer.class.getName();
 *     }
 *
 *     @Override
 *     public boolean isValid(Object value) {
 *         // whether the value matches the constraint
 *         return value == null || (Integer) value % 2 == 0;
 *     }
 *
 * });
 * }</pre>
 * <br>
 * It is also possible to define custom constraints by <b>composing existing ones</b>.
 * An example of this is the {@link Alphabetical} constraint, which uses {@link Matches}
 * to enforce that a value is alphabetical.
 * <br>
 * The following is an example of using such system:
 * <pre>{@code
 * @NonNull
 * @Matches("[0-9]{4}")
 * @Constraint
 * @Retention(RetentionPolicy.RUNTIME)
 * @Target({ElementType.FIELD, ElementType.PARAMETER})
 * @interface Pin {
 *
 *     String message() default "validation.pin";
 *
 *     String exceptionMessage() default "'%1$s' is not a valid PIN";
 *
 * }
 * }</pre>
 * With this approach no registration is needed.
 *
 * @see Constraint
 * @see ConstraintValidator
 */
@SuppressWarnings("unchecked")
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public final class Validator {
    private static final @NotNull String PROPERTY_FORMAT = "property '%s'";
    private static final @NotNull String PARAMETER_FORMAT = "parameter at position %s";

    private static final @NotNull Validator INSTANCE = new Validator();

    private final @NotNull Map<
            Class<? extends Annotation>,
            Function<? extends Annotation, ConstraintValidator>
            > validators = new ConcurrentHashMap<>();

    static {
        getInstance()
                .register(NonNull.class, new ConstraintValidatorImpl(Objects::nonNull))
                .register(AssertFalse.class, new BooleanConstraintValidator(o -> !o))
                .register(AssertTrue.class, new BooleanConstraintValidator(o -> o))
                .registerSupplier(Max.class,
                        a -> new NumberDurationConstraintValidator(o -> o <= a.value())
                )
                .registerSupplier(MaxChar.class,
                        a -> new CharacterConstraintValidator(o -> o <= a.value())
                )
                .register(Negative.class, new NumberDurationConstraintValidator(o -> o < 0))
                .registerSupplier(Min.class,
                        a -> new NumberDurationConstraintValidator(o -> o >= a.value())
                )
                .registerSupplier(MinChar.class,
                        a -> new CharacterConstraintValidator(o -> o >= a.value())
                )
                .register(Positive.class, new NumberDurationConstraintValidator(o -> o > 0))
                .registerSupplier(Range.class,
                        a -> new NumberDurationConstraintValidator(o -> o >= a.min() && o <= a.max())
                )
                .registerSupplier(RangeChar.class,
                        a -> new CharacterConstraintValidator(o -> o >= a.min() && o <= a.max())
                )
                .registerSupplier(Size.class, a -> new ConstraintValidatorImpl(o -> {
                    if (o == null) return true;
                    Number size;
                    if (o.getClass().isArray()) size = Array.getLength(o);
                    else {
                        Reflect reflect = Reflect.on(o);
                        try {
                            size = reflect.invoke("length").get();
                        } catch (ReflectException e) {
                            size = reflect.invoke("size").get();
                        }
                    }
                    return size.longValue() >= a.min() && size.longValue() <= a.max();
                }))
                .registerSupplier(Matches.class, a -> new StringConstraintValidator(o ->
                        Pattern.compile(a.value()).matcher(o).matches()
                ))
                .register(Url.class, new StringConstraintValidator(o -> {
                    try {
                        URI.create(o.toString()).toURL();
                        return true;
                    } catch (IllegalArgumentException | MalformedURLException e) {
                        return false;
                    }
                }))
                .register(After.class, new TemporalConstraintValidator(t -> t > now()))
                .register(AfterOrNow.class, new TemporalConstraintValidator(t -> t >= now()))
                .register(Before.class, new TemporalConstraintValidator(t -> t < now()))
                .register(BeforeOrNow.class, new TemporalConstraintValidator(t -> t <= now()))
        ;
    }

    /**
     * Validates the given object against the field.
     * Will recursively look up the annotations of the element.
     * Then, will validate the internal fields of the object.
     *
     * @param field the element
     * @param value the value
     * @throws ValidationException if the validation fails
     */
    public void validate(final @NotNull Field field, final @Nullable Object value) throws ValidationException {
        validateRec(field, field.getName(), value);
        validateBean(value);
    }

    /**
     * Validates the given object against the parameter.
     * Will recursively look up the annotations of the element.
     * Then, will validate the internal parameters of the object.
     *
     * @param parameter the element
     * @param value     the value
     * @throws ValidationException if the validation fails
     */
    public void validate(final @NotNull Parameter parameter, final @Nullable Object value) throws ValidationException {
        validateRec(parameter, parameter.getName(), value);
        validateBean(value);
    }

    /**
     * Validates all the fields of the given Java object.
     *
     * @param bean the actual object to validate
     * @throws ValidationException if the validation fails
     */
    public void validateBean(final @Nullable Object bean) throws ValidationException {
        if (bean == null) return;

        final Queue<Node> queue = new ArrayDeque<>();
        final Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        final Map<String, Set<ConstraintViolation>> violations = new HashMap<>();

        queue.add(new Node(bean, ""));
        while (!queue.isEmpty()) {
            final Node node = queue.remove();
            final String currentPath = node.getPath();
            final Object current = node.getValue();
            if (current == null || !visited.add(current)) continue;

            final Reflect beanReflect = Reflect.on(current);
            if (beanReflect.isBaseType() || current.getClass().getPackageName().startsWith("java")) continue;

            for (Field field : beanReflect.getInstanceFields()) {
                Object value = beanReflect.get(field).get();
                String fieldPath = (currentPath.isEmpty() ? "" : currentPath + ".") + field.getName();
                try {
                    validateRec(field, String.format(PROPERTY_FORMAT, fieldPath), value);
                } catch (ValidationException e) {
                    violations.putAll(e.getViolations());
                }
                queue.add(new Node(value, fieldPath));
            }
        }
        if (!violations.isEmpty()) throw new ValidationException(bean, violations);
    }

    /**
     * Registers a new validator for the provided annotation type.
     *
     * @param <A>               the annotation type
     * @param annotationClass   the annotation class
     * @param validatorSupplier the function to create a new validator instance from the annotation
     * @return this object (for method chaining)
     */
    public <A extends Annotation> @NotNull Validator registerSupplier(
            final @NotNull Class<A> annotationClass,
            final @NotNull Function<A, ConstraintValidator> validatorSupplier
    ) {
        validators.put(annotationClass, validatorSupplier);
        return this;
    }

    /**
     * Registers a new validator for the provided annotation type.
     *
     * @param <A>             the annotation type
     * @param annotationClass the annotation class
     * @param validator       the validator
     * @return this object (for method chaining)
     */
    public <A extends Annotation> @NotNull Validator register(
            final @NotNull Class<A> annotationClass,
            final @NotNull ConstraintValidator validator
    ) {
        return registerSupplier(annotationClass, a -> validator);
    }

    /**
     * Gets the validator associated with the given annotation.
     *
     * @param <A>        the annotation type
     * @param annotation the annotation
     * @return the validator (if found)
     */
    public <A extends Annotation> @Nullable ConstraintValidator getValidator(final @NotNull A annotation) {
        Function<A, ConstraintValidator> validatorSupplier = (Function<A, ConstraintValidator>)
                validators.get(annotation.annotationType());
        if (validatorSupplier == null) return null;
        else return validatorSupplier.apply(annotation);
    }

    private void validateRec(
            final @NotNull AnnotatedElement annotatedElement,
            final @NotNull String elementName,
            final @Nullable Object value
    ) throws ValidationException {
        final Map<Annotation, ConstraintInfo> parents = new HashMap<>();
        final Set<ConstraintViolation> violations = new HashSet<>();
        final Queue<AnnotatedElement> elements = new LinkedList<>();
        final Set<Class<? extends Annotation>> visited = new HashSet<>();
        elements.add(annotatedElement);
        while (!elements.isEmpty()) {
            AnnotatedElement current = elements.poll();
            Set<Annotation> annotations = Arrays.stream(current.getAnnotations())
                    .filter(a -> a.annotationType().isAnnotationPresent(Constraint.class))
                    .collect(Collectors.toSet());
            for (Annotation annotation : annotations) {
                Class<? extends Annotation> annotationType = annotation.annotationType();
                final ConstraintValidator validator = getValidator(annotation);
                if (validator != null) {
                    if (!validator.supports(value))
                        violations.add(ConstraintViolation.invalidType(value, validator.getTypeNames()));
                    else if (!validator.isValid(value)) {
                        final ConstraintInfo constraintInfo = parents.getOrDefault(
                                annotation,
                                new ConstraintInfo(annotation)
                        );
                        violations.add(ConstraintViolation.of(value, constraintInfo));
                    }
                }

                if (visited.add(annotationType)) elements.add(annotationType);
            }
            for (Annotation annotation : annotations) {
                Class<? extends Annotation> annotationType = annotation.annotationType();
                final ConstraintInfo constraintInfo = parents.getOrDefault(
                        annotation,
                        new ConstraintInfo(annotation)
                );
                Arrays.stream(annotationType.getAnnotations())
                        .forEach(a -> parents.putIfAbsent(a, constraintInfo));
            }
        }
        if (!violations.isEmpty())
            throw new ValidationException(String.format(PROPERTY_FORMAT, value), Map.of(elementName, violations));
    }

    /**
     * Validates method invocation parameters.
     * This call should be put first in the method declaration.
     * <br>
     * <pre>{@code
     * public void myMethod(@NonNull String name, @Positive int age) {
     *     Validator.validateMethod(name, age);
     *     // rest of logic
     * }
     * }</pre>
     *
     * @param parameters the actual values of the parameters
     * @throws ViolationException an exception containing all the violations
     */
    public static void validateMethod(final @Nullable Object @NotNull ... parameters) throws ViolationException {
        StackTraceElement stackTrace = Thread.currentThread().getStackTrace()[2];
        final Method method;
        try {
            method = Reflect.on(stackTrace.getClassName())
                    .getMethod(stackTrace.getMethodName(), Reflect.getParameterTypes(parameters));
        } catch (ReflectException e) {
            throw new IllegalArgumentException(e.getMessage()
                    + ". Please include all the parameters of the method to validate it");
        }
        Map<String, Set<ConstraintViolation>> violations = validateMethod(method, parameters);
        if (!violations.isEmpty())
            throw new ViolationException(violations);
    }

    /**
     * Validates the values against the method parameters constraints.
     *
     * @param method     the method to get the parameters from
     * @param parameters the actual values of the parameters
     * @return the violations (empty if none)
     */
    public static @NotNull Map<String, Set<ConstraintViolation>> validateMethod(
            final @NotNull Method method,
            final @Nullable Object @NotNull ... parameters
    ) {
        Parameter[] params = method.getParameters();
        Map<String, Set<ConstraintViolation>> violations = new HashMap<>();
        for (int i = 0; i < params.length; i++) {
            Parameter parameter = params[i];
            String name = parameter.getName();
            try {
                getInstance().validate(parameter, parameters[i]);
            } catch (ValidationException e) {
                Map<String, Set<ConstraintViolation>> tmp = new HashMap<>(e.getViolations());
                for (String key : new ArrayList<>(tmp.keySet())) {
                    if (key.equals(name)) {
                        Set<ConstraintViolation> value = tmp.get(key);
                        tmp.remove(key, value);
                        tmp.put(String.format(PARAMETER_FORMAT, i), value);
                    }
                }
                violations.putAll(tmp);
            }
        }
        return violations;
    }

    /**
     * Validates the given object fields against their {@link Constraint} annotations.
     *
     * @param value the value
     * @throws ViolationException an exception containing all the violations
     */
    public static void validate(final @Nullable Object value) throws ViolationException {
        try {
            getInstance().validateBean(value);
        } catch (ValidationException e) {
            throw new ViolationException(e);
        }
    }

    /**
     * Validates the value against the given field.
     * <br>
     * The field must have at least one {@link Constraint} annotated annotation
     * in order for validation to work.
     *
     * @param field the field
     * @param value the value
     * @throws ViolationException an exception containing all the violations
     */
    public static void validateField(
            final @NotNull Field field,
            final @Nullable Object value
    ) throws ViolationException {
        try {
            getInstance().validate(field, value);
        } catch (ValidationException e) {
            throw new ViolationException(e);
        }
    }

    /**
     * Gets the validator global instance.
     *
     * @return the instance
     */
    public static @NotNull Validator getInstance() {
        return INSTANCE;
    }

    private static long now() {
        return System.currentTimeMillis();
    }

    @Value
    private static class Node {
        Object value;
        @NotNull String path;

    }

}
