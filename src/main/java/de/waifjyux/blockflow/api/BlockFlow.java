package de.waifjyux.blockflow.api;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

/**
 * Entry point of the BlockFlow API.
 *
 * <pre>{@code
 * BlockFlow blockFlow = BlockFlow.get();
 * blockFlow.getProject("station").getAnimation("arrival").play(location);
 * }</pre>
 *
 * All methods of the API may be called from any thread.
 * <p>
 * Newer versions only add to this API, they do not remove or change anything: a plugin made for 1.0 works with every 1.x.
 * To make that possible, only BlockFlow implements the interfaces and creates the events. Enums may get more values, so
 * give a {@code switch} over them a {@code default}.
 */
@ApiStatus.NonExtendable
public interface BlockFlow {

    /**
     * Returns the BlockFlow API.
     *
     * @throws IllegalStateException if the BlockFlow plugin is not enabled
     *                               (is {@code depend: [BlockFlow]} missing in your plugin.yml?)
     */
    static BlockFlow get() {
        BlockFlow blockFlow = Bukkit.getServicesManager().load(BlockFlow.class);
        if (blockFlow == null) {
            throw new IllegalStateException("BlockFlow is not enabled");
        }
        return blockFlow;
    }

    /**
     * Returns a project by its name (folder name in {@code projects/}).
     * The project is available immediately, even while it is still loading in the background.
     *
     * @return the project, or {@code null} if there is no project with this name
     */
    @Nullable BlockFlowProject getProject(String name);

    /** All known projects. */
    Collection<BlockFlowProject> getProjects();

    /**
     * Reloads a project from disk in the background. Running animations keep playing with the old version until
     * the new one is ready and then switch to it seamlessly at their current tick; animations that no longer exist
     * end. A {@link de.waifjyux.blockflow.api.event.ProjectUpdatedEvent} follows. The project object stays the same.
     *
     * @return the reloaded project, or {@code null} if its folder does not exist (anymore)
     */
    @Nullable BlockFlowProject reloadProject(String name);

    /**
     * Reads the projects folder again while the server runs: finds new projects (folders and exported zips), reloads
     * known ones like {@link #reloadProject} and forgets those whose folder is gone. All reading happens in the
     * background.
     *
     * @param names only look at these projects; without names at all of them
     * @return completes on the main thread when everything is loaded and in use. A name without a folder is no
     *         failure, {@link #getProject} then returns {@code null}
     */
    CompletableFuture<Void> reloadProjects(String... names);

    /**
     * Creates a {@link Stage}: a fixed place that shows animations and models one after the other without anything
     * disappearing in between. It shows nothing until {@link Stage#play} or {@link Stage#show}. The yaw of the
     * location rotates everything on it.
     */
    Stage createStage(Location location);

    /** All flows placed with {@link Flow#place} that are not removed. */
    Collection<PlacedFlow> getPlacedFlows();

    /** All stages that are not removed, including those of placed flows. */
    Collection<Stage> getStages();

    /** All animations that are currently running, including paused ones. Stages and models shown with {@link Model#show} are not included. */
    Collection<RunningAnimation> getRunningAnimations();
}
