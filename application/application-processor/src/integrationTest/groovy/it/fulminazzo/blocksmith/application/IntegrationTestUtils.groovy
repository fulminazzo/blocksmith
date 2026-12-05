package it.fulminazzo.blocksmith.application


import javax.annotation.processing.AbstractProcessor
import javax.annotation.processing.RoundEnvironment
import javax.lang.model.SourceVersion
import javax.lang.model.element.TypeElement
import javax.tools.JavaFileObject
import javax.tools.SimpleJavaFileObject
import javax.tools.StandardLocation
import javax.tools.ToolProvider

/**
 * A collection of utilities for this module
 */
class IntegrationTestUtils {

    /**
     * Creates a new Java compilation task with the given parameters,
     * to simulate the partial functioning of a {@link PluginGenerator}
     * called by an annotation processor.
     *
     * @param generatedSources the directory where the generated sources will be placed
     * @param descriptorFile the descriptor file (used as marker to stop the compilation task)
     * @param applicationClass the main class of the application
     * @param createPluginGenerator a function that creates a {@link PluginGenerator}.
     *                              It takes as input the requesting element and filer
     * @return {@code true} if compilation was successful
     */
    static boolean callPluginGeneratorCompileTask(
            final File generatedSources,
            final File descriptorFile,
            final JavaClass applicationClass,
            final Closure<PluginGenerator> createPluginGenerator
    ) {
        def compiler = ToolProvider.systemJavaCompiler

        try (def fileManager = compiler.getStandardFileManager(null, null, null)) {
            fileManager.setLocation(StandardLocation.SOURCE_OUTPUT, [generatedSources])
            fileManager.setLocation(StandardLocation.CLASS_OUTPUT, [generatedSources])

            def task = compiler.getTask(
                    null,
                    fileManager,
                    null,
                    ['-proc:only'],
                    null,
                    [source(applicationClass)]
            )

            task.processors = [new AbstractProcessor() {

                @Override
                Set<String> getSupportedAnnotationTypes() {
                    return ['*'].toSet()
                }

                @Override
                SourceVersion getSupportedSourceVersion() {
                    return SourceVersion.latestSupported()
                }

                @Override
                boolean process(final Set<? extends TypeElement> set, final RoundEnvironment environment) {
                    if (environment.processingOver() || descriptorFile.exists()) return false
                    def element = environment.rootElements.iterator().next()
                    createPluginGenerator(element, processingEnv.filer).generateFiles()
                    return false
                }
            }]

            return task.call()
        }
    }

    static JavaFileObject source(final JavaClass applicationClass) {
        return new SimpleJavaFileObject(URI.create("string:///${applicationClass}.java"), JavaFileObject.Kind.SOURCE) {

            @Override
            CharSequence getCharContent(final boolean ignore) {
                return "class ${applicationClass.className} {}"
            }

        }
    }

}
