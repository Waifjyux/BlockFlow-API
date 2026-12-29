package de.waifjyux.blockflow.api.event;

import de.waifjyux.blockflow.api.BlockFlowProject;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;

/**
 * A project was reloaded or saved in the editor, and the new version is now in use. Running animations of the
 * project have switched to the new version seamlessly (animations that were deleted have ended with
 * {@link AnimationEndEvent.Reason#PROJECT_RELOADED}).
 * <p>
 * The project, model and animation objects stay the same, so references you keep remain valid.
 * Always fired on the main thread.
 */
public final class ProjectUpdatedEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final BlockFlowProject project;

    @ApiStatus.Internal
    public ProjectUpdatedEvent(BlockFlowProject project) {
        this.project = project;
    }

    /** The updated project. */
    public BlockFlowProject getProject() {
        return project;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
