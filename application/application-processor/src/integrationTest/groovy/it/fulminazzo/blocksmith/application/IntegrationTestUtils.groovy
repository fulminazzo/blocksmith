package it.fulminazzo.blocksmith.application

import it.fulminazzo.blocksmith.application.plugin.JavaClass
import it.fulminazzo.blocksmith.application.plugin.PluginGenerator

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
     * to simulate the partial functioning of a {@link it.fulminazzo.blocksmith.application.plugin.PluginGenerator}
     * called by an annotation processor.
     *
     * @param generatedSources the directory where the generated sources will be placed
     * @param descriptorFile the descriptor file (used as marker to stop the compilation task)
     * @param applicationClass the main class of the application
     * @param createPluginGenerator a function that creates a {@link it.fulminazzo.blocksmith.application.plugin.PluginGenerator}.
     *                              It takes as input the requesting element and filer
     * @return {@code true} if compilation was successful
     */
    static boolean callPluginGeneratorCompileTask(
            final File generatedSources,
            final File descriptorFile,
            final JavaClass applicationClass,
            final Closure<PluginGenerator> createPluginGenerator
    ) {
        return callCompileTask(generatedSources, applicationClass) { e, p ->
            if (descriptorFile.exists()) return false
            createPluginGenerator(e, p.filer).generateFiles()
            return true
        }
    }

    /**
     * Creates a new Java compilation task with the given parameters,
     * to simulate the functioning of an annotation processor.
     *
     * @param generatedSources the directory where the generated sources will be placed
     * @param applicationClass the main class of the application
     * @param processorTask the code to be executed by the annotation processor
     *                      (returns {@code false} if the processor should stop).
     *                      It takes as input the requesting element and processing environment
     * @return {@code true} if compilation was successful
     */
    static boolean callCompileTask(
            final File generatedSources,
            final JavaClass applicationClass,
            final Closure<Boolean> processorTask
    ) {
        def compiler = ToolProvider.systemJavaCompiler
        def fileManager = compiler.getStandardFileManager(null, null, null)

        try {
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

            def processor = new AbstractProcessor() {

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
                    if (environment.processingOver()) return false
                    def element = environment.rootElements.iterator().next()
                    return processorTask.call(element, processingEnv)
                }

            }
            task.processors = [processor]

            return task.call()
        } finally {
            fileManager.close()
        }
    }

    static JavaFileObject source(final JavaClass applicationClass) {
        return new SourceFileObject(applicationClass)
    }

    private static class SourceFileObject extends SimpleJavaFileObject {
        private final String content

        SourceFileObject(final JavaClass applicationClass) {
            super(URI.create("string:///${applicationClass}.java"), Kind.SOURCE)
            this.content = "class ${applicationClass.className} {}"
        }

        @Override
        CharSequence getCharContent(final boolean ignoreEncodingErrors) {
            return content
        }

    }

}
