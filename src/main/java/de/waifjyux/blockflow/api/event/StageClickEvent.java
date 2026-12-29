package de.waifjyux.blockflow.api.event;

import de.waifjyux.blockflow.api.Stage;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;

/**
 * A player clicked a {@link Stage} ({@link Stage#setClickable} must be on). Holding the right mouse button counts as
 * one click.
 */
public final class StageClickEvent extends StageEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final boolean leftClick;

    @ApiStatus.Internal
    public StageClickEvent(Stage stage, Player player, boolean leftClick) {
        super(stage);
        this.player = player;
        this.leftClick = leftClick;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isLeftClick() {
        return leftClick;
    }

    public boolean isRightClick() {
        return !leftClick;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
