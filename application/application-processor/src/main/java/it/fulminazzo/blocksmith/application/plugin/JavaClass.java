package it.fulminazzo.blocksmith.application.plugin;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * Represents a Java class with a package path and a class name.
 */
@Value
public class JavaClass {
    static final @NotNull String IMPLEMENTATION_SUFFIX = "Impl";

    @NotNull String packagePath;
    @NotNull String className;

    /**
     * Returns a new JavaClass with the {@link #IMPLEMENTATION_SUFFIX} suffixed.
     * <br>
     * If the class name already ends with {@link #IMPLEMENTATION_SUFFIX}, it returns the same instance.
     *
     * @return the Java class
     */
    public @NotNull JavaClass impl() {
        return className.endsWith(IMPLEMENTATION_SUFFIX)
                ? this :
                new JavaClass(packagePath, className + IMPLEMENTATION_SUFFIX);
    }

    @Override
    public @NotNull String toString() {
        return packagePath.isEmpty() ? className : packagePath + "." + className;
    }

    /**
     * Creates a new JavaClass from the given class path.
     *
     * @param classPath the class path
     * @return the Java class
     */
    public static @NotNull JavaClass fromString(final @NotNull String classPath) {
        int index = classPath.lastIndexOf(".");
        if (index == -1) return new JavaClass("", classPath);
        return new JavaClass(classPath.substring(0, index), classPath.substring(index + 1));
    }

}
