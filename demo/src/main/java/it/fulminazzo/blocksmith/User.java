package it.fulminazzo.blocksmith;

import it.fulminazzo.blocksmith.validation.annotation.Alphabetical;
import it.fulminazzo.blocksmith.validation.annotation.NonNull;
import it.fulminazzo.blocksmith.validation.annotation.Range;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents a user entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {

    @NonNull(exceptionMessage = "User 'id' cannot be null")
    @NotNull UUID id;

    @NonNull(exceptionMessage = "User 'name' cannot be null")
    @Alphabetical(exceptionMessage = "User 'name' must be alphabetical")
    @NotNull String name;

    @NonNull(exceptionMessage = "User 'age' cannot be null")
    @Range(min = 18, max = 100, exceptionMessage = "User 'age' must be between 18 and 100")
    @NotNull Integer age;

}
