package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.plugin.PluginGenerator;
import it.fulminazzo.blocksmith.application.plugin.PluginPlatform;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.*;
import java.util.function.Predicate;
import javax.annotation.processing.*;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.tools.Diagnostic;

/**
 * A processor for {@link BlocksmithApplication}.
 *
 * @see BlocksmithApplication
 */
@SupportedAnnotationTypes("it.fulminazzo.blocksmith.application.BlocksmithApplication")
@SupportedSourceVersion(SourceVersion.RELEASE_11)
@SupportedOptions({
        BlocksmithApplicationProcessor.PLATFORMS_PATH,
        BlocksmithApplicationProcessor.PROJECT_GROUP,
        BlocksmithApplicationProcessor.PROJECT_NAME,
        BlocksmithApplicationProcessor.PROJECT_VERSION
})
public final class BlocksmithApplicationProcessor extends AbstractProcessor {
    static final @NotNull String PLATFORMS_PATH = "blocksmith.platforms";
    static final @NotNull String PROJECT_GROUP = "blocksmith.project.group";
    static final @NotNull String PROJECT_NAME = "blocksmith.project.name";
    static final @NotNull String PROJECT_VERSION = "blocksmith.project.version";

    private final @NotNull Set<PluginPlatform> requestedPlatforms = new HashSet<>();

    private boolean valid = true;

    private @Nullable String projectGroup;
    private @Nullable String projectName;
    private @Nullable String projectVersion;

    /**
     * Generates the application metadata from the {@link BlocksmithApplication} on the given element.
     *
     * @param typeElement the element
     * @return the metadata
     */
    @NotNull ApplicationMetadata generateApplicationMetadata(final @NotNull TypeElement typeElement) {
        BlocksmithApplication application = Objects.requireNonNull(
                typeElement.getAnnotation(BlocksmithApplication.class)
        );
        return ApplicationMetadata.builder()
                .name(ifNotEmptyOrElse(application.name(), Objects.requireNonNull(projectName)))
                .version(ifNotEmptyOrElse(application.version(), Objects.requireNonNull(projectVersion)))
                .description(ifNotEmptyOrElse(application.description(), null))
                .authors(new HashSet<>(Arrays.asList(getOrElse(a -> a.length > 0,
                        application.authors(),
                        new String[]{Objects.requireNonNull(projectGroup)}
                ))))
                .mainClass(JavaClass.fromString(typeElement.getQualifiedName().toString()))
                .website(ifNotEmptyOrElse(application.website(), null))
                .dependencies(new HashSet<>(Arrays.asList(application.dependencies())))
                .optionalDependencies(new HashSet<>(Arrays.asList(application.optionalDependencies())))
                .build();
    }

    /**
     * Refactors the requested platforms internal set by removing conflicting platforms.
     */
    void refactorPlatforms() {
        if (requestedPlatforms.contains(PluginPlatform.FOLIA))
            requestedPlatforms.removeIf(p -> p == PluginPlatform.BUKKIT);
    }

    @Override
    public synchronized void init(final @NotNull ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        MessagerLogger.setMessager(processingEnv.getMessager());
        try {
            projectGroup = getOptionOrFail(processingEnv, PROJECT_GROUP);
            projectName = getOptionOrFail(processingEnv, PROJECT_NAME);
            projectVersion = getOptionOrFail(processingEnv, PROJECT_VERSION);
        } catch (OptionNotFoundException e) {
            processingEnv.getMessager().printMessage(
                    Diagnostic.Kind.ERROR,
                    "Missing required option -A" + e.getOptionName()
            );
            valid = false;
            return;
        }
        String platforms = processingEnv.getOptions().get(PLATFORMS_PATH);
        if (platforms == null) return;
        String[] rawPlatforms = platforms.split(" *, *");
        for (String platform : rawPlatforms)
            try {
                PluginPlatform pluginPlatform = PluginPlatform.valueOf(platform.toUpperCase(Locale.ROOT));
                requestedPlatforms.add(pluginPlatform);
            } catch (IllegalArgumentException e) {
                processingEnv.getMessager().printMessage(
                        Diagnostic.Kind.ERROR,
                        "Unrecognized platform: " + platform
                );
                requestedPlatforms.clear();
                valid = false;
                return;
            }
        refactorPlatforms();
    }

    @Override
    public boolean process(
            final @NotNull Set<? extends TypeElement> set,
            final @NotNull RoundEnvironment roundEnvironment
    ) {
        if (!valid) return false;
        Set<? extends Element> annotatedElements = roundEnvironment.getElementsAnnotatedWith(
                BlocksmithApplication.class
        );
        if (annotatedElements.size() > 1) {
            for (Element element : annotatedElements) {
                processingEnv.getMessager().printMessage(
                        Diagnostic.Kind.ERROR,
                        "Only a single class or abstract class can be annotated with "
                                + BlocksmithApplication.class.getName(),
                        element
                );
            }
            return false;
        }
        if (annotatedElements.isEmpty()) return true;

        Element element = annotatedElements.iterator().next();
        String annotationName = BlocksmithApplication.class.getName();
        if (element.getKind() != ElementKind.CLASS) {
            processingEnv.getMessager().printMessage(
                    Diagnostic.Kind.ERROR,
                    "Only classes or abstract classes can be annotated with " + annotationName,
                    element
            );
            return false;
        }

        final TypeElement typeElement = (TypeElement) element;
        final ApplicationMetadata applicationMetadata = generateApplicationMetadata(typeElement);

        try {
            MainClassGenerator mainClassGenerator = new MainClassGenerator(
                    applicationMetadata.getMainClass(),
                    element,
                    processingEnv.getFiler()
            );
            mainClassGenerator.generateMainClass(typeElement);
        } catch (IOException e) {
            processingEnv.getMessager().printMessage(
                    Diagnostic.Kind.ERROR,
                    "Error while generating main application class for "
                            + element.getSimpleName() + ": " + e.getMessage(),
                    element
            );
            return false;
        }

        for (PluginPlatform platform : requestedPlatforms)
            try {
                PluginGenerator pluginGenerator = platform.newGenerator(
                        applicationMetadata,
                        element,
                        processingEnv.getFiler()
                );
                pluginGenerator.generateFiles();
            } catch (IOException e) {
                processingEnv.getMessager().printMessage(
                        Diagnostic.Kind.ERROR,
                        String.format("Error while generating %s plugin class for %s: %s",
                                platform.getName(),
                                element.getSimpleName(),
                                e.getMessage()
                        ),
                        element
                );
                return false;
            }

        return true;
    }

    private static String ifNotEmptyOrElse(final String value, final String defaultValue) {
        return !value.trim().isEmpty() ? value : defaultValue;
    }

    private static <T> T getOrElse(final Predicate<T> condition, final T value, final T defaultValue) {
        return condition.test(value) ? value : defaultValue;
    }

    private static @NotNull String getOptionOrFail(
            final @NotNull ProcessingEnvironment environment,
            final @NotNull String optionName
    ) throws OptionNotFoundException {
        String option = environment.getOptions().get(optionName);
        if (option == null) throw new OptionNotFoundException(optionName);
        else return option;
    }

    @RequiredArgsConstructor
    private static final class OptionNotFoundException extends Exception {
        private static final long serialVersionUID = 3886029036617483611L;

        @Getter
        private final @NotNull String optionName;

    }

}
