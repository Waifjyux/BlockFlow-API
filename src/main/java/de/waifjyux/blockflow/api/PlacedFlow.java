package de.waifjyux.blockflow.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/** A flow running at a place in the world. Changes are applied in the next tick. */
@ApiStatus.NonExtendable
public interface PlacedFlow {

    Flow getFlow();

    /** The name from {@link FlowOptions.Builder#name}, or {@code null}. */
    @Nullable String getName();

    Location getLocation();

    /** Moves everything to another place. The current states stay. */
    void moveTo(Location location);

    /** Whether every player has their own run. */
    boolean isForEachPlayer();

    /**
     * Changes whether every player has their own run ({@code true}) or everyone shares one ({@code false}), whatever is
     * saved in the flow. If that is a change, it starts from the beginning; how often players used an arrow is kept.
     */
    void setForEachPlayer(boolean forEachPlayer);

    /**
     * Id of the current state.
     *
     * @param player whose run, if every player has their own; ignored otherwise
     * @return {@code null} while loading, or if the player has no run (they have not been near yet)
     */
    @Nullable String getState(@Nullable Player player);

    /**
     * Triggers every arrow of the current state that waits for this signal ("Signal" in the editor).
     *
     * @param player who triggers it, e.g. to receive the reward; {@code null} = nobody in particular (then it goes to
     *               the runs of all players, if every player has their own)
     */
    void sendSignal(String signal, @Nullable Player player);

    /** Starts from the beginning for everyone and forgets how often players used an arrow. */
    void reset();

    /** Forgets how often the player used an arrow, and starts their own run (if they have one) from the beginning. */
    void reset(Player player);

    /** Ends the flow and removes all blocks. Cannot be used afterwards. */
    void remove();

    boolean isRemoved();
}
