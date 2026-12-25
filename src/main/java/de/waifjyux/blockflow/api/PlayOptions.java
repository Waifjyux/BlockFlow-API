package de.waifjyux.blockflow.api;

import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Settings for playing an animation. Immutable, created with {@link #builder()}.
 *
 * <pre>{@code
 * PlayOptions options = PlayOptions.builder()
 *         .loop(true)
 *         .speed(0.5)
 *         .build();
 * }</pre>
 */
public final class PlayOptions {

    private static final PlayOptions DEFAULT = builder().build();

    private final boolean loop;
    private final double speed;
    private final int startAtTick;
    private final boolean rotateWithLocation;
    private final @Nullable Set<UUID> visibleTo;
    private final @Nullable AnimationQuality quality;

    private PlayOptions(Builder builder) {
        this.loop = builder.loop;
        this.speed = builder.speed;
        this.startAtTick = builder.startAtTick;
        this.rotateWithLocation = builder.rotateWithLocation;
        this.visibleTo = builder.visibleTo == null ? null : Set.copyOf(builder.visibleTo);
        this.quality = builder.quality;
    }

    /** Default: play once, normal speed, from tick 0, rotated by yaw, visible to everyone in range. */
    public static PlayOptions defaults() {
        return DEFAULT;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** A builder with the same values as these options, to create a modified copy. */
    public Builder toBuilder() {
        Builder builder = new Builder();
        builder.loop = loop;
        builder.speed = speed;
        builder.startAtTick = startAtTick;
        builder.rotateWithLocation = rotateWithLocation;
        builder.visibleTo = visibleTo == null ? null : new HashSet<>(visibleTo);
        builder.quality = quality;
        return builder;
    }

    public boolean isLoop() {
        return loop;
    }

    public double getSpeed() {
        return speed;
    }

    public int getStartAtTick() {
        return startAtTick;
    }

    public boolean isRotateWithLocation() {
        return rotateWithLocation;
    }

    /** {@code true} if all players in range see the animation. */
    public boolean isVisibleToEveryone() {
        return visibleTo == null;
    }

    /** Players allowed to see the animation, or {@code null} = everyone in range. */
    public @Nullable Set<UUID> getVisibleTo() {
        return visibleTo;
    }

    /** The quality to play with, or {@code null} = the quality saved in the animation. */
    public @Nullable AnimationQuality getQuality() {
        return quality;
    }

    public static final class Builder {

        private boolean loop = false;
        private double speed = 1.0;
        private int startAtTick = 0;
        private boolean rotateWithLocation = true;
        private @Nullable Set<UUID> visibleTo = null;
        private @Nullable AnimationQuality quality = null;

        private Builder() {
        }

        /** Start over at the end. Default: {@code false}. */
        public Builder loop(boolean loop) {
            this.loop = loop;
            return this;
        }

        /**
         * Playback speed: 1 = normal, 0.5 = half as fast, 2 = twice as fast. Default: 1.
         * With uneven factors, durations are rounded to whole ticks.
         *
         * @throws IllegalArgumentException if {@code speed} is not greater than 0
         */
        public Builder speed(double speed) {
            if (!(speed > 0) || !Double.isFinite(speed)) {
                throw new IllegalArgumentException("speed must be greater than 0: " + speed);
            }
            this.speed = speed;
            return this;
        }

        /**
         * The tick the animation starts at. Default: 0.
         *
         * @throws IllegalArgumentException if {@code tick} is negative
         */
        public Builder startAtTick(int tick) {
            if (tick < 0) {
                throw new IllegalArgumentException("tick must not be negative: " + tick);
            }
            this.startAtTick = tick;
            return this;
        }

        /** Rotate the whole animation by the yaw (facing direction) of the location. Default: {@code true}. */
        public Builder rotateWithLocation(boolean rotateWithLocation) {
            this.rotateWithLocation = rotateWithLocation;
            return this;
        }

        /**
         * How exactly players see the animation, instead of the quality saved in the animation (set in the editor).
         * Higher quality costs more network traffic. Default: {@code null} = the animation's own quality.
         * <p>
         * A quality other than the animation's own is calculated the first time it is used; until then the
         * animation waits (like while loading, see {@link RunningAnimation#isWaitingForLoading()}).
         */
        public Builder quality(@Nullable AnimationQuality quality) {
            this.quality = quality;
            return this;
        }

        /** Only these players see the animation (e.g. for cutscenes). Default: everyone in range. */
        public Builder onlyVisibleTo(Player... players) {
            return onlyVisibleTo(Arrays.asList(players));
        }

        /** Only these players see the animation (e.g. for cutscenes). Default: everyone in range. */
        public Builder onlyVisibleTo(Collection<? extends Player> players) {
            Set<UUID> ids = new HashSet<>();
            for (Player player : players) {
                ids.add(player.getUniqueId());
            }
            this.visibleTo = ids;
            return this;
        }

        /** Make it visible to everyone in range again. */
        public Builder visibleToEveryone() {
            this.visibleTo = null;
            return this;
        }

        public PlayOptions build() {
            return new PlayOptions(this);
        }
    }
}
