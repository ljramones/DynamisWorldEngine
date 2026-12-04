package org.dynamisengine.worldengine.api.lifecycle;

import org.dynamisengine.core.lifecycle.InitContext;

public interface WorldTickRunner {

    void runTick(InitContext ctx, long tick);
}
