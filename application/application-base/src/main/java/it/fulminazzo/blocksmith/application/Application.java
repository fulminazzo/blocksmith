package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.conversion.Convertible;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.File;
import java.util.Locale;

/**
 * Represents an application instance managed by a host environment.
 * <br>
 * Custom applications should look for the {@code BlocksmithApplication} class
 * in the {@code application-core} module.
 */
public interface Application extends Convertible {

    /**
     * Gets the full name of the application.
     *
     * @return the full name
     */
    default @NotNull String getFullName() {
        return String.format("%s v%s", getName(), getVersion());
    }

    /**
     * Gets the name of the application in lower case.
     * Mainly used for ID purposes.
     *
     * @return the name in lower case
     */
    default @NotNull String getLowerCaseName() {
        return getName().toLowerCase(Locale.ROOT);
    }

    /**
     * Gets the name of the application.
     *
     * @return the name
     */
    @NotNull String getName();

    /**
     * Gets the version of the application.
     *
     * @return the version
     */
    @NotNull String getVersion();

    /**
     * Gets the folder where all the data necessary for
     * the functioning of the application should be stored.
     *
     * @return the folder
     */
    @NotNull File getDataFolder();

    /**
     * Gets the logger of the application.
     *
     * @return the logger
     */
    @NotNull Logger getLogger();

    /**
     * Gets the host where the application is currently running.
     * Because the host is different based on the platform,
     * this method returns a generic object which should
     * be treated carefully (to avoid cast exceptions).
     *
     * @param <H> the type of the host
     * @return the host
     */
    <H> @NotNull H getHost();

}
