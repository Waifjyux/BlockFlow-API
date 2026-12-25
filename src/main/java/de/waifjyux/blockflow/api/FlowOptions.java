package de.waifjyux.blockflow.api;

import org.jspecify.annotations.Nullable;

import java.util.regex.Pattern;

/** Settings for {@link Flow#place(org.bukkit.Location, FlowOptions)}. Immutable, created with {@link #builder()}. */
public final class FlowOptions {

    private static final Pattern NAME = Pattern.compile("[a-z0-9_-]{1,64}");
    private static final FlowOptions DEFAULT = builder().build();

    private final @Nullable String name;
    private final @Nullable Boolean forEachPlayer;

    private FlowOptions(Builder builder) {
        this.name = builder.name;
        this.forEachPlayer = builder.forEachPlayer;
    }

    public static FlowOptions defaults() {
        return DEFAULT;
    }

    public static Builder builder() {
        return new Builder();
    }

    public @Nullable String getName() {
        return name;
    }

    /** {@code null} = as saved in the flow. */
    public @Nullable Boolean getForEachPlayer() {
        return forEachPlayer;
    }

    public static final class Builder {

        private @Nullable String name;
        private @Nullable Boolean forEachPlayer;

        private Builder() {
        }

        /**
         * A name that is the same after every restart. BlockFlow then remembers how often each player used an arrow
         * with "at most X times per player". Default: no name, forgotten when the flow is removed.
         *
         * @throws IllegalArgumentException if the name contains anything but a-z, 0-9, _ and -
         */
        public Builder name(@Nullable String name) {
            if (name != null && !NAME.matcher(name).matches()) {
                throw new IllegalArgumentException("invalid name (allowed: a-z, 0-9, _ and -, max. 64): " + name);
            }
            this.name = name;
            return this;
        }

        /**
         * {@code true}: every player has their own run and sees only that. {@code false}: everyone shares one.
         * Default: as saved in the flow.
         */
        public Builder forEachPlayer(boolean forEachPlayer) {
            this.forEachPlayer = forEachPlayer;
            return this;
        }

        public FlowOptions build() {
            return new FlowOptions(this);
        }
    }
}
