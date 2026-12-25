package de.waifjyux.blockflow.api;

import org.bukkit.Location;

import java.util.concurrent.CompletableFuture;

/**
 * A model made of block displays (e.g. a locomotive or a wagon).
 */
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

    /** {@code true} once the model is loaded. */
    boolean isReady();

    /** Completes once the model is loaded. Callbacks run on the main thread. */
    CompletableFuture<Model> whenReady();
}
