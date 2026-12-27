#!/usr/bin/env bash
# Movimentos dos chefes (0.10.26). Mesmo Blender de passada.sh, fora do repositório; escreve client/render/bb/<X>Chefe.java.
# uso: bash tools/blender/chefes.sh [badalo|roda|dorso|devorador ...] [--blend <pasta>]
set -euo pipefail
cd "$(dirname "$0")/../.."
export PYTHONDONTWRITEBYTECODE=1
if [ -n "${BLENDER:-}" ]; then
  exec "$BLENDER" --background --factory-startup --disable-autoexec --python-exit-code 1 --python tools/blender/chefes.py -- "$@"
fi
AMBIENTE="${OHM_BLENDER_ENV:-$HOME/.cache/ohm-blender}"
[ -x "$AMBIENTE/bin/python" ] || { uv venv -q -p 3.11 "$AMBIENTE"; uv pip install -q -p "$AMBIENTE/bin/python" "bpy>=4.5,<4.6"; }
"$AMBIENTE/bin/python" tools/blender/chefes.py "$@"
