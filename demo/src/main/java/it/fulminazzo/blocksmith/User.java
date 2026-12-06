package it.fulminazzo.blocksmith;

import it.fulminazzo.blocksmith.validation.annotation.Alphabetical;
import it.fulminazzo.blocksmith.validation.annotation.NonNull;
import it.fulminazzo.blocksmith.validation.annotation.Range;
import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents a user entity.
 */
@Value
public class User {

    @NonNull(message = "User 'id' cannot be null")
    @NotNull UUID id;

    @NonNull(message = "User 'name' cannot be null")
    @Alphabetical(message = "User 'name' must be alphabetical")
    @NotNull String name;

    @NonNull(message = "User 'age' cannot be null")
    @Range(min = 18, max = 100, message = "User 'age' must be between 18 and 100")
    @NotNull Integer age;

}
