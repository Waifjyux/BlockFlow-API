package de.waifjyux.blockflow.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

/**
 * A fixed place in the world that shows one thing after the other: animations and standing models. Unlike
 * {@link Animation#play}, nothing disappears in between: the blocks move over from one animation to the next, and
 * stay where they are when an animation is over.
 *
 * <pre>{@code
 * Stage chest = BlockFlow.get().createStage(location);
 * chest.setClickable(true);
 * chest.play(idle, PlayOptions.builder().loop(true).build());
 * // later, e.g. in a StageClickEvent:
 * chest.play(open);
 * }</pre>
 *
 * A stage stays until {@link #remove()} is called or the server stops; it is not saved.
 * Changes are applied in the next tick. If an animation or model is still loading, the stage keeps showing what it
 * shows until it is ready.
 */
@ApiStatus.NonExtendable
public interface Stage {

    Location getLocation();

    /**
     * Puts the stage somewhere else, also into another world. What it shows goes on. The blocks jump there, they do not
     * fly; the yaw of the location rotates everything.
     */
    void moveTo(Location location);

    /** Plays an animation once, right away. At the end the blocks stay in their last position. */
    void play(Animation animation);

    /**
     * Plays an animation right away. If the blocks are somewhere else than where the animation starts, they move
     * there first ({@link #setGlideTicks}).
     *
     * @throws IllegalArgumentException if the options contain {@code onlyVisibleTo} or
     *                                  {@code rotateWithLocation(false)}; both belong to the whole stage
     */
    void play(Animation animation, PlayOptions options);

    /**
     * Like {@link #play(Animation, PlayOptions)}, but waits until the current animation is over (a looping one
     * finishes its round). Starts right away if nothing is playing.
     */
    void playWhenFinished(Animation animation, PlayOptions options);

    /** Shows a model standing still, the way it was built. */
    void show(Model model);

    /** Shows nothing. The stage itself stays and can be used again. */
    void hide();

    /** The animation that is playing, or that was played last and is now standing still; otherwise {@code null}. */
    @Nullable Animation getAnimation();

    /** The model shown with {@link #show(Model)}, otherwise {@code null}. */
    @Nullable Model getModel();

    /** {@code true} while an animation is running, {@code false} once it is over. */
    boolean isPlaying();

    /** Current point in time of the animation in ticks. */
    int getAnimationTick();

    /**
     * How long the blocks take to move to the start of the next animation if they are somewhere else.
     * Default: 5 ticks. 0 = they jump.
     *
     * @throws IllegalArgumentException if {@code ticks} is not between 0 and 59
     */
    void setGlideTicks(int ticks);

    int getGlideTicks();

    /** Only these players see the stage from now on. They still see it after they leave and join again. */
    void setVisibleTo(Collection<? extends Player> players);

    /** Everyone in range sees the stage (default). */
    void setVisibleToEveryone();

    /**
     * Whether players can click the blocks, see {@link de.waifjyux.blockflow.api.event.StageClickEvent}.
     * Default: {@code false}. The clickable area follows the shape of the model as it was built; it does not move
     * with the animation. Real blocks behind it cannot be clicked.
     */
    void setClickable(boolean clickable);

    boolean isClickable();

    /** Removes the stage for all players. Cannot be used afterwards. */
    void remove();

    boolean isRemoved();
}
