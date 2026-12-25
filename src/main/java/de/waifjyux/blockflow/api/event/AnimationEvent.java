package de.waifjyux.blockflow.api.event;

import de.waifjyux.blockflow.api.RunningAnimation;
import org.bukkit.event.Event;

/**
 * Base of all BlockFlow animation events. Always fired on the main thread.
 */
public abstract class AnimationEvent extends Event {

    private final RunningAnimation runningAnimation;

    protected AnimationEvent(RunningAnimation runningAnimation) {
        this.runningAnimation = runningAnimation;
    }

    /** The affected animation. */
    public RunningAnimation getRunningAnimation() {
        return runningAnimation;
    }
}
