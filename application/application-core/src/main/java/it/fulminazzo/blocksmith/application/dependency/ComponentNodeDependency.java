package it.fulminazzo.blocksmith.application.dependency;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import it.fulminazzo.blocksmith.application.ComponentNode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

/**
 * Identifies a dependency of an application component in the form of another component.
 *
 * @see ComponentNode
 * @see ComponentDependency
 */
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ComponentNodeDependency extends ComponentDependency {
    @NotNull ComponentNode componentNode;

    /**
     * Instantiates a new Component node dependency.
     *
     * @param path          the path
     * @param componentNode the component node
     */
    @SuppressFBWarnings("EI_EXPOSE_REP2")
    public ComponentNodeDependency(
            final @NotNull String path,
            final @NotNull ComponentNode componentNode
    ) {
        super(path);
        this.componentNode = componentNode;
    }

    /**
     * Gets the full path of the dependency.
     *
     * @return the full path
     */
    @Override
    public @NotNull String getFullPath() {
        String basePath = componentNode.getName();
        if (!getPath().isEmpty()) basePath += "." + getPath();
        return basePath;
    }

    @Override
    protected @NotNull Type getDependencyType() {
        return componentNode.getType();
    }

    @Override
    protected @NotNull Object getBaseDependency() {
        return componentNode.get();
    }

}
