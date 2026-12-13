package it.fulminazzo.blocksmith

import java.io.File
import java.nio.file.Path

/**
 * Finds the first continuous path of directories
 * containing only one subdirectory.
 *
 * @return the path
 */
fun File.findMainPackagePath(): Path = toPath().relativize(
    generateSequence(this) { dir ->
        dir.listFiles()?.singleOrNull()?.takeIf { it.isDirectory }
    }.last().toPath()
)

/**
 * Removes the suffix from the file path.
 *
 * @param suffix the suffix
 * @return the stripped file
 * @throws IllegalArgumentException if the file does not end with the suffix
 */
fun File.removeSuffix(suffix: String): File {
    val filePath = toPath().normalize()
    val suffixPath = Path.of(suffix.trimStart('/', '\\')).normalize()

    if (filePath.endsWith(suffixPath)) {
        var current = filePath
        repeat(suffixPath.nameCount) {
            current = current.parent
        }
        return current.toFile()
    } else throw IllegalArgumentException("File $absolutePath does not end with suffix $suffix")
}
