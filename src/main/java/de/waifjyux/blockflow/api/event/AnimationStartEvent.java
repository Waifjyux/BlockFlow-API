package de.waifjyux.blockflow.api.event;

import de.waifjyux.blockflow.api.RunningAnimation;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;

/**
 * An animation is starting. Only fired once the animation is loaded and actually becomes visible.
 * Cancelling prevents the start; the animation then counts as stopped.
 */
public final class AnimationStartEvent extends AnimationEvent implements Cancellable {

    private static final HandlerList HANDLERS = new HandlerList();

    private boolean cancelled;

    @ApiStatus.Internal
    public AnimationStartEvent(RunningAnimation runningAnimation) {
        super(runningAnimation);
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
