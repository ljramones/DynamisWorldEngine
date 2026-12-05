package org.dynamisengine.worldengine.samples.content.upload;

import org.dynamisengine.content.api.manifest.ContentDigest;
import org.dynamisengine.meshforge.pack.buffer.PackedMesh;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class FakeMeshUploadService implements MeshUploadService {
    private final Map<ContentDigest, Integer> handles = new HashMap<>();

    @Override
    public synchronized int uploadMesh(ContentDigest digest, PackedMesh mesh) {
        Objects.requireNonNull(digest, "digest");
        Objects.requireNonNull(mesh, "mesh");
        return handles.computeIfAbsent(digest, ignored -> Math.incrementExact(handles.size()));
    }

    public synchronized int uploadCount() {
        return handles.size();
    }
}
