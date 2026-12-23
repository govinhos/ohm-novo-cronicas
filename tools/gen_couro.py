#!/usr/bin/env python3
"""0.9.5: ícones 16×16 do Couro da Estrada (o corpo vestido vem do Blockbench). Rodar da raiz do projeto."""
import json, pathlib
from PIL import Image
A = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/ohm"
C = {"a": "#6A8896", "A": "#53717F", "s": "#3A515D", "o": "#D0A24A", "k": "#1B1512", "c": "#8A5A36", "C": "#6B4329", "d": "#4A2F1F", "l": "#C7A56A"}
D = {
 "capuz_estrada": ["", "      kkkk", "    kkaaaakk", "   kaaAAAAAak", "  kaaAAAAAAAsk", "  kaAooooooAsk", "  kaAokkkkoAsk", "  kaAokkkkoAsk", "  kaAokkkkoAsk", "  kaAAokkoAAsk", "   kAAAooAAsk", "  kaAAAAAAAAsk", " kaAAAAooAAAAsk", " kAsAAsAAsAAssk", "  kk kk kk kk"],
 "gibao_estrada": ["", "  kkk      kkk", " kaaakkkkkkaask", " kaAAAaooaAAAsk", "kccaAAAooAAAsCdk", "kcCksAsAAsAskCdk", "kcCkcclCdCCdkCdk", " kk kccdlCCdk kk", "    kcclCdCdk", "    kccdlCCdk", "    kcclCdCdk", "    kddddoodk", "    kcclCdCdk", "    kcCCCCCdk", "     kkkkkkk"],
 "calca_estrada": ["", "   kkkkkkkkkk", "   kddddooddk", "   kcCCCooCdkk", "   kcCCCCCCdCdk", "   kcCCddCCdCdk", "   kcCdkkcCdkk", "   kcCdk kcCdk", "   kcCdk kcCdk", "   kddCk kddCk", "   kcCdk kcCdk", "   kcCdk kcCdk", "   kcCdk kcCdk", "   kkkkk kkkkk"],
 "botas_estrada": ["", "", "", "  kkkkk  kkkkk", "  klllck klllck", "  kkkkk  kkkkk", "  kcCdk  kcCdk", "  kcCdk  kcCdk", "  kCoodk kCoodk", "  kcCdk  kcCdk", " kccCdk kccCdk", "kccCCdkkccCCdk", "kddddddkddddddk", " kkkkkk kkkkkk"],
}
for nome, linhas in D.items():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, l in enumerate(linhas):
        for x, c in enumerate(l[:16]):
            if c != " ": im.putpixel((x, y), tuple(int(C[c][i:i + 2], 16) for i in (1, 3, 5)) + (255,))
    im.save(A / f"textures/item/{nome}.png")
    (A / f"models/item/{nome}.json").write_text(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"ohm:item/{nome}"}}, indent=1), encoding="utf-8")
