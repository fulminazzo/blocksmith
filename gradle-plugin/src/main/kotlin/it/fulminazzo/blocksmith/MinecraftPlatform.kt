package it.fulminazzo.blocksmith

/**
 * Represents the Minecraft platforms supported by Blocksmith.
 *
 * @constructor Creates a new MinecraftPlatform
 * @property coordinates the coordinates of the platform
 */
enum class MinecraftPlatform(private val coordinates: Set<String>) {

    /**
     * Represents the Bukkit platform (with its Maven artifacts coordinates).
     */
    BUKKIT("org.spigotmc:spigot-api", "io.papermc.paper:paper-api", "org.bukkit:bukkit", "org.spigotmc:spigot"),

    /**
     * Represents the Bungeecord platform (with its Maven artifacts coordinates).
     */
    BUNGEECORD("net.md-5:bungeecord-api"),

    /**
     * Represents the Velocity platform (with its Maven artifacts coordinates).
     */
    VELOCITY("com.velocitypowered:velocity-api"),

    /**
     * Represents the Folia platform (with its Maven artifacts coordinates).
     */
    FOLIA("dev.folia:folia-api");

    constructor(vararg coordinates: String) : this(coordinates.toSet())

    /**
     * Checks if the given coordinates match any of the coordinates of this platform.
     *
     * @param group the group of the coordinates
     * @param artifact the artifact of the coordinates
     * @return `true` if the condition holds, `false` otherwise
     */
    fun matches(group: String, artifact: String): Boolean = coordinates.any { it == "$group:$artifact" }

    companion object {

        /**
         * Gets the Minecraft platform corresponding to the given coordinates.
         *
         * @param group the group of the coordinates
         * @param artifact the artifact of the coordinates
         * @return the Minecraft platform (if found)
         */
        @JvmStatic
        fun fromCoordinates(group: String, artifact: String): MinecraftPlatform? =
            entries.firstOrNull { it.matches(group, artifact) }

    }

}