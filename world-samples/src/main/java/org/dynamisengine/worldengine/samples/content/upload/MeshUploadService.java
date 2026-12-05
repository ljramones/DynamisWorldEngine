package org.dynamisengine.worldengine.samples.content.upload;

import org.dynamisengine.content.api.manifest.ContentDigest;
import org.dynamisengine.meshforge.pack.buffer.PackedMesh;

public interface MeshUploadService {
    int uploadMesh(ContentDigest digest, PackedMesh mesh);
}
