package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.annotation.Empty;
import org.jetbrains.annotations.Nullable;

abstract class ConfiguredApplication extends MockApplicationHelper {

    @Empty
    @Nullable Integer versionConfig;

    @Empty
    @Nullable MockConfig config;

}
