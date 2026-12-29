package de.waifjyux.blockflow.api;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.nio.file.Path;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

/**
 * A project = a folder in {@code plugins/BlockFlow/projects/} containing models, animations and flows.
 */
@ApiStatus.NonExtendable
public interface BlockFlowProject {

    /** Name of the project (= folder name). */
    String getName();

    /**
     * The folder of the project. Plugins may keep their own files in a folder in it; BlockFlow only reads and writes
     * its own (project.json, models, animations, flows, placed and .editor). Moving or deleting the project then takes them along.
     */
    Path getFolder();

    /** @return the model, or {@code null} if the project has no model with this name */
    @Nullable Model getModel(String name);

    /** @return the animation, or {@code null} if the project has no animation with this name */
    @Nullable Animation getAnimation(String name);

    Collection<Model> getModels();

    Collection<Animation> getAnimations();

    /** @return the flow, or {@code null} if the project has no flow with this name */
    @Nullable Flow getFlow(String name);

    Collection<Flow> getFlows();

    /**
     * How many mistakes were found in the files of the project when they were last read; the server log explains each.
     * Files with mistakes are not used. After a reload, their previous version stays in use.
     */
    int getErrorCount();

    /**
     * {@code true} once loading the project has finished. Single models or animations that could not be loaded
     * report that through their own {@code isReady()} / {@code whenReady()}.
     */
    boolean isReady();

    /**
     * Completes once loading the project has finished. Callbacks run on the main thread.
     * Single models or animations that could not be loaded fail their own {@code whenReady()} instead.
     */
    CompletableFuture<BlockFlowProject> whenReady();
}
