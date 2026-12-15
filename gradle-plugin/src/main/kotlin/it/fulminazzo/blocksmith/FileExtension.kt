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
