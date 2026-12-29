package de.waifjyux.blockflow.api;

import org.bukkit.Location;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

/**
 * A saved animation for one model of the project.
 *
 * <pre>{@code
 * // simple: starts automatically as soon as the animation is loaded
 * animation.play(location);
 *
 * // or wait for loading yourself
 * animation.whenReady().thenAccept(anim -> anim.play(location));
 * }</pre>
 */
@ApiStatus.NonExtendable
public interface Animation {

    /** Name of the animation (= file name without {@code .json}). */
    String getName();

    BlockFlowProject getProject();

    /** The model this animation moves, or {@code null} while the animation is still loading or could not be loaded. */
    @Nullable Model getModel();

    /** Length in ticks (20 ticks = 1 second), or 0 while the animation is still loading or could not be loaded. */
    int getLengthInTicks();

    /** Plays the animation with default options (once, normal speed, visible to everyone in range). */
    RunningAnimation play(Location location);

    /**
     * Plays the animation at the location.
     * If the animation is still loading, it starts automatically as soon as it is ready.
     */
    RunningAnimation play(Location location, PlayOptions options);

    /** {@code true} once the animation is loaded and precomputed. */
    boolean isReady();

    /**
     * Completes once the animation is loaded and precomputed.
     * Callbacks run on the main thread. If loading fails, the future completes exceptionally.
     */
    CompletableFuture<Animation> whenReady();
}
