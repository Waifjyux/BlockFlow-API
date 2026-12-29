package de.waifjyux.blockflow.api;

import org.bukkit.Location;

import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.ApiStatus;

/**
 * A flow: states that show an animation or a model, and arrows between them that say when it goes on ("a player comes
 * near", "right click") and what happens then ("give a diamond"). Made in the editor, no code needed.
 */
@ApiStatus.NonExtendable
public interface Flow {

    /** Name of the flow (= file name without {@code .json}). */
    String getName();

    BlockFlowProject getProject();

    /** Starts the flow at the location, with the options saved in it. It is not saved: after a restart it is gone. */
    PlacedFlow place(Location location);

    /**
     * Starts the flow at the location. If it is still loading, it starts as soon as it is ready.
     * The yaw of the location rotates everything.
     */
    PlacedFlow place(Location location, FlowOptions options);

    /** {@code true} once the flow is loaded. */
    boolean isReady();

    /** Completes once the flow is loaded. Callbacks run on the main thread. */
    CompletableFuture<Flow> whenReady();
}
