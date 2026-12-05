package org.dynamisengine.worldengine.samples.content;

import org.dynamisengine.content.core.loader.MgiMeshLoader;
import org.dynamisengine.content.runtime.ContentRuntime;
import org.dynamisengine.worldengine.samples.content.upload.FakeMeshUploadService;
import org.dynamisengine.worldengine.samples.content.upload.MeshUploadService;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class RenderableResolver {
    private final ContentRuntime contentRuntime;
    private final MeshUploadService meshUploadService;
    private final Map<RenderableAssetRef, ResolvedRenderable> cache = new HashMap<>();

    public RenderableResolver(ContentRuntime contentRuntime) {
        this(contentRuntime, new FakeMeshUploadService());
    }

    public RenderableResolver(ContentRuntime contentRuntime, MeshUploadService meshUploadService) {
        this.contentRuntime = Objects.requireNonNull(contentRuntime, "contentRuntime");
        this.meshUploadService = Objects.requireNonNull(meshUploadService, "meshUploadService");
    }

    public ResolvedRenderable resolve(RenderableAssetRef ref) {
        Objects.requireNonNull(ref, "ref");
        return cache.computeIfAbsent(ref, ignored -> {
            var meshData = contentRuntime.assets().get(ref.meshAssetId(), MgiMeshLoader.TYPE);
            var entry = contentRuntime.manifest().find(ref.meshAssetId()).orElseThrow();
            int mesh = meshUploadService.uploadMesh(entry.digest(), meshData);
            String material = ref.materialAssetId().value();
            return new ResolvedRenderable(mesh, material);
        });
    }
}
