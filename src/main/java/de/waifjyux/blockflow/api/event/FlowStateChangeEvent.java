package de.waifjyux.blockflow.api.event;

import de.waifjyux.blockflow.api.PlacedFlow;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/** A placed flow went on to another state. Always fired on the main thread. */
public final class FlowStateChangeEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final PlacedFlow placedFlow;
    private final String from;
    private final String to;
    private final @Nullable Player player;

    @ApiStatus.Internal
    public FlowStateChangeEvent(PlacedFlow placedFlow, String from, String to, @Nullable Player player) {
        this.placedFlow = placedFlow;
        this.from = from;
        this.to = to;
        this.player = player;
    }

    public PlacedFlow getPlacedFlow() {
        return placedFlow;
    }

    /** Id of the state before. */
    public String getFrom() {
        return from;
    }

    /** Id of the new state. */
    public String getTo() {
        return to;
    }

    /** The player who triggered it (or something before it), {@code null} if nobody did or they are offline. */
    public @Nullable Player getPlayer() {
        return player;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
