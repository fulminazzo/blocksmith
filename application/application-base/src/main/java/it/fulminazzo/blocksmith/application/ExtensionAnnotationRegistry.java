package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.register.ComponentHookRegister;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.lang.annotation.Annotation;
import java.util.Map;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Allows registering annotations to create custom components for an application.
 * <br>
 * The annotation may have a {@code dependsOn} field that specifies the name of the component(s)
 * that the component itself depends on.
 * <br>
 * For example, let's consider an annotation that changes the version of an application
 * based on its debug state:
 * <pre>{@code
 * @Target(ElementType.FIELD)
 * @Retention(RetentionPolicy.RUNTIME)
 * public @interface Version {
 *
 *     @NotNull String dependsOn();
 *
 * }
 * }</pre>
 * Then, in the main class:
 * <pre>{@code
 * public final class MainApplication extends BlocksmithApplication {
 *
 *     private boolean debug = true;
 *
 *     @Version(dependsOn = "debug")
 *     private String version;
 *
 *     ...
 *
 * }
 * }</pre>
 * Finally, to register the annotation and give it functionality:
 * <pre>{@code
 * ExtensionAnnotationRegister.register(
 *         Version.class,
 *         (context, component) -> {
 *             String dependsOn = ((Version) component.getAnnotation()).dependsOn();
 *             boolean isDebug = Boolean.TRUE.equals(context.getEnvironment().get(dependsOn));
 *             String version = context.getApplication().getVersion();
 *             if (isDebug) version = version + "-debug";
 *             component.set(version);
 *         },
 *         (context, component) -> {
 *             // cleanup, set the field as it was
 *             component.set(null);
 *         }
 * );
 * }</pre>
 * Or, it is possible to achieve the same functionality with a {@link ComponentHookRegister}.
 *
 * @see Application
 * @see ApplicationComponent
 * @see ApplicationContext
 * @see ExtensionAnnotationHook
 * @see ComponentHookRegister
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ExtensionAnnotationRegistry {
    private static final @NotNull Map<Class<? extends Annotation>, LifecycleHooks> REGISTERED_LIFECYCLE_HOOKS
            = new ConcurrentHashMap<>();

    static {
        //TODO: must use class loader
        for (ComponentHookRegister register : ServiceLoader.load(
                ComponentHookRegister.class, ExtensionAnnotationRegistry.class.getClassLoader()
        )) {
            register(register.getAnnotationType(), register.onStartup(), register.onShutdown());
        }
    }

    /**
     * Registers the given lifecycle hooks for the given annotation type.
     *
     * @param annotationType the annotation type
     * @param lifecycleHooks the hooks
     */
    public static void register(
            final @NotNull Class<? extends Annotation> annotationType,
            final @NotNull LifecycleHooks lifecycleHooks
    ) {
        REGISTERED_LIFECYCLE_HOOKS.put(annotationType, lifecycleHooks);
    }

    /**
     * Registers the given lifecycle hooks for the given annotation type.
     *
     * @param annotationType the annotation type
     * @param onStartup      the startup hook
     * @param onShutdown     the shutdown hook
     */
    public static void register(
            final @NotNull Class<? extends Annotation> annotationType,
            final @NotNull ExtensionAnnotationHook onStartup,
            final @NotNull ExtensionAnnotationHook onShutdown
    ) {
        register(annotationType, new LifecycleHooks(onStartup, onShutdown));
    }

    /**
     * Checks if the given annotation type has been registered.
     *
     * @param annotationType the annotation type
     * @return {@code true} if the annotation type has been registered, {@code false} otherwise
     */
    public static boolean isRegistered(final @NotNull Class<? extends Annotation> annotationType) {
        return REGISTERED_LIFECYCLE_HOOKS.containsKey(annotationType);
    }

    /**
     * Gets the lifecycle hooks registered for the given annotation type.
     *
     * @param annotationType the annotation type
     * @return the hooks
     * @throws ApplicationException if no hook has been registered for that annotation type
     */
    public static @NotNull LifecycleHooks getHooks(
            final @NotNull Class<? extends Annotation> annotationType
    ) throws ApplicationException {
        return Optional.ofNullable(REGISTERED_LIFECYCLE_HOOKS.get(annotationType))
                .orElseThrow(() -> new ApplicationException("No lifecycle hooks registered for annotation type %s",
                        annotationType.getName()
                ));
    }

}
