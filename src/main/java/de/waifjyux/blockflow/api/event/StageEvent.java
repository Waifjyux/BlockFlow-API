package de.waifjyux.blockflow.api.event;

import de.waifjyux.blockflow.api.Stage;
import org.bukkit.event.Event;
import org.jetbrains.annotations.ApiStatus;

/** Base of all events of a {@link Stage}. Always fired on the main thread. */
public abstract class StageEvent extends Event {

    private final Stage stage;

    @ApiStatus.Internal
    protected StageEvent(Stage stage) {
        this.stage = stage;
    }

    public Stage getStage() {
        return stage;
    }
}
