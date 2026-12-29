package de.waifjyux.blockflow.api.event;

import de.waifjyux.blockflow.api.Animation;
import de.waifjyux.blockflow.api.Stage;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;

/**
 * An animation on a {@link Stage} has played to its end (not fired for looping animations). The blocks stay in their
 * last position. Calling {@link Stage#play} in here continues without any pause.
 */
public final class StageFinishedEvent extends StageEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Animation animation;

    @ApiStatus.Internal
    public StageFinishedEvent(Stage stage, Animation animation) {
        super(stage);
        this.animation = animation;
    }

    /** The animation that is over. */
    public Animation getAnimation() {
        return animation;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
