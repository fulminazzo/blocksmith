package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.plugin.JavaClass;
import it.fulminazzo.blocksmith.reflect.Reflect;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.*;
import javax.annotation.processing.Filer;
import javax.lang.model.element.Element;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.TypeElement;
import javax.lang.model.util.ElementFilter;
import javax.tools.JavaFileObject;

/**
 * Generates the main class implementation for the application.
 */
@RequiredArgsConstructor
final class MainClassGenerator {
    private final @NotNull JavaClass mainClass;
    private final @NotNull Element originatingElement;
    private final @NotNull Filer filer;

    /**
     * Generates the main class implementation for the application.
     *
     * @param mainClassElement the element representing the main class
     * @throws IOException in case any I/O error occurs
     */
    public void generateMainClass(final @NotNull TypeElement mainClassElement) throws IOException {
        final JavaClass delegateApplication = JavaClass.fromString(IDelegateApplication.class.getName());
        final JavaClass application = JavaClass.fromString(Application.class.getName());

        final Set<String> imports = new HashSet<>(Arrays.asList(
                delegateApplication.toString(),
                application.toString()
        ));

        Set<OverrideMethod> methodsToOverride = extractMethodsToOverride(mainClassElement);
        methodsToOverride.forEach(m -> imports.addAll(m.getImportPaths()));

        final JavaClass mainClassImpl = mainClass.impl();
        JavaFileObject file;
        try {
            file = filer.createSourceFile(mainClassImpl.toString(), originatingElement);
        } catch (IOException e) {
            // Already created or user-provided, skip
            return;
        }
        try (Writer writer = file.openWriter()) {
            writer.write("package " + mainClassImpl.getPackagePath() + ";\n\n");
            for (String importPath : imports) {
                writer.write("import " + importPath + ";\n");
            }
            writer.write(String.format(
                    "%n"
                            + "public final class %1$s extends %2$s implements %3$s {%n"
                            + "\tprivate %4$s delegate;%n"
                            + "%n"
                            + "\tpublic void setDelegate(final %4$s delegate) {%n"
                            + "\t\tthis.delegate = delegate;%n"
                            + "\t}%n%n",
                    mainClassImpl.getClassName(),
                    mainClass.getClassName(),
                    delegateApplication.getClassName(),
                    application.getClassName()
            ));
            for (OverrideMethod method : methodsToOverride) {
                String[] code = method.getMethodCode().split("\n");
                for (String line : code) writer.write("\t" + line + "\n");
                writer.write("\n");
            }
            writer.write("}\n");
        }
    }

    /**
     * Extracts the {@link LifecycleApplication} methods to override from the main class.
     *
     * @param mainClassElement the element representing the main class
     * @return the set of methods to override
     */
    @NotNull Set<OverrideMethod> extractMethodsToOverride(final @NotNull TypeElement mainClassElement) {
        Set<OverrideMethod> methodsToOverride = new HashSet<>();
        List<ExecutableElement> classMethods = ElementFilter.methodsIn(mainClassElement.getEnclosedElements());

        for (Method method : Reflect.on(LifecycleApplication.class).getMethods(m ->
                !Modifier.isStatic(m.getModifiers()) && Modifier.isAbstract(m.getModifiers())
        ))
            if (classMethods.stream().noneMatch(m ->
                    m.getSimpleName().toString().equals(method.getName())
                            && m.getParameters().size() == method.getParameters().length
                            && !m.getModifiers().contains(javax.lang.model.element.Modifier.ABSTRACT)
            )) methodsToOverride.add(OverrideMethod.from(
                    method,
                    method.getDeclaringClass().equals(Application.class)
            ));

        return methodsToOverride;
    }

    @Value
    static class OverrideMethod {
        @NotNull List<String> importPaths;
        @NotNull String methodCode;

        /**
         * Creates an overridden method from the given method.
         *
         * @param method   the method
         * @param delegate whether the method should be delegated to a delegate field
         * @return the overridden method
         */
        public static @NotNull MainClassGenerator.OverrideMethod from(
                final @NotNull Method method,
                final boolean delegate
        ) {
            if (method.getParameterCount() > 0)
                throw new UnsupportedOperationException("Method with parameters are not supported yet");
            List<String> imports = new ArrayList<>();
            StringBuilder methodCode = new StringBuilder("@Override\npublic ");
            Type returnType = Reflect.on(method.getGenericReturnType()).toWrapper().get();
            if (returnType instanceof Class<?>) {
                Class<?> returnClass = (Class<?>) returnType;
                String returnTypePath = returnClass.getName();
                if (!returnClass.equals(Void.TYPE) && !returnTypePath.startsWith("java.lang"))
                    imports.add(returnTypePath);
                methodCode.append(method.getReturnType().getSimpleName());
            } else if (returnType instanceof TypeVariable) {
                TypeVariable<?> typeVariable = (TypeVariable<?>) returnType;
                String name = typeVariable.getName();
                methodCode.append("<").append(name).append("> ").append(name);
            } else throw new UnsupportedOperationException(String.format(
                    "Unsupported return type '%s' in method: %s ",
                    returnType, method.getName()
            ));
            methodCode.append(" ").append(method.getName()).append("() {\n");
            if (delegate) {
                methodCode.append("\t");
                if (!returnType.equals(Void.TYPE)) methodCode.append("return ");
                methodCode.append("delegate.").append(method.getName()).append("();\n");
            }
            methodCode.append("}\n");
            return new OverrideMethod(imports, methodCode.toString());
        }

    }

}
