package org.dynamisengine.worldengine.api.lifecycle;

import java.nio.file.Path;
import org.dynamisengine.core.lifecycle.InitContext;
import org.dynamisengine.worldengine.api.config.WorldConfig;

public interface WorldBootstrapper {

    InitContext newGame(WorldConfig config);

    InitContext loadGame(WorldConfig config, Path slotFile);
}
