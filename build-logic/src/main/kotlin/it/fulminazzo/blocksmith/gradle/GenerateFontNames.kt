package it.fulminazzo.blocksmith.gradle

import io.github.spannm.figlet4j.FigletFontRegistry
import io.github.spannm.figlet4j.FigletRenderer
import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import java.io.File
import java.util.zip.ZipFile

/**
 * Generates a class containing all the fonts detected in the given JAR files.
 * Adds all the files ending with [EXTENSIONS].
 *
 * @constructor Creates a new GenerateFontNames
 */
abstract class GenerateFontNames : DefaultTask() {

    companion object {
        val EXTENSIONS = listOf("tlf", "flf")

    }

    @get:Input
    abstract val demoText: Property<String>

    @get:Classpath
    abstract val fontJars: ConfigurableFileCollection

    @get:Input
    abstract val packageName: Property<String>

    @get:Input
    abstract val className: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val fontNames = fontJars.files
            .flatMap { f -> ZipFile(f).entries().asSequence() }
            .map { it.name }
            .filter { n -> EXTENSIONS.any { n.endsWith(it) } }
            .map { FontName(it.substringAfterLast('/')) }

        val root = outputDir.get().asFile
        root.deleteRecursively()
        val dir = root.resolve(packageName.get().replace('.', File.separatorChar))
        dir.mkdirs()

        val demo = demoText.get()
        val classSimpleName = className.get()
        dir.resolve("$classSimpleName.java").writeText(buildString {
            appendLine("package ${packageName.get()};")
            appendLine()
            appendLine("public final class $classSimpleName {")
            appendLine()
            fontNames.distinctBy { it.fieldName }.forEach { n ->
                appendLine("\t/**")
                appendLine("\t *<pre>")
                n.render(demo).forEach { appendLine("\t * $it") }
                appendLine("\t *</pre>")
                appendLine("\t */")

                appendLine("\tpublic static final String ${n.fieldName} = \"${n.name}\";\n")
            }
            appendLine("\tprivate Fonts() {")
            appendLine("\t}\n")
            appendLine("}")
        })
    }

}

private class FontName(
    val name: String,
    val fieldName: String
) {
    constructor(resourceName: String) : this(
        resourceName.substringBeforeLast('.'),
        resourceName
            .substringBeforeLast('.')
            .replace(Regex("""[- '"]"""), "_")
            .uppercase()
            .let {
                if (!it.matches(Regex("""^[A-Za-z_$][A-Za-z0-9_$]*$"""))) "_$it"
                else it
            }
    )

    fun render(text: String): List<String> {
        val registry = FigletFontRegistry.loadFont(name)
        val renderer = FigletRenderer(registry).setStrict(false)
        return renderer.render(text).trim('\r', '\n').lines()
            .map { it
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("@", "&#64;")
                .replace("\\", "&#92;")
                .replace("*", "&#42;")
            }
    }

}
