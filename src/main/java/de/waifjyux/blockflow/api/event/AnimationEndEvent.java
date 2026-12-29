package de.waifjyux.blockflow.api.event;

import de.waifjyux.blockflow.api.RunningAnimation;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;

/**
 * An animation has ended. Its blocks are already removed at this point.
 */
public final class AnimationEndEvent extends AnimationEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Reason reason;

    @ApiStatus.Internal
    public AnimationEndEvent(RunningAnimation runningAnimation, Reason reason) {
        super(runningAnimation);
        this.reason = reason;
    }

    /** Why the animation ended. */
    public Reason getReason() {
        return reason;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    public enum Reason {
        /** The animation ran to its end without looping. */
        FINISHED,
        /** {@link RunningAnimation#stop()} was called, or its world was unloaded. */
        STOPPED,
        /** The animation was deleted from its project (reloaded or saved in the editor), or the whole project was removed. */
        PROJECT_RELOADED,
        /** The animation could not be loaded. */
        LOADING_FAILED,
        /** The BlockFlow plugin is being disabled. */
        PLUGIN_DISABLED
    }
}
