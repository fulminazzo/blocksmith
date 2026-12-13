package it.fulminazzo.blocksmith;

import it.fulminazzo.blocksmith.config.Comment;
import it.fulminazzo.blocksmith.config.MyServerConfig;
import lombok.Getter;
import lombok.Setter;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import it.fulminazzo.blocksmith.validation.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

/**
 * The blocksmith configuration
 */
@Value
public class BlocksmithEnhancedConfigExternalConfigClasses {

    /**
     * This field has remained untouched by Blocksmith,
     * assuming the user has specified a custom configuration section bean.
     * If this is not the case, either remove the import or the field
     * and re-generate the configuration class.
     */
    @Comment({
            "Server settings of the application.",
            "Set these accordingly!"
    })
    @NotNull
    @NonNull
    private MyServerConfig server;

    @Comment("Name of the application")
    @NotNull
    @NonNull
    @Alphabetical
    private String name = "blocksmith";

    @NotNull
    @NonNull
    private List<String> authors = new ArrayList<>(Arrays.asList("Fulminazzo"));

    @Nullable
    private Object lastUpdate = null;

}
