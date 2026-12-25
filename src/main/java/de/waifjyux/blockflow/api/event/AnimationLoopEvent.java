package de.waifjyux.blockflow.api.event;

import de.waifjyux.blockflow.api.RunningAnimation;
import org.bukkit.event.HandlerList;

/**
 * A looping animation reached its end and starts over.
 */
public final class AnimationLoopEvent extends AnimationEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    public AnimationLoopEvent(RunningAnimation runningAnimation) {
        super(runningAnimation);
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
