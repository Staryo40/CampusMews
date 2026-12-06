#!/usr/bin/env bash
# usage: deploy/build-image.sh [image tag] ; ARTIFACT_SRC overrides the model folder
set -euo pipefail
cd "$(dirname "$0")/.."

tag="${1:-campusmews-server:local}"
artifact="${ARTIFACT_SRC:-../../Artifact}"
out=build/deploy

./gradlew :server:shadowJar :app:webApp:composeCompatibilityBrowserDistribution

rm -rf "$out"
mkdir -p "$out"
cp server/Dockerfile server/build/libs/server-all.jar "$out/"
cp -r app/webApp/build/dist/composeWebCompatibility/productionExecutable "$out/web"
cp -r "$artifact" "$out/artifact"

docker build -t "$tag" "$out"
