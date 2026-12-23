package it.fulminazzo.blocksmith.application.register;

import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import org.jetbrains.annotations.NotNull;

import java.io.Closeable;

/**
 * A {@link ComponentHookRegister} for {@link Closeable} nullable components.
 * <br>
 * On shutdown, first it closes the component, then it sets it to null.
 *
 * @see ComponentHookRegister
 */
public interface CloseableNullableComponentHookRegister
        extends CloseableComponentHookRegister, NullableComponentHookRegister {

    @Override
    default @NotNull ExtensionAnnotationHook onShutdown() {
        return (context, component) -> {
            CloseableComponentHookRegister.super.onShutdown().execute(context, component);
            NullableComponentHookRegister.super.onShutdown().execute(context, component);
        };
    }

}
