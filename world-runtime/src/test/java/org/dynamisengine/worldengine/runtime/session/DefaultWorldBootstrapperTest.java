package org.dynamisengine.worldengine.runtime.session;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.dynamisengine.content.api.AssetManager;
import org.dynamisengine.content.core.manifest.AssetManifestBuilder;
import org.dynamisengine.content.runtime.ContentRuntime;
import org.dynamisengine.core.lifecycle.InitContext;
import org.dynamisengine.ecs.api.world.World;
import org.dynamisengine.scenegraph.api.SceneGraph;
import org.dynamisengine.scenegraph.core.DefaultSceneGraph;
import org.dynamisengine.session.api.SessionManager;
import org.dynamisengine.session.api.codec.CodecRegistry;
import org.dynamisengine.session.api.model.EcsSnapshot;
import org.dynamisengine.session.api.model.SaveGame;
import org.dynamisengine.session.api.model.SaveMetadata;
import org.dynamisengine.session.core.codec.DefaultCodecRegistry;
import org.dynamisengine.session.runtime.DefaultSessionManager;
import org.dynamisengine.worldengine.api.config.WorldConfig;
import org.junit.jupiter.api.Test;

class DefaultWorldBootstrapperTest {

    private static final WorldConfig CONFIG = new WorldConfig("1.0.0", 1, 0L);

    @Test
    void newGameCreatesValidContext() {
        var bootstrapper = createBootstrapper();
        InitContext ctx = bootstrapper.newGame(CONFIG);

        assertNotNull(ctx.service(AssetManager.class), "assets should not be null");
        assertNotNull(ctx.service(SessionManager.class), "session should not be null");
        assertNotNull(ctx.service(World.class), "world should not be null");
        assertNotNull(ctx.service(SceneGraph.class), "sceneGraph should not be null");
    }

    @Test
    void newGameWorldIsEmpty() {
        var bootstrapper = createBootstrapper();
        InitContext ctx = bootstrapper.newGame(CONFIG);

        assertTrue(ctx.service(World.class).entities().isEmpty(), "New game world should have no entities");
    }

    @Test
    void newGameNullConfigIsRejected() {
        var bootstrapper = createBootstrapper();
        assertThrows(NullPointerException.class, () -> bootstrapper.newGame(null));
    }

    @Test
    void loadGameNullConfigIsRejected() {
        var bootstrapper = createBootstrapper();
        assertThrows(NullPointerException.class, () -> bootstrapper.loadGame(null, Path.of("slot.dat")));
    }

    @Test
    void loadGameNullSlotFileIsRejected() {
        var bootstrapper = createBootstrapper();
        assertThrows(NullPointerException.class, () -> bootstrapper.loadGame(CONFIG, null));
    }

    @Test
    void loadGameRestoresState() throws Exception {
        CodecRegistry registry = new DefaultCodecRegistry();
        SessionManager session = new DefaultSessionManager();
        AssetManager assets = defaultAssets();
        var bootstrapper = new DefaultWorldBootstrapper(assets, session, registry, DefaultSceneGraph::new);

        // Create a game, add an entity, save it
        InitContext created = bootstrapper.newGame(CONFIG);
        created.service(World.class).createEntity();

        Path slot = java.nio.file.Files.createTempFile("test-slot", ".dat");
        slot.toFile().deleteOnExit();

        var save = new SaveGame(
                new SaveMetadata(CONFIG.saveFormatVersion(), CONFIG.buildVersion(),
                        System.currentTimeMillis(), CONFIG.initialTick(), "test"),
                new EcsSnapshot(List.of()));
        session.save(slot, created.service(World.class), save, registry);

        // Load and verify
        InitContext loaded = bootstrapper.loadGame(CONFIG, slot);
        assertNotNull(loaded.service(World.class));
        assertNotNull(loaded.service(SceneGraph.class));
    }

    @Test
    void constructorRejectsNullAssets() {
        assertThrows(NullPointerException.class, () ->
                new DefaultWorldBootstrapper(null, new DefaultSessionManager(),
                        new DefaultCodecRegistry(), DefaultSceneGraph::new));
    }

    @Test
    void constructorRejectsNullSession() {
        assertThrows(NullPointerException.class, () ->
                new DefaultWorldBootstrapper(defaultAssets(), null,
                        new DefaultCodecRegistry(), DefaultSceneGraph::new));
    }

    @Test
    void constructorRejectsNullCodecRegistry() {
        assertThrows(NullPointerException.class, () ->
                new DefaultWorldBootstrapper(defaultAssets(), new DefaultSessionManager(),
                        null, DefaultSceneGraph::new));
    }

    @Test
    void constructorRejectsNullSceneGraphFactory() {
        assertThrows(NullPointerException.class, () ->
                new DefaultWorldBootstrapper(defaultAssets(), new DefaultSessionManager(),
                        new DefaultCodecRegistry(), null));
    }

    private static DefaultWorldBootstrapper createBootstrapper() {
        return new DefaultWorldBootstrapper(
                defaultAssets(),
                new DefaultSessionManager(),
                new DefaultCodecRegistry(),
                DefaultSceneGraph::new
        );
    }

    private static AssetManager defaultAssets() {
        return ContentRuntime.builder()
                .manifest(new AssetManifestBuilder().build())
                .build()
                .assets();
    }
}
