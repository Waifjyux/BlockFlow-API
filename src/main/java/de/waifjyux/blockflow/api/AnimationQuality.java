package de.waifjyux.blockflow.api;

import java.util.Locale;

/**
 * How exactly the players' game follows an animation, and how much network traffic that costs.
 * <p>
 * The client moves display entities smoothly on its own, but only in straight lines. Curves (easing, turning around
 * a pivot, paths) are sent as several straight pieces. Higher quality = more, shorter pieces = closer to the exact
 * curve, but more packets.
 * <p>
 * Each animation file has its own quality (set in the editor, {@link #STANDARD} if not set);
 * {@link PlayOptions.Builder#quality(AnimationQuality)} can override it when playing.
 */
public enum AnimationQuality {

    /** Pieces may be off by up to 4× the standard (1/8 block by default). Least traffic. */
    LOW(4),
    /** Pieces may be off by up to 2× the standard (1/16 block by default). */
    MEDIUM(2),
    /** The default: pieces are off by at most the configured tolerance (1/32 block by default). */
    STANDARD(1),
    /** Pieces may be off by at most half the standard (1/64 block by default). */
    HIGH(0.5),
    /** An update every tick for everything that moves: as exact as the game can show it. Most traffic. */
    PERFECT(0.5);

    private final double toleranceFactor;

    AnimationQuality(double toleranceFactor) {
        this.toleranceFactor = toleranceFactor;
    }

    /** Factor on the configured tolerance (how far the smooth client movement may differ from the exact one). */
    public double getToleranceFactor() {
        return toleranceFactor;
    }

    /** Name as used in animation files and the editor, e.g. {@code "high"}. */
    public String getId() {
        return name().toLowerCase(Locale.ROOT);
    }

    /**
     * The quality with this {@link #getId() id} (case does not matter).
     *
     * @throws IllegalArgumentException if there is none
     */
    public static AnimationQuality fromId(String id) {
        for (AnimationQuality quality : values()) {
            if (quality.getId().equalsIgnoreCase(id)) {
                return quality;
            }
        }
        throw new IllegalArgumentException("unknown quality '" + id + "' (low, medium, standard, high or perfect)");
    }
}
