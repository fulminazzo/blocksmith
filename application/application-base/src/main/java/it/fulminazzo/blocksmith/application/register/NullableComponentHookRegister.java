package it.fulminazzo.blocksmith.application.register;

import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import org.jetbrains.annotations.NotNull;

/**
 * A {@link ComponentHookRegister} for nullable components.
 * <br>
 * Automatically sets on shutdown the component to {@code null}.
 *
 * @see ComponentHookRegister
 */
public interface NullableComponentHookRegister extends ComponentHookRegister {

    @Override
    default @NotNull ExtensionAnnotationHook onShutdown() {
        return (context, component) -> component.set(null);
    }

}
