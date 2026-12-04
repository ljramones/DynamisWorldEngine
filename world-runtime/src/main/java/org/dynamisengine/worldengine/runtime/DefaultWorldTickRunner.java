package org.dynamisengine.worldengine.runtime;

import java.util.Objects;
import org.dynamisengine.core.lifecycle.InitContext;
import org.dynamisengine.ecs.api.world.World;
import org.dynamisengine.ecs.api.world.WorldTick;
import org.dynamisengine.worldengine.api.lifecycle.WorldProjector;
import org.dynamisengine.worldengine.api.lifecycle.WorldTickRunner;

public final class DefaultWorldTickRunner implements WorldTickRunner {

    private final WorldProjector projector;

    public DefaultWorldTickRunner(WorldProjector projector) {
        this.projector = Objects.requireNonNull(projector, "projector");
    }

    @Override
    public void runTick(InitContext ctx, long tick) {
        Objects.requireNonNull(ctx, "ctx");

        ctx.service(World.class).beginTick(new WorldTick(tick));
        projector.project(ctx);
        ctx.service(World.class).endTick();
    }
}
