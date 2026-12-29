package de.waifjyux.blockflow.api;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;

import java.util.Collection;

/**
 * A model shown with {@link Model#show}.
 */
@ApiStatus.NonExtendable
public interface ShownModel {

    Model getModel();

    Location getLocation();

    /**
     * Only these players see the model from now on. They still see it after they leave and join again.
     */
    void setVisibleTo(Collection<? extends Player> players);

    /** Everyone in range sees the model from now on. */
    void setVisibleToEveryone();

    /** Removes the model for all players. */
    void remove();

    boolean isRemoved();
}
