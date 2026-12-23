package it.fulminazzo.blocksmith.application.example;

import java.lang.annotation.*;

/**
 * Annotation used to mark {@link Config} fields.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ConfigAnnotation {
}
