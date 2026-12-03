#!/usr/bin/env sh
# Minimal project launcher: use installed Maven or fetch a pinned Maven distribution.
set -eu
cd "$(CDPATH='' cd -- "$(dirname -- "$0")" && pwd)"
if command -v mvn >/dev/null 2>&1; then exec mvn "$@"; fi
version=3.9.9
home="$PWD/.mvn/local/apache-maven-$version"
url=$(sed -n 's/^distributionUrl=//p' .mvn/wrapper/maven-wrapper.properties)
if [ ! -x "$home/bin/mvn" ]; then
  mkdir -p .mvn/local
  zip="$PWD/.mvn/local/maven.zip"
  if command -v curl >/dev/null 2>&1; then curl -fL --retry 2 "$url" -o "$zip"; else wget -O "$zip" "$url"; fi
  unzip -oq "$zip" -d .mvn/local
  chmod +x "$home/bin/mvn"
  rm -f "$zip"
fi
exec "$home/bin/mvn" "$@"
