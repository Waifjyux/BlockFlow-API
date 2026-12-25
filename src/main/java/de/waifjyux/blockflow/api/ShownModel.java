package de.waifjyux.blockflow.api;

import org.bukkit.Location;

/**
 * A model shown with {@link Model#show(Location)}.
 */
public interface ShownModel {

    Model getModel();

    Location getLocation();

    /** Removes the model for all players. */
    void remove();

    boolean isRemoved();
}
