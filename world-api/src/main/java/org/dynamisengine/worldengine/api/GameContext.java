package org.dynamisengine.worldengine.api;

import java.util.Objects;
import java.util.function.Supplier;
import org.dynamisengine.core.lifecycle.InitContext;
import org.dynamisengine.core.lifecycle.WorldEngineState;
import org.dynamisengine.core.lifecycle.WorldTelemetrySnapshot;
import org.dynamisengine.ecs.api.world.World;
import org.dynamisengine.scenegraph.api.SceneGraph;

/**
 * The facade-level context passed to {@link WorldApplication} lifecycle hooks.
 *
 * Wraps the core {@link InitContext} (assets, session, world, sceneGraph) and
 * adds timing and engine state information that game developers need.
 *
 * <h2>Naming Convention</h2>
 * <ul>
 *   <li>{@link InitContext} — core orchestration context (lean, internal-facing)</li>
 *   <li>{@link GameContext} — facade-level context for game developers (enriched)</li>
 * </ul>
 *
 * Game developers use {@code GameContext}. Engine internals use {@code InitContext}.
 * There is no ambiguity.
 *
 * @param world          the core world context (assets, session, ECS world, scene graph)
 * @param tick           current tick number
 * @param elapsedSeconds total elapsed time since engine start, in seconds
 * @param engineState    current lifecycle state
 */
public record GameContext(
        InitContext world,
        long tick,
        double elapsedSeconds,
        WorldEngineState engineState,
        Runnable stopRequester,
        Supplier<WorldTelemetrySnapshot> telemetrySupplier) {

    public GameContext {
        Objects.requireNonNull(world, "world context must not be null");
        Objects.requireNonNull(engineState, "engineState must not be null");
    }

    /** Request the engine to stop after the current tick. */
    public void requestStop() {
        if (stopRequester != null) stopRequester.run();
    }

    /**
     * Capture a structured telemetry snapshot of the entire engine.
     * Returns null if telemetry is not available (e.g., during init).
     */
    public WorldTelemetrySnapshot telemetry() {
        return telemetrySupplier != null ? telemetrySupplier.get() : null;
    }

    /** Convenience: direct access to the ECS world. */
    public World ecsWorld() {
        return world.service(World.class);
    }

    /** Convenience: direct access to the scene graph. */
    public SceneGraph sceneGraph() {
        return world.service(SceneGraph.class);
    }
}
