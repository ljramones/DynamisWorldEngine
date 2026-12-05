#!/usr/bin/env bash
set -euo pipefail
: "${MAVEN_REPOSITORY:?Expected an isolated Maven repository}"
scratch=$(mktemp -d)
trap 'rm -rf "$scratch"' EXIT
cd "$scratch"

install_bundle() {
    local slug=$1 tag=$2 directory=$3 sha=$4
    local archive="$directory-maven.zip"
    curl -fsSL --retry 3 -o "$archive" "https://github.com/$slug/releases/download/$tag/$archive"
    echo "$sha  $archive" | shasum -a 256 -c -
    unzip -q "$archive"
    cp -R "$directory/repository/." "$MAVEN_REPOSITORY/"
}

install_bundle ljramones/dynamis-parent v1.0.0 dynamis-parent-1.0.0 aa59dbece47f3cfc6355a8394d5295f3a96a9f95dde858fb4f503e001b824606
install_bundle ljramones/dynamis-parent v1.0.1 dynamis-parent-1.0.1 255cb2855ca4829ac965c10b99d61c046fd1b9b4b0f46ddaaade1c54ed761bff
install_bundle ljramones/DynamisCore maven-1.0.2 dynamis-core-1.0.2 38aed01d5ebe418932f7bff13108ecf4061ea3af94b2b757a4f6fc31f954be58
install_bundle ljramones/vectrix v4.1.0 vectrix-4.1.0 ec7321e0e8c98859a84167aec7307f6880d1246f1b096841cee627be6c47abc8
install_bundle ljramones/DynamisECS v1.0.0 dynamis-ecs-1.0.0 41b40db706bf3873cc773b7291feaac3070b12af7b8157c11cea3ba26904054e
install_bundle ljramones/DynamisContent v1.1.0-alpha.1 dynamis-content-1.1.0-alpha.1 b949419b5ea90fb786b6a1dc3723bb3e378b5f9a47a7ef3d4bc3ad30f6498d88
install_bundle ljramones/DynamisSceneGraph v1.0.0 dynamis-scenegraph-1.0.0 642f4b279fbfc92c9e6b26e832b62b095fa47212e4b2b1ab2bc6717e4166f0c5
install_bundle ljramones/DynamisSession v1.0.0 dynamis-session-1.0.0 ffe715b554c029c2748a5609dccec50c911bf14e88757df578d66200b3904fd4
install_bundle ljramones/DynamisWindow v0.1.0 dynamis-window-0.1.0 e6d2cc89d6d35b8c5cb5de3c89020f82f20a5c8cbf462bf7ae171c75846d3e45
install_bundle ljramones/DynamisInput v1.0.0 dynamis-input-1.0.0 8ebf78379c5728d24863d03a633b824fe7d3431143c9bde31ac20f5a7652f61e
install_bundle ljramones/MeshForge v2.0.0-alpha.2 meshforge-2.0.0-alpha.2 2d201c833c3bb7e9ea3457b54c04806611bcd33c92644ae6c106fd173a051df1
install_bundle ljramones/DynamisAssetPipeline v1.1.0-alpha.1 dynamis-assetpipeline-1.1.0-alpha.1 4befa5fcacd989c89812424cfca078bc1f423e4b583dcfc86a554ca089fd3ab3
install_bundle ljramones/DynamicGPU v1.16.0 dynamisgpu-1.16.0 30ec8fa77d30ae0abf53fe519328ff6b2db92cab90d3a3dd471dbd5668724c64
install_bundle ljramones/DynamisCollision v1.1.2 dynamis-collision-1.1.2 e8a8ccf5c5d3d397e3485a160e6b05f46231d4c8553ebe658257a664980e7b4a
install_bundle ljramones/DynamisPhysics v0.3.1 dynamisphysics-0.3.1 7344574fa845b6ad5c4bbc6fc5c9d56f5820175dd04715c337a0fdc298198a53
install_bundle ljramones/animis v1.0.1 animis-1.0.1 f591315bb94a20d4a2a6acd9685b596f5ccb6935efa91c01f723f464ae9d8bea
install_bundle ljramones/DynamisAudio v0.1.0 dynamis-audio-0.1.0 9ce14e887494408ef3b9c192e6630fadc57726ead1abe7ca5c3335fc499ee69f
install_bundle ljramones/DynamisEvent maven-1.0.0 dynamis-event-1.0.0 0dffcdcb96b3a4fba286c09ca5500f91c5b51717216e30d1ec16178faeef8035
install_bundle ljramones/DynamisTerran v0.1.0 dynamis-terrain-0.1.0 3dccd7e27079f8e0c32a8cbdadf7a4b8cfb23b7f55aba9f552e2a0c0e9076ea3
install_bundle ljramones/DynamisVFX v0.1.0 dynamis-vfx-0.1.0 49720dd558f2bd80cb2c497f53d224f0791492fe516a35c4f01b3c269e8e7f19
install_bundle ljramones/DynamisSky v0.1.0 dynamis-sky-0.1.0 f9d7ef2af3b8037b9b69a7fdd4861b28f5d31e99450067f5255d1e4f35ab0ab2
install_bundle ljramones/DynamisDebug maven-1.0.1 dynamis-debug-1.0.1 c0075ccc02b5a11fa251fd715fe721b51245ef9088c70bcc448efdc1c114af96
install_bundle ljramones/DynamisUI v1.0.0 dynamis-ui-1.0.0 d959ff0427680dd868331b652f10317c0b976dad8e2b2fa34cafc4d2069bfbea
