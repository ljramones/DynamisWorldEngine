package org.dynamisengine.worldengine.runtime.session;

import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import org.dynamisengine.content.api.AssetManager;
import org.dynamisengine.content.core.manifest.AssetManifestBuilder;
import org.dynamisengine.content.runtime.ContentRuntime;
import org.dynamisengine.core.config.DynamisConfig;
import org.dynamisengine.core.lifecycle.InitContext;
import org.dynamisengine.ecs.api.world.World;
import org.dynamisengine.scenegraph.api.SceneGraph;
import org.dynamisengine.scenegraph.core.DefaultSceneGraph;
import org.dynamisengine.session.api.SessionManager;
import org.dynamisengine.session.api.codec.CodecRegistry;
import org.dynamisengine.session.core.codec.DefaultCodecRegistry;
import org.dynamisengine.session.runtime.DefaultSessionManager;
import org.dynamisengine.worldengine.api.config.WorldConfig;
import org.dynamisengine.worldengine.api.lifecycle.WorldBootstrapper;

public final class DefaultWorldBootstrapper implements WorldBootstrapper {

    private final AssetManager assets;
    private final SessionManager session;
    private final CodecRegistry codecRegistry;
    private final Supplier<SceneGraph> sceneGraphFactory;

    public DefaultWorldBootstrapper() {
        this(defaultAssets(), new DefaultSessionManager(), new DefaultCodecRegistry(), DefaultSceneGraph::new);
    }

    public DefaultWorldBootstrapper(CodecRegistry codecRegistry) {
        this(defaultAssets(), new DefaultSessionManager(), codecRegistry, DefaultSceneGraph::new);
    }

    public DefaultWorldBootstrapper(
            AssetManager assets,
            SessionManager session,
            CodecRegistry codecRegistry,
            Supplier<SceneGraph> sceneGraphFactory
    ) {
        this.assets = Objects.requireNonNull(assets, "assets");
        this.session = Objects.requireNonNull(session, "session");
        this.codecRegistry = Objects.requireNonNull(codecRegistry, "codecRegistry");
        this.sceneGraphFactory = Objects.requireNonNull(sceneGraphFactory, "sceneGraphFactory");
    }

    @Override
    public InitContext newGame(WorldConfig config) {
        Objects.requireNonNull(config, "config");
        World world = session.newGame();
        return createContext(world);
    }

    @Override
    public InitContext loadGame(WorldConfig config, Path slotFile) {
        Objects.requireNonNull(config, "config");
        Objects.requireNonNull(slotFile, "slotFile");

        World world = session.load(slotFile, codecRegistry);
        return createContext(world);
    }

    private InitContext createContext(World world) {
        return new InitContext(DynamisConfig.empty(), Map.of(
                AssetManager.class, assets, SessionManager.class, session,
                World.class, world, SceneGraph.class, sceneGraphFactory.get()));
    }

    private static AssetManager defaultAssets() {
        return ContentRuntime.builder()
                .manifest(new AssetManifestBuilder().build())
                .build()
                .assets();
    }
}
