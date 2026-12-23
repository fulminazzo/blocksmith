package it.fulminazzo.blocksmith.application.register;

import it.fulminazzo.blocksmith.application.ApplicationException;
import it.fulminazzo.blocksmith.application.ExtensionAnnotationHook;
import org.jetbrains.annotations.NotNull;

import java.io.Closeable;

/**
 * A {@link ComponentHookRegister} for {@link Closeable} components.
 * <br>
 * Automatically closes the component on shutdown.
 *
 * @see ComponentHookRegister
 */
public interface CloseableComponentHookRegister extends ComponentHookRegister {

    @Override
    default @NotNull ExtensionAnnotationHook onShutdown() {
        return (context, component) -> {
            Closeable closeable = component.get(Closeable.class);
            if (closeable != null)
                try {
                    closeable.close();
                } catch (Exception e) {
                    throw new ApplicationException(e);
                }
        };
    }

}
