package org.dynamisengine.worldengine.samples.content;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.dynamisengine.content.api.id.AssetId;
import org.dynamisengine.content.api.manifest.ManifestEntry;
import org.dynamisengine.content.core.manifest.AssetManifestBuilder;
import org.dynamisengine.content.runtime.ContentRuntime;
import org.dynamisengine.ecs.core.DefaultWorld;
import org.dynamisengine.scenegraph.api.extract.RenderKey;
import org.dynamisengine.scenegraph.core.DefaultSceneGraph;
import org.dynamisengine.worldengine.runtime.projection.ProjectionKeys;
import org.dynamisengine.worldengine.runtime.projection.components.BoundsSphereComponent;
import org.dynamisengine.worldengine.runtime.projection.components.TranslationComponent;
import org.dynamisengine.worldengine.samples.content.upload.FakeMeshUploadService;
import org.dynamisengine.worldengine.samples.render.FakeEngineRuntime;
import org.dynamisengine.worldengine.samples.render.SceneGraphToLightEngineAdapter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.dynamisengine.content.core.loader.MgiMeshLoader;
import org.dynamisengine.content.api.manifest.ContentDigest;
import org.dynamisengine.meshforge.api.Meshes;
import org.dynamisengine.meshforge.api.Packers;
import org.dynamisengine.meshforge.api.Pipelines;
import org.dynamisengine.meshforge.core.bounds.Aabbf;
import org.dynamisengine.meshforge.mgi.MgiPackedMeshCodec;
import org.dynamisengine.meshforge.pack.packer.MeshPacker;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

class ContentDrivenRenderablesSpikeTest {

    private static final AssetId MESH_CUBE = AssetId.of("mesh/cube");
    private static final AssetId MAT_DEFAULT = AssetId.of("mat/default");

    @Test
    void assetIdRenderableRefsShouldResolveToSingleInstanceBatchAndSyncToEngine(@TempDir Path directory) throws Exception {
        var cube = MeshPacker.pack(Pipelines.realtime(Meshes.cube(1)), Packers.realtime());
        byte[] bytes = MgiPackedMeshCodec.write(cube, new Aabbf(-1, -1, -1, 1, 1, 1));
        Files.write(directory.resolve("cube.mgi"), bytes);
        ContentRuntime runtime = ContentRuntime.builder()
                .manifest(new AssetManifestBuilder()
                        .add(new ManifestEntry(MESH_CUBE, MgiMeshLoader.TYPE.id(), "cube.mgi", List.of(), ContentDigest.sha256(bytes)))
                        .build())
                .registerDefaultLoaders(directory)
                .build();

        FakeMeshUploadService uploader = new FakeMeshUploadService();
        RenderableResolver resolver = new RenderableResolver(runtime, uploader);
        ResolveRenderablesSystem resolveSystem = new ResolveRenderablesSystem(resolver);
        ContentDrivenProjector projector = new ContentDrivenProjector();

        int entityCount = 4;
        DefaultWorld world = new DefaultWorld();
        for (int i = 0; i < entityCount; i++) {
            var entity = world.createEntity();
            world.add(entity, ProjectionKeys.TRANSLATION, new TranslationComponent(i, 0f, 0f));
            world.add(entity, ProjectionKeys.BOUNDS, new BoundsSphereComponent(0f, 0f, 0f, 0.5f));
            world.add(entity, ContentKeys.RENDERABLE_ASSET_REF, new RenderableAssetRef(MESH_CUBE, MAT_DEFAULT));
        }

        resolveSystem.run(world);
        for (var entity : world.entities()) {
            ResolvedRenderable resolved = world.get(entity, ResolvedKeys.RESOLVED_RENDERABLE).orElseThrow();
            assertEquals(1, resolved.meshHandle());
            assertEquals("mat/default", resolved.materialKey());
        }
        assertEquals(1, uploader.uploadCount());

        DefaultSceneGraph sceneGraph = new DefaultSceneGraph();
        projector.project(world, sceneGraph);

        var batched = sceneGraph.extractBatched();
        assertEquals(1, batched.batches().size());
        var batch = batched.batches().getFirst();
        assertEquals(entityCount, batch.instanceCount());
        assertEquals(RenderKey.of(Integer.valueOf(1), "mat/default"), batch.key());

        FakeEngineRuntime engine = new FakeEngineRuntime();
        SceneGraphToLightEngineAdapter adapter = new SceneGraphToLightEngineAdapter();

        adapter.sync(engine, batched);
        assertEquals(1, engine.registerCalls());
        assertEquals(0, engine.updateCalls());
        assertEquals(1, engine.lastRegisteredMeshHandle());
        assertEquals(entityCount, engine.lastRegisteredRows());
        assertEquals(16, engine.lastRegisteredCols());

        adapter.sync(engine, batched);
        assertEquals(1, engine.registerCalls());
        assertEquals(1, engine.updateCalls());
        assertEquals(1, engine.lastUpdatedHandle());
        assertEquals(entityCount, engine.lastUpdatedRows());
        assertEquals(16, engine.lastUpdatedCols());
    }

}
