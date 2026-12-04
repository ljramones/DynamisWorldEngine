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
install_bundle ljramones/DynamisCore maven-1.0.1 dynamis-core-1.0.1 763cba617671dcee53579637ff43522618444ff76edfdafe8f12738b13de4625
install_bundle ljramones/vectrix v4.1.0 vectrix-4.1.0 ec7321e0e8c98859a84167aec7307f6880d1246f1b096841cee627be6c47abc8
install_bundle ljramones/DynamisECS v1.0.0 dynamis-ecs-1.0.0 41b40db706bf3873cc773b7291feaac3070b12af7b8157c11cea3ba26904054e
install_bundle ljramones/DynamisContent v1.0.0 dynamis-content-1.0.0 fb922855324ecf9821706ef56d71ebca01b25f2b94bb6793911279ec4653e397
install_bundle ljramones/DynamisSceneGraph v1.0.0 dynamis-scenegraph-1.0.0 642f4b279fbfc92c9e6b26e832b62b095fa47212e4b2b1ab2bc6717e4166f0c5
install_bundle ljramones/DynamisSession v1.0.0 dynamis-session-1.0.0 ffe715b554c029c2748a5609dccec50c911bf14e88757df578d66200b3904fd4
install_bundle ljramones/DynamisWindow v0.1.0 dynamis-window-0.1.0 e6d2cc89d6d35b8c5cb5de3c89020f82f20a5c8cbf462bf7ae171c75846d3e45
install_bundle ljramones/DynamisInput v1.0.0 dynamis-input-1.0.0 8ebf78379c5728d24863d03a633b824fe7d3431143c9bde31ac20f5a7652f61e
install_bundle ljramones/MeshForge v1.3.0 meshforge-1.3.0 74b535df7f3503427d4c56349f0954869d05a3dafc634c706d812e9ab15d1f06
install_bundle ljramones/DynamisAssetPipeline v1.0.0 dynamis-assetpipeline-1.0.0 9158f3b46c059cca12b4b62158a0b8302cc2ffc8cf00cbcebe9cbbe0177ab460
