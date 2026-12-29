package de.waifjyux.blockflow.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;

import java.util.Collection;

/**
 * An animation that is currently playing. Returned by {@link Animation#play}.
 */
@ApiStatus.NonExtendable
public interface RunningAnimation {

    Animation getAnimation();

    /** The location the animation is played at. */
    Location getLocation();

    /** The options the animation was started with. Later changes are not in there. */
    PlayOptions getOptions();

    /**
     * Only these players see the animation from now on. They still see it after they leave and join again.
     */
    void setVisibleTo(Collection<? extends Player> players);

    /** Everyone in range sees the animation from now on. */
    void setVisibleToEveryone();

    /** Pauses the animation. The blocks stay where they are and remain visible. */
    void pause();

    /** Continues a paused animation. */
    void resume();

    boolean isPaused();

    /** Ends the animation and removes all blocks for all players. Cannot be used afterwards. */
    void stop();

    boolean isStopped();

    /**
     * {@code true} while the animation is still loading and therefore not visible yet.
     * It starts automatically afterwards.
     */
    boolean isWaitingForLoading();

    /** Current point in time in ticks. */
    int getAnimationTick();

    /**
     * Jumps to a point in time immediately. Also works while paused.
     *
     * @throws IllegalArgumentException if {@code tick} is outside 0 to {@link Animation#getLengthInTicks()}
     */
    void setAnimationTick(int tick);

    double getSpeed();

    /**
     * Changes the playback speed: 1 = normal, 0.5 = half as fast, 2 = twice as fast.
     *
     * @throws IllegalArgumentException if {@code speed} is not greater than 0
     */
    void setSpeed(double speed);

    boolean isLooping();

    /** Whether to start over at the end. */
    void setLooping(boolean looping);
}
