#!/bin/bash
# Compilação sem Gradle, contra as bibliotecas reais do perfil NeoForge 21.1.265.
# Uso: tools/build-offline.sh <dir-libraries> [dir-photon]   (gera build/libs/ohm-<versao>.jar)
# dir-photon: pasta com os JARs simples photon, ldlib2 e kilagraph (0.10.9). Só para compilar; nada deles entra no JAR do OHM.
set -euo pipefail
ROOT=$(cd "$(dirname "$0")/.." && pwd)
L=${1:-/home/claude/rt/libraries}
X=${2:-$ROOT/dependencias}
VERSION=$(grep '^mod_version=' "$ROOT/gradle.properties" | cut -d= -f2)
OUT=$ROOT/build/offline
rm -rf "$OUT" && mkdir -p "$OUT/classes" "$ROOT/build/libs"

CP="$L/net/neoforged/neoforge/21.1.265/neoforge-21.1.265-client.jar:$L/net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar:$L/net/neoforged/neoforge/21.1.265/neoforge-21.1.265-universal.jar"
CP="$CP:$(find "$L" -name '*.jar' | grep -v -e 'neoforge-21.1.265' -e 'client-1.21.1' | paste -sd:)"
if [ -d "$X" ]; then CP="$CP:$(find "$X" -name '*.jar' | paste -sd:)"; fi
find "$ROOT/src/main/java" -name '*.java' > "$OUT/srcs.txt"
javac -nowarn -encoding UTF-8 --release 21 -proc:none -d "$OUT/classes" -cp "$CP" @"$OUT/srcs.txt"

cp -r "$ROOT/src/main/resources/." "$OUT/classes/"
mkdir -p "$OUT/classes/META-INF"
python3 - "$ROOT" "$OUT/classes/META-INF/neoforge.mods.toml" <<'PY'
import sys, re, pathlib, codecs
root = pathlib.Path(sys.argv[1])
props = {}
for line in (root/'gradle.properties').read_text(encoding='utf-8').splitlines():
    if '=' in line and not line.strip().startswith('#'):
        k, v = line.split('=', 1)
        v = v.strip()
        if '\\u' in v:
            v = re.sub(r'\\u([0-9a-fA-F]{4})', lambda m: chr(int(m.group(1), 16)), v)
        props[k.strip()] = v
tpl = (root/'src/main/templates/META-INF/neoforge.mods.toml').read_text(encoding='utf-8')
out = re.sub(r'\$\{(\w+)\}', lambda m: props.get(m.group(1), m.group(0)), tpl)
pathlib.Path(sys.argv[2]).write_text(out, encoding='utf-8')
PY
JAR="$ROOT/build/libs/ohm-$VERSION.jar"
rm -f "$JAR"
(cd "$OUT/classes" && jar --create --file "$JAR" --manifest=/dev/stdin . <<EOF
Implementation-Title: ohm
Implementation-Version: $VERSION
EOF
)
echo "$JAR"
