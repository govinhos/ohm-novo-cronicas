#!/usr/bin/env bash
# Golpes _novo_ da Marreta, da Foice e da Espada Grande Colossais e do Horizonte Partido, e habilidades de Orun, Aethr e Nhar, do zero e sem janela. O Blender grava numa pasta de trabalho; só um resultado completo entra no
# jogo. Se ele falhar no meio, os recursos atuais ficam como estavam. Nenhum outro gerador escreve esses clipes.
# O Blender vem como módulo de Python (bpy 4.5 LTS), fora do repositório. BLENDER=<caminho> usa um Blender instalado.
# uso: bash tools/blender/passada.sh [clipe...]            só os pedidos (decima_batida_colossal_novo_1)
#      bash tools/blender/passada.sh --blend <pasta> clipe  grava também a cena .blend, para abrir e ajustar as curvas
set -euo pipefail
cd "$(dirname "$0")/../.."
export PYTHONDONTWRITEBYTECODE=1
if [ -n "${BLENDER:-}" ]; then
  "$BLENDER" --background --factory-startup --disable-autoexec --python-exit-code 1 --python tools/blender/coreografia.py -- "$@"
else
  AMBIENTE="${OHM_BLENDER_ENV:-$HOME/.cache/ohm-blender}"
  [ -x "$AMBIENTE/bin/python" ] || { uv venv -q -p 3.11 "$AMBIENTE"; uv pip install -q -p "$AMBIENTE/bin/python" "bpy>=4.5,<4.6"; }
  "$AMBIENTE/bin/python" tools/blender/coreografia.py "$@"
fi
python3 tools/anim/elos.py  # as janelas podem ter mudado: refaz combat/Links.java
