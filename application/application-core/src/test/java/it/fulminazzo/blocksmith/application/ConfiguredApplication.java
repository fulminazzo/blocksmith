package it.fulminazzo.blocksmith.application;

import it.fulminazzo.blocksmith.application.annotation.Empty;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.Nullable;

abstract class ConfiguredApplication extends MockApplicationHelper {

    @Empty
    @Nullable Integer versionConfig;

    @Getter
    @Setter
    @Empty
    @Nullable MockConfig config;

}
