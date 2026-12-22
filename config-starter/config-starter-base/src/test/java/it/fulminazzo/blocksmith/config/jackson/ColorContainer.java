package it.fulminazzo.blocksmith.config.jackson;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

/**
 * Mock DTO for testing purposes.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ColorContainer {

    Color color = Color.RED;

    /**
     * Mock enum for testing purposes.
     */
    public enum Color {
        RED, GREEN, BLUE

    }

}
