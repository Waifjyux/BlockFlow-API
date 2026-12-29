package de.waifjyux.blockflow.api;

import org.bukkit.Location;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;

/**
 * A model made of block displays (e.g. a locomotive or a wagon).
 */
@ApiStatus.NonExtendable
public interface Model {

    /** Name of the model (= file name without {@code .json}). */
    String getName();

    BlockFlowProject getProject();

    /**
     * Shows the model standing still (without animation) at the location.
     * The yaw of the location rotates the model.
     * If the model is still loading, it appears automatically as soon as it is ready.
     */
    ShownModel show(Location location);

    /** Like {@link #show(Location)}, but only these players see it, see {@link ShownModel#setVisibleTo}. */
    ShownModel show(Location location, Collection<? extends Player> visibleTo);

    /** {@code true} once the model is loaded. */
    boolean isReady();

    /** Completes once the model is loaded. Callbacks run on the main thread. */
    CompletableFuture<Model> whenReady();
}
