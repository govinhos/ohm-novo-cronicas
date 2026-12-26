#!/usr/bin/env bash
# Passada do Blender de ponta a ponta, sem janela: base do gerador > ritmo no Blender > variante no recurso do jogo.
# O Blender vem como módulo de Python (bpy 4.5 LTS), fora do repositório. BLENDER=<caminho> usa um Blender instalado.
# uso: bash tools/blender/passada.sh [clipe...]
set -euo pipefail
cd "$(dirname "$0")/../.."
export PYTHONDONTWRITEBYTECODE=1
OHM_SEM_VARIANTES=1 python3 tools/anim/aereo.py > /dev/null
if [ -n "${BLENDER:-}" ]; then
  "$BLENDER" --background --factory-startup --disable-autoexec --python-exit-code 1 --python tools/blender/passada.py -- "$@"
else
  AMBIENTE="${OHM_BLENDER_ENV:-$HOME/.cache/ohm-blender}"
  [ -x "$AMBIENTE/bin/python" ] || { uv venv -q -p 3.11 "$AMBIENTE"; uv pip install -q -p "$AMBIENTE/bin/python" "bpy>=4.5,<4.6"; }
  "$AMBIENTE/bin/python" tools/blender/passada.py "$@"
fi
python3 tools/anim/variantes.py
