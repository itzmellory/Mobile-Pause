#!/usr/bin/env bash
set -euo pipefail
jar_path="${1:?usage: verify-jar.sh <jar> <version>}"
version="${2:?usage: verify-jar.sh <jar> <version>}"
test -f "$jar_path"
entries="$(unzip -Z1 "$jar_path")"
fail=0
for required in mod.hjson icon.png classes.dex mobilepause/MobilePause.class mobilepause/ui/HudButtons.class mobilepause/shot/TiledShot.class mobilepause/shot/PngStream.class sprites/ui/settings.png bundles/bundle.properties bundles/bundle_ru.properties; do
  if ! grep -qx "$required" <<<"$entries"; then
    echo "::error::missing entry in jar: $required"
    fail=1
  fi
done
meta="$(unzip -p "$jar_path" mod.hjson)"
if ! grep -q "^version: \"$version\"$" <<<"$meta"; then
  echo "::error::mod.hjson version does not match $version"
  fail=1
fi
if grep -Eq '@[A-Za-z]+@' <<<"$meta"; then
  echo "::error::unresolved tokens in mod.hjson"
  fail=1
fi
keys_en="$(unzip -p "$jar_path" bundles/bundle.properties | grep -oE '^[A-Za-z0-9_.-]+' | sort)"
keys_ru="$(unzip -p "$jar_path" bundles/bundle_ru.properties | grep -oE '^[A-Za-z0-9_.-]+' | sort)"
if [ "$keys_en" != "$keys_ru" ]; then
  echo "::error::bundle keys differ between bundle.properties and bundle_ru.properties"
  fail=1
fi
if [ "$fail" -ne 0 ]; then
  exit 1
fi
echo "Jar verified: $jar_path ($version)"
