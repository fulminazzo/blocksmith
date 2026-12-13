package it.fulminazzo.blocksmith.reflect;

import lombok.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A wrapper for handling Java reflections with ease.
 * Methods will throw an unchecked {@link ReflectException} to allow try-catch free methods chaining.
 * <br>
 * The wrapper can be used for:
 * <ul>
 *     <li>reflective {@code instanceof} and casting:
 *     <pre>{@code
 *     Reflect reflect = Reflect.on(new Integer(10)); // bad practice, just for demonstration purposes
 *     System.out.println(reflect.extendsType(Integer.class)); // true
 *     System.out.println(reflect.extendsType(int.class)); // still true, even if wrapped type
 *
 *     reflect = reflect.cast(int.class); // now '10' is an int
 *     }</pre>
 *     </li>
 *     <li><b>primitives</b> and <b>wrappers</b> operations:
 *     <pre>{@code
 *     Reflect reflect = Reflect.on(10)
 *         .toWrapper() // now '10' is a Integer
 *         .toPrimitive(); // '10' is back to int
 *
 *     System.out.println(reflect.isPrimitive()); // true
 *     System.out.println(reflect.isWrapper()); // false
 *     }</pre>
 *     </li>
 *     <li><b>constructors</b> operations:
 *     <pre>{@code
 *     Reflect reflect = Reflect.on(String.class);
 *
 *     // Invoke constructor
 *     Constructor<?> constructor = reflect.getConstructor(String.class);
 *     System.out.println(constructor); // java.lang.String(java.lang.String)
 *     reflect = reflect.init(constructor, "Hello");
 *     // or, shorthand
 *     reflect = reflect.init("Hello");
 *     // now reflect contains the string 'Hello'
 *
 *     // Get all constructors
 *     List<Constructor<?>> constructors = reflect.getConstructors();
 *     }</pre>
 *     </li>
 *     <li><b>fields</b> operations:
 *     <pre>{@code
 *     Reflect reflect = Reflect.on(new User());
 *
 *     // Get field value
 *     Field field = reflect.getField("name");
 *     reflect = reflect.get(field);
 *     // or, shorthand
 *     reflect = reflect.get("name");
 *     // now reflect contains the string 'name'
 *
 *     // List field value
 *     reflect = reflect.set("name", "NewName");
 *
 *     // Get all fields and values
 *     List<Field> fields = reflect.getFields();
 *     List<Reflect> values = reflect.getFieldValues();
 *     }</pre>
 *     All of the above can be automatically filtered with:
 *     <ul>
 *         <li>{@code Instance} to get only the fields declared in the <b>same class</b>,
 *         ignoring any inherited field:
 *         <pre>{@code
 *         reflect = reflect.getInstanceFieldValues();
 *         }</pre>
 *         </li>
 *         <li>{@code NonStatic} to get only the <b>non-static</b> fields:
 *         <pre>{@code
 *         reflect = reflect.getNonStatic("name");
 *         }</pre>
 *         </li>
 *         <li>{@code Static} to get only <b>static</b> fields:
 *         <pre>{@code
 *         Field field = reflect.getStaticField("name");
 *         }</pre>
 *         </li>
 *     </ul>
 *     </li>
 *     <li><b>methods</b> operations:
 *     <pre>{@code
 *     Reflect reflect = Reflect.on(new User());
 *
 *     // Invoke method
 *     Method method = reflect.getMethod("getName");
 *     reflect = reflect.invoke(method);
 *     // or, shorthand
 *     reflect = reflect.invoke("getName");
 *     // now reflect contains the result of 'getName'
 *
 *     // Invoke method with parameters
 *     reflect = reflect.invoke("setName", "NewName");
 *
 *     // Get all methods
 *     List<Method> methods = reflect.getMethods();
 *     }</pre>
 *     All of the above can be automatically filtered with:
 *     <ul>
 *         <li>{@code Instance} to get only the methods declared in the <b>same class</b>,
 *         ignoring any inherited method:
 *         <pre>{@code
 *         reflect = reflect.getInstanceMethods();
 *         }</pre>
 *         </li>
 *         <li>{@code NonStatic} to get only the <b>non-static</b> methods:
 *         <pre>{@code
 *         reflect = reflect.getNonStatic("getName");
 *         }</pre>
 *         </li>
 *         <li>{@code Static} to get only <b>static</b> methods:
 *         <pre>{@code
 *         Method method = reflect.getStaticMethod("getName");
 *         }</pre>
 *         </li>
 *     </ul>
 *     </li>
 *     <li><b>enum</b> operations (only if the wrapped object is an {@link Enum}:
 *     <pre>{@code
 *     // On enum value
 *     Reflect reflect = Reflect.on(Color.RED);
 *
 *     reflect.name(); // equivalent to Color.RED.name()
 *     reflect.ordinal(); // equivalent to Color.RED.ordinal()
 *
 *     // On enum class
 *     Reflect reflect = Reflect.on(Color.class);
 *
 *     reflect.valueOf("RED"); // equivalent to Color.valueOf("RED")
 *     reflect.values(); // equivalent to Color.values()
 *     }</pre>
 *     </li>
 * </ul>
 *
 * @see ReflectException
 * @see ReflectUtils
 */
@SuppressWarnings({
        "unchecked", "unused",
        "checkstyle:DeclarationOrder", "checkstyle:MethodsOrder", "checkstyle:OverloadMethodsDeclarationOrder"
})
@Value
@EqualsAndHashCode(doNotUseGetters = true)
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class Reflect {
    private static final @NotNull Map<Class<?>, Class<?>> PRIMITIVE_TO_WRAPPER = Map.of(
            byte.class, Byte.class,
            short.class, Short.class,
            int.class, Integer.class,
            long.class, Long.class,
            float.class, Float.class,
            double.class, Double.class,
            char.class, Character.class,
            boolean.class, Boolean.class
    );
    private static final @NotNull Map<Class<?>, Class<?>> WRAPPER_TO_PRIMITIVE = PRIMITIVE_TO_WRAPPER.entrySet()
            .stream()
            .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
    private static final @NotNull Map<Class<?>, Function<Number, Object>> NUMBERS_CONVERTER = new HashMap<>();

    // CACHES
    private static final @NotNull ClassValue<List<Constructor<?>>> CLASS_CONSTRUCTORS_CACHE = new ClassValue<>() {

        @Override
        protected List<Constructor<?>> computeValue(final @NotNull Class<?> type) {
            return List.of(type.getDeclaredConstructors());
        }

    };
    private static final @NotNull ClassValue<Map<Kind, List<Field>>> CLASS_FIELDS_CACHE = new ClassValue<>() {

        @Override
        protected Map<Kind, List<Field>> computeValue(final @NotNull Class<?> type) {
            final List<Field> fields = Collections.unmodifiableList(resolveTypeFields(type));
            final List<Field> nonStatic = fields.stream()
                    .filter(f -> !Modifier.isStatic(f.getModifiers()))
                    .collect(Collectors.toUnmodifiableList());
            return Map.of(
                    Kind.INSTANCE, nonStatic.stream()
                            .filter(f -> f.getDeclaringClass().equals(type))
                            .collect(Collectors.toUnmodifiableList()),
                    Kind.NON_STATIC, nonStatic,
                    Kind.STATIC, fields.stream()
                            .filter(f -> Modifier.isStatic(f.getModifiers()))
                            .collect(Collectors.toUnmodifiableList()),
                    Kind.ALL, fields
            );
        }

    };
    private static final @NotNull ClassValue<Map<Kind, List<Method>>> CLASS_METHODS_CACHE = new ClassValue<>() {

        @Override
        protected Map<Kind, List<Method>> computeValue(final @NotNull Class<?> type) {
            final List<Method> methods = Collections.unmodifiableList(resolveTypeMethods(type));
            final List<Method> nonStatic = methods.stream()
                    .filter(f -> !Modifier.isStatic(f.getModifiers()))
                    .collect(Collectors.toUnmodifiableList());
            return Map.of(
                    Kind.INSTANCE, nonStatic.stream()
                            .filter(f -> f.getDeclaringClass().equals(type))
                            .collect(Collectors.toUnmodifiableList()),
                    Kind.NON_STATIC, nonStatic,
                    Kind.STATIC, methods.stream()
                            .filter(f -> Modifier.isStatic(f.getModifiers()))
                            .collect(Collectors.toUnmodifiableList()),
                    Kind.ALL, methods
            );
        }

    };
    private static final @NotNull ClassValue<Map<List<Object>, Method>> CLASS_METHODS_BY_PROPERTIES_CACHE =
            new ClassValue<>() {

                @Override
                protected Map<List<Object>, Method> computeValue(final @NotNull Class<?> type) {
                    return new ConcurrentHashMap<>();
                }

            };
    private static final @NotNull ClassValue<Object[]> ENUM_VALUES_CACHE = new ClassValue<>() {

        @Override
        protected Object[] computeValue(final @NotNull Class<?> type) {
            return Reflect.on(type).invoke("values").get();
        }

    };

    static {
        NUMBERS_CONVERTER.put(byte.class, Number::byteValue);
        NUMBERS_CONVERTER.put(Byte.class, Number::byteValue);
        NUMBERS_CONVERTER.put(char.class, n -> (char) n.intValue());
        NUMBERS_CONVERTER.put(Character.class, n -> (char) n.intValue());
        NUMBERS_CONVERTER.put(short.class, Number::shortValue);
        NUMBERS_CONVERTER.put(Short.class, Number::shortValue);
        NUMBERS_CONVERTER.put(int.class, Number::intValue);
        NUMBERS_CONVERTER.put(Integer.class, Number::intValue);
        NUMBERS_CONVERTER.put(long.class, Number::longValue);
        NUMBERS_CONVERTER.put(Long.class, Number::longValue);
        NUMBERS_CONVERTER.put(float.class, Number::floatValue);
        NUMBERS_CONVERTER.put(Float.class, Number::floatValue);
        NUMBERS_CONVERTER.put(double.class, Number::doubleValue);
        NUMBERS_CONVERTER.put(Double.class, Number::doubleValue);
    }

    @Nullable Type type;
    @Getter(AccessLevel.NONE)
    Object object;

    /**
     * Gets the internal wrapped object.
     *
     * @param <T> the type of the object
     * @return the object
     */
    public <T> T get() {
        return (T) object;
    }

    /**
     * Gets the internal wrapped object type.
     *
     * @return the type
     */
    public @NotNull Type getType() {
        if (type == null) throw new ReflectException("Reflect '%s' has null type", this);
        return type;
    }

    /**
     * Because {@link Reflect#on(Type)} sets the type to the given object,
     * this method will return the actual class of the object.
     * If the object was a {@link Type}, then {@link Class} will be returned.
     *
     * @return the actual class of the object
     */
    public @NotNull Class<?> getActualObjectClass() {
        Type objectType = getType();
        if (objectType.equals(object)) return objectType.getClass();
        else return ReflectUtils.toClass(objectType);
    }

    /**
     * Gets the internal wrapped object Java class.
     *
     * @return the class
     */
    public @NotNull Class<?> getObjectClass() {
        return ReflectUtils.toClass(getType());
    }

    /*
     * TYPE
     */

    /**
     * Checks if the type is primitive.
     *
     * @return {@code true} if it is
     */
    public boolean isPrimitive() {
        return PRIMITIVE_TO_WRAPPER.containsKey(getObjectClass());
    }

    /**
     * Checks if the type is a Java wrapper type.
     *
     * @return {@code true} if it is
     */
    public boolean isWrapper() {
        return WRAPPER_TO_PRIMITIVE.containsKey(getObjectClass());
    }

    /**
     * Checks if the type is a base Java type.
     * A base type is a primitive, wrapper or {@link String}.
     *
     * @return {@code true} if it is
     */
    public boolean isBaseType() {
        return isPrimitive() || isWrapper() || getObjectClass().equals(String.class);
    }

    /**
     * Checks if the class currently stored extends the given type.
     * <br>
     * <b>WARNING</b>: will not check for generic types correctness
     *
     * @param type the type to check
     * @return {@code true} if it does
     */
    public boolean extendsType(final @NotNull Type type) {
        Class<?> clazz = getObjectClass();
        if (ReflectUtils.extendsType(clazz, type)) return true;
        Class<?> actualClass = getActualObjectClass();
        return !clazz.equals(actualClass) && ReflectUtils.extendsType(actualClass, type);
    }

    /**
     * Converts the internal type to a Java wrapper type (if the type is primitive).
     *
     * @return the new object wrapped
     */
    public @NotNull Reflect toWrapper() {
        if (isPrimitive()) {
            Class<?> newType = PRIMITIVE_TO_WRAPPER.get(getObjectClass());
            return cast(newType);
        }
        return this;
    }

    /**
     * Converts the internal type to a Java primitive type (if the type is a wrapper).
     *
     * @return the new object wrapped
     */
    public @NotNull Reflect toPrimitive() {
        if (isWrapper()) {
            Class<?> newType = WRAPPER_TO_PRIMITIVE.get(getObjectClass());
            return cast(newType);
        }
        return this;
    }

    /**
     * Casts the internal object to the given type.
     *
     * @param type the type
     * @return the new object wrapped
     */
    public @NotNull Reflect cast(final @NotNull Class<?> type) {
        if (object instanceof Class<?>) return new Reflect(type, type);
        else return new Reflect(type, cast(type, object));
    }

    /*
     * CONSTRUCTORS
     */

    /**
     * Initializes a new instance of the internal type.
     *
     * @param parameters the parameters
     * @return the initialized object
     * @throws ReflectException if no method was found or an error occurs while getting the value
     */
    public @NotNull Reflect init(final @Nullable Object @NotNull ... parameters) {
        Class<?>[] parameterTypes = getParameterTypes(parameters);
        Constructor<?> constructor = getConstructor(parameterTypes);
        return init(constructor, parameters);
    }

    /**
     * Initializes a new instance of the internal type.
     *
     * @param constructor the constructor
     * @param parameters  the parameters
     * @return the initialized object
     * @throws ReflectException if an error occurs while getting the value
     */
    public @NotNull Reflect init(
            final @NotNull Constructor<?> constructor,
            final @Nullable Object @NotNull ... parameters
    ) {
        try {
            setAccessible(constructor);
            return new Reflect(
                    constructor.getDeclaringClass(),
                    constructor.newInstance(ReflectUtils.regroup(constructor.getParameters(), parameters))
            );
        } catch (InvocationTargetException e) {
            throw new ReflectException(e.getCause(), "Could not get instance from %s", constructor);
        } catch (InstantiationException | IllegalAccessException e) {
            throw new ReflectException(e, "Could not get instance from %s", constructor);
        }
    }

    /**
     * Gets the constructor with the given parameter types.
     *
     * @param parameterTypes the parameter types
     * @return the constructor
     * @throws ReflectException if no constructor was found
     */
    public @NotNull Constructor<?> getConstructor(final @Nullable Class<?> @NotNull ... parameterTypes) {
        return ReflectUtils.findExecutable(
                getConstructors(),
                parameterTypes
        ).orElseThrow(() -> ReflectException.cannotFindConstructor(getType(), parameterTypes));
    }

    /**
     * Gets the first constructor that matches the predicate.
     *
     * @param predicate the predicate
     * @return the constructor
     * @throws ReflectException if no constructor was found
     */
    public @NotNull Constructor<?> getConstructor(final @NotNull Predicate<Constructor<?>> predicate) {
        return getConstructors(predicate).stream()
                .findFirst()
                .orElseThrow(() -> ReflectException.cannotFindConstructor(getType()));
    }

    /**
     * Gets all the constructors that match the predicate.
     *
     * @param predicate the predicate
     * @return the constructors
     */
    public @NotNull List<Constructor<?>> getConstructors(final @NotNull Predicate<Constructor<?>> predicate) {
        return getConstructors().stream().filter(predicate).collect(Collectors.toList());
    }

    /**
     * Gets all the constructors.
     *
     * @return the constructors
     */
    public @NotNull List<Constructor<?>> getConstructors() {
        return CLASS_CONSTRUCTORS_CACHE.get(getObjectClass());
    }

    /*
     * FIELDS
     */

    /**
     * Gets the value of all the non-static fields (not including inherited fields).
     *
     * @return the values of the fields
     */
    public @NotNull List<Reflect> getInstanceFieldValues() {
        final Class<?> objectClass = getObjectClass();
        return getFieldValues(f -> f.getDeclaringClass().equals(objectClass) && !Modifier.isStatic(f.getModifiers()));
    }

    /**
     * Gets the values of all the non-static fields.
     *
     * @return the values of the fields
     */
    public @NotNull List<Reflect> getNonStaticFieldValues() {
        return getFieldValues(f -> !Modifier.isStatic(f.getModifiers()));
    }

    /**
     * Gets the values of all the static fields.
     *
     * @return the values of the fields
     */
    public @NotNull List<Reflect> getStaticFieldValues() {
        return getFieldValues(f -> Modifier.isStatic(f.getModifiers()));
    }

    /**
     * Gets the values of all the fields.
     *
     * @return the values of the fields
     */
    public @NotNull List<Reflect> getFieldValues() {
        return getFieldValues(f -> true);
    }

    /**
     * Gets the values of all the fields that match the predicate.
     *
     * @param predicate the predicate
     * @return the values of the fields
     */
    public @NotNull List<Reflect> getFieldValues(final @NotNull Predicate<Field> predicate) {
        return getFields(predicate).stream().map(this::get).collect(Collectors.toList());
    }

    /**
     * Sets a new value to the non-static field with the given name (not including inherited fields).
     *
     * @param name  the name of the field
     * @param value the value of the field
     * @return this object (for method chaining)
     * @throws ReflectException if no field was found or an error occurs while setting the value
     */
    public @NotNull Reflect setInstance(final @NotNull String name, final Object value) {
        return set(getInstanceField(name), value);
    }

    /**
     * Sets a new value to the non-static field with the given name.
     *
     * @param name  the name of the field
     * @param value the value of the field
     * @return this object (for method chaining)
     * @throws ReflectException if no field was found or an error occurs while setting the value
     */
    public @NotNull Reflect setNonStatic(final @NotNull String name, final Object value) {
        return set(getNonStaticField(name), value);
    }

    /**
     * Sets a new value to the static field with the given name.
     *
     * @param name  the name of the field
     * @param value the value of the field
     * @return this object (for method chaining)
     * @throws ReflectException if no field was found or an error occurs while setting the value
     */
    public @NotNull Reflect setStatic(final @NotNull String name, final Object value) {
        return set(getStaticField(name), value);
    }

    /**
     * Sets a new value to the first field that matches the predicate.
     *
     * @param predicate the predicate
     * @param value     the value of the field
     * @return this object (for method chaining)
     * @throws ReflectException if no field was found or an error occurs while setting the value
     */
    public @NotNull Reflect set(final @NotNull Predicate<Field> predicate, final Object value) {
        return set(getField(predicate), value);
    }

    /**
     * Sets a new value to the field with the given name.
     *
     * @param name  the name of the field
     * @param value the value of the field
     * @return this object (for method chaining)
     * @throws ReflectException if no field was found or an error occurs while setting the value
     */
    public @NotNull Reflect set(final @NotNull String name, final Object value) {
        return set(getField(name), value);
    }

    /**
     * Sets a new value to the given field.
     *
     * @param field the field
     * @param value the value of the field
     * @return this object (for method chaining)
     * @throws ReflectException if an error occurs while setting the value
     */
    public @NotNull Reflect set(final @NotNull Field field, final Object value) {
        try {
            setAccessible(field);
            field.set(object, value);
            return this;
        } catch (IllegalAccessException e) {
            throw new ReflectException(e, "Could not set value of field '%s' from %s", field.getName(), object);
        }
    }

    /**
     * Gets the value of the non-static field with the given name (not including inherited fields).
     *
     * @param name   the name of the field
     * @param orElse the value to return if the field was not found or there were problems while accessing it
     * @return the value of the field
     */
    public @NotNull Reflect getInstance(final @NotNull String name, final Object orElse) {
        return findInstanceField(name)
                .flatMap(this::tryGet)
                .orElseGet(() -> new Reflect(orElse == null ? null : orElse.getClass(), orElse));
    }

    /**
     * Gets the value of the non-static field with the given name.
     *
     * @param name   the name of the field
     * @param orElse the value to return if the field was not found or there were problems while accessing it
     * @return the value of the field
     */
    public @NotNull Reflect getNonStatic(final @NotNull String name, final Object orElse) {
        return findNonStaticField(name)
                .flatMap(this::tryGet)
                .orElseGet(() -> new Reflect(orElse == null ? null : orElse.getClass(), orElse));
    }

    /**
     * Gets the value of the static field with the given name.
     *
     * @param name   the name of the field
     * @param orElse the value to return if the field was not found or there were problems while accessing it
     * @return the value of the field
     */
    public @NotNull Reflect getStatic(final @NotNull String name, final Object orElse) {
        return findStaticField(name)
                .flatMap(this::tryGet)
                .orElseGet(() -> new Reflect(orElse == null ? null : orElse.getClass(), orElse));
    }

    /**
     * Gets the value of the field with the given name.
     *
     * @param name   the name of the field
     * @param orElse the value to return if the field was not found or there were problems while accessing it
     * @return the value of the field
     */
    public @NotNull Reflect get(final @NotNull String name, final Object orElse) {
        return findField(name)
                .flatMap(this::tryGet)
                .orElseGet(() -> new Reflect(orElse == null ? null : orElse.getClass(), orElse));
    }

    /**
     * Gets the value of the first field that matches the predicate.
     *
     * @param predicate the predicate
     * @param orElse    the value to return if the field was not found or there were problems while accessing it
     * @return the value of the field
     */
    public @NotNull Reflect get(final @NotNull Predicate<Field> predicate, final Object orElse) {
        return findField(predicate)
                .flatMap(this::tryGet)
                .orElseGet(() -> new Reflect(orElse == null ? null : orElse.getClass(), orElse));
    }

    /**
     * Gets the value of the given field.
     *
     * @param field  the field
     * @param orElse the value to return if the field was not found or there were problems while accessing it
     * @return the value of the field
     */
    public @NotNull Reflect get(final @NotNull Field field, final Object orElse) {
        return tryGet(field).orElseGet(() -> new Reflect(field.getGenericType(), cast(field.getType(), orElse)));
    }

    /**
     * Gets the value of the non-static field with the given name (not including inherited fields).
     *
     * @param name the name of the field
     * @return the value of the field
     * @throws ReflectException if no field was found or an error occurs while getting the value
     */
    public @NotNull Reflect getInstance(final @NotNull String name) {
        return get(getInstanceField(name));
    }

    /**
     * Gets the value of the non-static field with the given name.
     *
     * @param name the name of the field
     * @return the value of the field
     * @throws ReflectException if no field was found or an error occurs while getting the value
     */
    public @NotNull Reflect getNonStatic(final @NotNull String name) {
        return get(getNonStaticField(name));
    }

    /**
     * Gets the value of the static field with the given name.
     *
     * @param name the name of the field
     * @return the value of the field
     * @throws ReflectException if no field was found or an error occurs while getting the value
     */
    public @NotNull Reflect getStatic(final @NotNull String name) {
        return get(getStaticField(name));
    }

    /**
     * Gets the value of the field with the given name.
     *
     * @param name the name of the field
     * @return the value of the field
     * @throws ReflectException if no field was found or an error occurs while getting the value
     */
    public @NotNull Reflect get(final @NotNull String name) {
        return get(getField(name));
    }

    /**
     * Gets the value of the first field that matches the predicate.
     *
     * @param predicate the predicate
     * @return the value of the field
     * @throws ReflectException if no field was found or an error occurs while getting the value
     */
    public @NotNull Reflect get(final @NotNull Predicate<Field> predicate) {
        return get(getField(predicate));
    }

    /**
     * Gets the value of the given field.
     *
     * @param field the field
     * @return the value of the field
     * @throws ReflectException if an error occurs while getting the value
     */
    public @NotNull Reflect get(final @NotNull Field field) {
        return tryGet(field).orElseThrow(() ->
                new ReflectException("Could not get value of field '%s' from %s", field.getName(), object)
        );
    }

    private @NotNull Optional<Reflect> tryGet(final @NotNull Field field) {
        try {
            setAccessible(field);
            return Optional.of(new Reflect(field.getGenericType(), field.get(object)));
        } catch (IllegalAccessException e) {
            return Optional.empty();
        }
    }

    /**
     * Gets the non-static field with the given name (not including inherited fields).
     *
     * @param name the name of the field
     * @return the field
     * @throws ReflectException if no field was found
     */
    public @NotNull Field getInstanceField(final @NotNull String name) {
        return findInstanceField(name).orElseThrow(() -> ReflectException.cannotFindField(getType(), name));
    }

    /**
     * Gets the non-static field with the given name.
     *
     * @param name the name of the field
     * @return the field
     * @throws ReflectException if no field was found
     */
    public @NotNull Field getNonStaticField(final @NotNull String name) {
        return findNonStaticField(name).orElseThrow(() -> ReflectException.cannotFindField(getType(), name));
    }

    /**
     * Gets the static field with the given name.
     *
     * @param name the name of the field
     * @return the field
     * @throws ReflectException if no field was found
     */
    public @NotNull Field getStaticField(final @NotNull String name) {
        return findStaticField(name).orElseThrow(() -> ReflectException.cannotFindField(getType(), name));
    }

    /**
     * Gets the field with the given name.
     *
     * @param name the name of the field
     * @return the field
     * @throws ReflectException if no field was found
     */
    public @NotNull Field getField(final @NotNull String name) {
        return findField(name).orElseThrow(() -> ReflectException.cannotFindField(getType(), name));
    }

    /**
     * Gets the first field that matches the predicate.
     *
     * @param predicate the predicate
     * @return the field
     * @throws ReflectException if no field was found
     */
    public @NotNull Field getField(final @NotNull Predicate<Field> predicate) {
        return findField(predicate).orElseThrow(() -> ReflectException.cannotFindField(getType()));
    }

    /**
     * Searches the non-static field with the given name (not including inherited fields).
     *
     * @param name the name of the field
     * @return the field (if found)
     */
    public @NotNull Optional<Field> findInstanceField(final @NotNull String name) {
        return findField(Kind.INSTANCE, f -> f.getName().equals(name));
    }

    /**
     * Searches the non-static field with the given name.
     *
     * @param name the name of the field
     * @return the field (if found)
     */
    public @NotNull Optional<Field> findNonStaticField(final @NotNull String name) {
        return findField(Kind.NON_STATIC, f -> f.getName().equals(name));
    }

    /**
     * Searches the static field with the given name.
     *
     * @param name the name of the field
     * @return the field (if found)
     */
    public @NotNull Optional<Field> findStaticField(final @NotNull String name) {
        return findField(Kind.STATIC, f -> f.getName().equals(name));
    }

    /**
     * Searches the field with the given name.
     *
     * @param name the name of the field
     * @return the field (if found)
     */
    public @NotNull Optional<Field> findField(final @NotNull String name) {
        return findField(f -> f.getName().equals(name));
    }

    /**
     * Searches the first field that matches the predicate.
     *
     * @param predicate the predicate
     * @return the field (if found)
     */
    public @NotNull Optional<Field> findField(final @NotNull Predicate<Field> predicate) {
        return findField(Kind.ALL, predicate);
    }

    private @NotNull Optional<Field> findField(final @NotNull Kind kind, final @NotNull Predicate<Field> predicate) {
        return getFields(kind).stream().filter(predicate).findFirst();
    }

    /**
     * Gets all the non-static fields (not including inherited fields).
     *
     * @return the fields
     */
    public @NotNull List<Field> getInstanceFields() {
        return getFields(Kind.INSTANCE);
    }

    /**
     * Gets all the non-static fields.
     *
     * @return the static fields
     */
    public @NotNull List<Field> getNonStaticFields() {
        return getFields(Kind.NON_STATIC);
    }

    /**
     * Gets all the static fields.
     *
     * @return the static fields
     */
    public @NotNull List<Field> getStaticFields() {
        return getFields(Kind.STATIC);
    }

    /**
     * Gets all the fields that match the predicate.
     *
     * @param predicate the predicate
     * @return the fields
     */
    public @NotNull List<Field> getFields(final @NotNull Predicate<Field> predicate) {
        return getFields().stream().filter(predicate).collect(Collectors.toList());
    }

    /**
     * Gets all the fields.
     *
     * @return the fields
     */
    public @NotNull List<Field> getFields() {
        return getFields(Kind.ALL);
    }

    private @NotNull List<Field> getFields(final @NotNull Kind kind) {
        return CLASS_FIELDS_CACHE.get(getObjectClass()).get(kind);
    }

    private static @NotNull List<Field> resolveTypeFields(@NotNull Class<?> type) {
        final Set<Field> fields = new LinkedHashSet<>();
        while (type != null) {
            fields.addAll(Arrays.asList(type.getDeclaredFields()));
            Arrays.stream(type.getInterfaces())
                    .map(CLASS_FIELDS_CACHE::get)
                    .map(m -> m.get(Kind.ALL))
                    .forEach(fields::addAll);
            type = type.getSuperclass();
        }
        return new ArrayList<>(fields);
    }

    /*
     * METHODS
     */

    /**
     * Invokes the method with the given parameters.
     *
     * @param parameters the parameters
     * @return the returned value
     * @throws ReflectException if no method was found or an error occurs while getting the value
     */
    public @NotNull Reflect invoke(final @Nullable Object @NotNull ... parameters) {
        return invoke((String) null, parameters);
    }

    /**
     * Invokes the method with the given name and parameters.
     *
     * @param name       the name (if {@code null} any method found will be accepted)
     * @param parameters the parameters
     * @return the returned value
     * @throws ReflectException if no method was found or an error occurs while getting the value
     */
    public @NotNull Reflect invoke(
            final @Nullable String name,
            final @Nullable Object @NotNull ... parameters
    ) {
        return invoke(null, name, parameters);
    }

    /**
     * Invokes the method with the given name, return type and parameters.
     *
     * @param returnType the return type (if {@code null} any method found will be accepted)
     * @param name       the name (if {@code null} any method found will be accepted)
     * @param parameters the parameters
     * @return the returned value
     * @throws ReflectException if no method was found or an error occurs while getting the value
     */
    public @NotNull Reflect invoke(
            final @Nullable Class<?> returnType,
            final @Nullable String name,
            final @Nullable Object @NotNull ... parameters
    ) {
        Class<?>[] parameterTypes = getParameterTypes(parameters);
        Method method = getMethod(returnType, name, parameterTypes);
        return invoke(method, parameters);
    }

    /**
     * Invokes the given method.
     *
     * @param method     the method
     * @param parameters the parameters
     * @return the returned value
     * @throws ReflectException if an error occurs while getting the value
     */
    public @NotNull Reflect invoke(
            final @NotNull Method method,
            final @Nullable Object @NotNull ... parameters
    ) {
        try {
            setAccessible(method);
            return new Reflect(
                    method.getGenericReturnType(),
                    method.invoke(
                            object,
                            ReflectUtils.regroup(method.getParameters(), parameters)
                    )
            );
        } catch (InvocationTargetException e) {
            throw new ReflectException(e.getCause(), "Could not invoke method %s on %s", method, object);
        } catch (IllegalAccessException e) {
            throw new ReflectException(e, "Could not invoke method %s on %s", method, object);
        }
    }

    /**
     * Gets the non-static method with the given name, return type and parameter types
     * (not including inherited methods).
     *
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getInstanceMethod(final @Nullable Class<?> @NotNull ... parameterTypes) {
        return getInstanceMethod(null, parameterTypes);
    }

    /**
     * Gets the non-static method with the given parameter types.
     *
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getNonStaticMethod(final @Nullable Class<?> @NotNull ... parameterTypes) {
        return getNonStaticMethod(null, parameterTypes);
    }

    /**
     * Gets the static method with the given parameter types.
     *
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getStaticMethod(final @Nullable Class<?> @NotNull ... parameterTypes) {
        return getStaticMethod(null, parameterTypes);
    }

    /**
     * Gets the method with the given parameter types.
     *
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getMethod(final @Nullable Class<?> @NotNull ... parameterTypes) {
        return getMethod(null, parameterTypes);
    }

    /**
     * Gets the non-static method with the given name, return type and parameter types
     * (not including inherited methods).
     *
     * @param name           the name (if {@code null} any method found will be accepted)
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getInstanceMethod(
            final @Nullable String name,
            final @Nullable Class<?> @NotNull ... parameterTypes
    ) {
        return getInstanceMethod(null, name, parameterTypes);
    }

    /**
     * Gets the non-static method with the given name and parameter types.
     *
     * @param name           the name (if {@code null} any method found will be accepted)
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getNonStaticMethod(
            final @Nullable String name,
            final @Nullable Class<?> @NotNull ... parameterTypes
    ) {
        return getNonStaticMethod(null, name, parameterTypes);
    }

    /**
     * Gets the static method with the given name and parameter types.
     *
     * @param name           the name (if {@code null} any method found will be accepted)
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getStaticMethod(
            final @Nullable String name,
            final @Nullable Class<?> @NotNull ... parameterTypes
    ) {
        return getStaticMethod(null, name, parameterTypes);
    }

    /**
     * Gets the method with the given name and parameter types.
     *
     * @param name           the name (if {@code null} any method found will be accepted)
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getMethod(
            final @Nullable String name,
            final @Nullable Class<?> @NotNull ... parameterTypes
    ) {
        return getMethod(null, name, parameterTypes);
    }

    /**
     * Gets the non-static method with the given name, return type and parameter types
     * (not including inherited methods).
     *
     * @param returnType     the return type (if {@code null} any method found will be accepted)
     * @param name           the name (if {@code null} any method found will be accepted)
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getInstanceMethod(
            final @Nullable Class<?> returnType,
            final @Nullable String name,
            final @Nullable Class<?> @NotNull ... parameterTypes
    ) {
        return getMethodHelper(Kind.INSTANCE, returnType, name, parameterTypes);
    }

    /**
     * Gets the non-static method with the given name, return type and parameter types.
     *
     * @param returnType     the return type (if {@code null} any method found will be accepted)
     * @param name           the name (if {@code null} any method found will be accepted)
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getNonStaticMethod(
            final @Nullable Class<?> returnType,
            final @Nullable String name,
            final @Nullable Class<?> @NotNull ... parameterTypes
    ) {
        return getMethodHelper(Kind.NON_STATIC, returnType, name, parameterTypes);
    }

    /**
     * Gets the static method with the given name, return type and parameter types.
     *
     * @param returnType     the return type (if {@code null} any method found will be accepted)
     * @param name           the name (if {@code null} any method found will be accepted)
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getStaticMethod(
            final @Nullable Class<?> returnType,
            final @Nullable String name,
            final @Nullable Class<?> @NotNull ... parameterTypes
    ) {
        return getMethodHelper(Kind.STATIC, returnType, name, parameterTypes);
    }

    /**
     * Gets the method with the given name, return type and parameter types.
     *
     * @param returnType     the return type (if {@code null} any method found will be accepted)
     * @param name           the name (if {@code null} any method found will be accepted)
     * @param parameterTypes the parameter types (if a type is {@code null}, it will be considered as wildcard)
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getMethod(
            final @Nullable Class<?> returnType,
            final @Nullable String name,
            final @Nullable Class<?> @NotNull ... parameterTypes
    ) {
        return getMethodHelper(Kind.ALL, returnType, name, parameterTypes);
    }

    private @NotNull Method getMethodHelper(
            final @NotNull Kind kind,
            final @Nullable Class<?> returnType,
            final @Nullable String name,
            final @Nullable Class<?> @NotNull ... parameterTypes
    ) {
        final Class<?> receiver = getObjectClass();
        final List<Object> key = methodKey(kind, returnType, name, parameterTypes);
        final Map<List<Object>, Method> cache = CLASS_METHODS_BY_PROPERTIES_CACHE.get(receiver);

        Method method = cache.get(key);
        if (method != null) return method;

        method = ReflectUtils.findExecutable(
                getMethods(kind, m -> (name == null || m.getName().equalsIgnoreCase(name))
                        && (returnType == null || ReflectUtils.extendsType(m.getReturnType(), returnType))),
                parameterTypes
        ).orElseThrow(() -> ReflectException.cannotFindMethod(getType(), returnType, name, parameterTypes));

        if (isSafeToRetain(receiver, key)) cache.put(key, method);
        return method;
    }

    /**
     * Gets the first method that matches the predicate.
     *
     * @param predicate the predicate
     * @return the method
     * @throws ReflectException if no method was found
     */
    public @NotNull Method getMethod(final @NotNull Predicate<Method> predicate) {
        return getMethods(predicate).stream().findFirst()
                .orElseThrow(() -> ReflectException.cannotFindMethod(getType()));
    }

    /**
     * Gets all the methods of the internal object (not including inherited methods).
     *
     * @return the methods
     */
    public @NotNull List<Method> getInstanceMethods() {
        return getMethods(Kind.INSTANCE);
    }

    /**
     * Gets all the non-static methods.
     *
     * @return the methods
     */
    public @NotNull List<Method> getNonStaticMethods() {
        return getMethods(Kind.NON_STATIC);
    }

    /**
     * Gets all the static methods.
     *
     * @return the methods
     */
    public @NotNull List<Method> getStaticMethods() {
        return getMethods(Kind.STATIC);
    }

    /**
     * Gets all the methods that match the predicate.
     *
     * @param predicate the predicate
     * @return the methods
     */
    public @NotNull List<Method> getMethods(final @NotNull Predicate<Method> predicate) {
        return getMethods().stream().filter(predicate).collect(Collectors.toList());
    }

    /**
     * Gets all the methods.
     *
     * @return the methods
     */
    public @NotNull List<Method> getMethods() {
        return getMethods(Kind.ALL);
    }

    private @NotNull List<Method> getMethods(final @NotNull Kind kind, final @NotNull Predicate<Method> predicate) {
        return getMethods(kind).stream().filter(predicate).collect(Collectors.toList());
    }

    private @NotNull List<Method> getMethods(final @NotNull Kind kind) {
        return CLASS_METHODS_CACHE.get(getObjectClass()).get(kind);
    }

    private static @NotNull Stream<Method> sortMethods(final @NotNull Stream<Method> methods) {
        return methods.sorted(Comparator.<Method, Boolean>comparing(m -> Modifier.isStatic(m.getModifiers()))
                .thenComparing(Method::getName)
                .thenComparing(Method::getParameterCount));
    }

    private static @NotNull List<Method> resolveTypeMethods(Class<?> type) {
        Set<Method> methods = new LinkedHashSet<>();
        while (type != null) {
            List<Method> list = sortMethods(Arrays.stream(type.getDeclaredMethods()))
                    .collect(Collectors.toList());
            methods.addAll(list);
            Arrays.stream(type.getInterfaces())
                    .map(CLASS_METHODS_CACHE::get)
                    .map(m -> m.get(Kind.ALL))
                    .forEach(methods::addAll);
            type = type.getSuperclass();
        }
        methods.removeIf(Method::isSynthetic);
        return new ArrayList<>(methods);
    }

    /*
     * ENUMS
     */

    /**
     * Gets the name of the internal wrapped object assuming it is an instance of {@link Enum}.
     *
     * @return the name
     * @throws ReflectException if the object is not an enum
     */
    public @NotNull String name() {
        return getEnum().name();
    }

    /**
     * Gets the associated ordinal of the internal wrapped object assuming it is an instance of {@link Enum}.
     *
     * @return the ordinal
     * @throws ReflectException if the object is not an enum
     */
    public int ordinal() {
        return getEnum().ordinal();
    }

    /**
     * Gets the internal wrapped object as an instance of {@link Enum}.
     *
     * @param <E> the type of the enum
     * @return the object
     * @throws ReflectException if the object is not an enum
     */
    public <E extends Enum<E>> E getEnum() {
        try {
            return (E) object;
        } catch (ClassCastException e) {
            throw new ReflectException("%s is not an enum", object);
        }
    }

    /**
     * Gets the enum corresponding to the given name.
     *
     * @param <E>  the type of the enum
     * @param name the name (case-insensitive)
     * @return the enum (if found)
     * @throws ReflectException if the wrapped type is not an enum
     */
    public <E extends Enum<E>> @NotNull Optional<E> valueOf(final @NotNull String name) {
        checkEnum();
        return values().stream()
                .filter(e -> e.name().equalsIgnoreCase(name))
                .map(e -> (E) e)
                .findFirst();
    }

    /**
     * Gets the enum values of the internal wrapped enum.
     *
     * @param <E> the type of the enum
     * @return the enum values
     * @throws ReflectException if the type is not an enum
     */
    public <E extends Enum<E>> @NotNull List<E> values() {
        checkEnum();
        return List.of((E[]) ENUM_VALUES_CACHE.get(getObjectClass()));
    }

    /**
     * Gets the internal wrapped type as a Java enum.
     *
     * @param <E> the type of the enum
     * @return the enum class
     * @throws ReflectException if the type is not an enum
     */
    public <E extends Enum<E>> @NotNull Class<E> getEnumClass() {
        checkEnum();
        return (Class<E>) getObjectClass();
    }

    private void checkEnum() {
        Class<?> objectClass = getObjectClass();
        if (!Enum.class.isAssignableFrom(objectClass))
            throw new ReflectException("Type '%s' is not an enum", objectClass);
    }

    /*
     * GENERAL
     */

    @Override
    public @NotNull String toString() {
        String objectDeclaration;
        if (object == null) objectDeclaration = "null";
        else objectDeclaration = String.format("%s (type: %s)", object, ReflectUtils.toString(object.getClass()));
        return String.format("%s(type=%s, object=%s)", getClass().getCanonicalName(),
                type == null ? "null" : ReflectUtils.toString(type),
                objectDeclaration
        );
    }

    /*
     * INITIALIZERS
     */

    /**
     * Instantiates a new instance of this class wrapping the given one.
     *
     * @param object the object
     * @return the wrapped object
     */
    public static @NotNull Reflect on(final @Nullable Object object) {
        if (object instanceof Type) return on((Type) object);
        else return new Reflect(object == null ? null : object.getClass(), object);
    }

    /**
     * Instantiates a new instance of this class wrapping the type
     * (the {@link #getType()} will be the same as {@link #get()}).
     *
     * @param type the type
     * @return the wrapped type
     */
    public static @NotNull Reflect on(final @NotNull Type type) {
        return new Reflect(type, type);
    }

    /**
     * Attempts to load the class with the given name.
     * Then delegates to {@link #on(Type)}.
     *
     * @param className the class name
     * @return the wrapped class
     * @throws ReflectException if the class could not be found
     */
    public static @NotNull Reflect on(final @NotNull String className) {
        try {
            return on(Class.forName(className));
        } catch (ClassNotFoundException e) {
            throw ReflectException.classNotFound(className);
        }
    }

    /**
     * Attempts to load the class with the given name from the classloader.
     * Then delegates to {@link #on(Type)}.
     *
     * @param className   the class name
     * @param classLoader the class loader to load the class from
     * @return the wrapped class
     * @throws ReflectException if the class could not be found
     */
    public static @NotNull Reflect on(final @NotNull String className, final @NotNull ClassLoader classLoader) {
        try {
            return on(classLoader.loadClass(className));
        } catch (ClassNotFoundException e) {
            throw ReflectException.classNotFound(className);
        }
    }

    /*
     * UTILITIES
     */

    /**
     * Converts a primitive type to its corresponding wrapper type.
     *
     * @param type the type
     * @return the wrapper type
     */
    public static @NotNull Class<?> toWrapper(final @NotNull Class<?> type) {
        return PRIMITIVE_TO_WRAPPER.getOrDefault(type, type);
    }

    /**
     * Casts the Java type to the given object.
     * Useful for dynamic casting of wrapper and primitive types.
     *
     * @param <T>    the type of the class to cast
     * @param type   the class
     * @param object the object to cast
     * @return the cast object
     * @throws ReflectException if the cast fails
     */
    public static <T> T cast(final @NotNull Class<T> type, final Object object) {
        if (object instanceof Number) {
            Function<Number, Object> converter = NUMBERS_CONVERTER.get(type);
            if (converter != null) return (T) converter.apply((Number) object);
        } else if (object instanceof Character) {
            Function<Number, Object> converter = NUMBERS_CONVERTER.get(type);
            if (converter != null) return (T) converter.apply((int) (Character) object);
        }
        if (object instanceof Boolean && type.equals(boolean.class)) return (T) object;
        try {
            if (type.isPrimitive() && object == null) throw new ClassCastException();
            return type.cast(object);
        } catch (ClassCastException e) {
            throw ReflectException.cannotCast(object, type);
        }
    }

    /**
     * Converts the given parameters to an array of classes.
     * <br>
     * Any {@code null} parameter will have a {@code null} class.
     *
     * @param parameters the parameters
     * @return the type of the parameters
     */
    public static Class<?> @NotNull [] getParameterTypes(final @Nullable Object @NotNull ... parameters) {
        return Arrays.stream(parameters)
                .map(p -> p == null ? null : p.getClass())
                .toArray(Class<?>[]::new);
    }

    /**
     * Checks whether the given key is safe to retain in the {@link #CLASS_METHODS_BY_PROPERTIES_CACHE} cache.
     * <br>
     * A key is considered safe if <b>all the types</b> are reachable
     * (meaning they have a common class loader ancestor) with the <b>receiver class</b>.
     *
     * @param receiver the receiver class
     * @param key      the key
     * @return {@code true} if the key is safe to retain
     */
    static boolean isSafeToRetain(final @NotNull Class<?> receiver, final @NotNull List<Object> key) {
        final ClassLoader from = receiver.getClassLoader();
        // Kind, name, returnType, parameterTypes
        for (int i = 2; i < key.size(); i++) {
            final Object type = key.get(i);
            if (type != null && !isLoaderReachable(((Class<?>) type).getClassLoader(), from)) return false;
        }
        return true;
    }

    private static boolean isLoaderReachable(final @Nullable ClassLoader target, @Nullable ClassLoader from) {
        if (target == null) return true;
        while (from != null) {
            if (from == target) return true;
            from = from.getParent();
        }
        return false;
    }

    private static @NotNull List<Object> methodKey(
            final @NotNull Kind kind,
            final @Nullable Class<?> returnType,
            final @Nullable String name,
            final @Nullable Class<?> @NotNull ... parameterTypes
    ) {
        final Object[] key = new Object[3 + parameterTypes.length];
        key[0] = kind.ordinal();
        key[1] = name == null ? null : name.toLowerCase(Locale.ROOT);
        key[2] = returnType;
        System.arraycopy(parameterTypes, 0, key, 3, parameterTypes.length);
        return Arrays.asList(key);
    }

    private static void setAccessible(final @NotNull AccessibleObject object) {
        if (!object.trySetAccessible())
            throw new ReflectException("Could not set accessible object: %s", object);
    }

    private enum Kind {
        INSTANCE, NON_STATIC, STATIC, ALL

    }

}
