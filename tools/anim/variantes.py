"""Põe no lugar as variantes feitas no Blender (tools/blender/variantes). aereo.py chama isto no fim: gerar a base de novo não as perde.

Rodar sozinho: python3 tools/anim/variantes.py

indice.json guarda o SHA-256 da base de onde cada variante saiu. Base diferente: a variante não entra, a base fica valendo e o aviso pede
uma passada nova (bash tools/blender/passada.sh). Assim uma mudança no gerador nunca é coberta por um movimento antigo.
"""
import hashlib
import json
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
BASE = RAIZ / "src/main/resources/assets/ohm/animmodels/animations/biped/combat"
VARIANTES = RAIZ / "tools/blender/variantes"


def aplicar():
    for clipe, sha in json.loads((VARIANTES / "indice.json").read_text(encoding="utf-8")).items():
        alvo, nova = BASE / (clipe + ".json"), (VARIANTES / (clipe + ".json")).read_bytes()
        atual = alvo.read_bytes()
        if atual == nova: continue
        if hashlib.sha256(atual).hexdigest() != sha:
            print("!! base mudou, variante do Blender não aplicada:", clipe)
            continue
        alvo.write_bytes(nova)
        print("variante do Blender:", clipe)


if __name__ == "__main__":
    aplicar()
