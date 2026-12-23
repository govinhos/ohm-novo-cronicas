#!/usr/bin/env python3
"""0.9.7: ícones 16×16 das seis armaduras e a etiqueta de tipo. O corpo vestido vem do Blockbench. Rodar da raiz do projeto."""
import json, pathlib
from PIL import Image
R = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources"
A = R / "assets/ohm"
# 1 2 3 cor principal (clara, média, escura) · 4 5 segundo tecido · o metal nobre · g pedra ou lente · b B couro · f vazio do rosto
FIXO = {"k": "#17131A", "f": "#241A20", "b": "#7A4A30", "B": "#4F2F22"}
COR = {
 "estrada": dict(zip("12345og", ("#C0703A", "#94492A", "#6B331F", "#4A3040", "#33202E", "#E8C27A", "#BFE8DC"))),
 "cais":    dict(zip("12345og", ("#2FA3B3", "#1F7F90", "#175C6E", "#1B3A60", "#12294A", "#D9B26A", "#8FE0E6"))),
 "guarda":  dict(zip("12345og", ("#BFD0D6", "#8FA3AE", "#647784", "#4B82C6", "#2D5490", "#DDAE5C", "#E9C987"))),
 "haldrik": dict(zip("12345og", ("#5C5C68", "#3C3C48", "#262630", "#E07A45", "#B4532E", "#F0A066", "#FFC48A"))),
 "arquivo": dict(zip("12345og", ("#8258A8", "#5E3B82", "#3F285C", "#2A2446", "#1B1830", "#DDB462", "#4FD8D0"))),
 "vigilia": dict(zip("12345og", ("#F4EBD0", "#D8CCAA", "#AFA284", "#9C2A4A", "#6E1A34", "#DDA94E", "#F06A3C"))),
}
CABECA = {
 "estrada": ["", "", "    kkkkkkkk", "   k11111122k", "  k1ooookoooook", "  k2oggokoggo2k", "  k2ooookoooo2k", "  k3333333333k", "  k23ffffff32k", "  k23ffffff32k", "  k2offffffo2k", "  k23ffffff32k", "  k23ffffff32k", "   kk      kk"],
 "cais":    ["", "", "    kkkkkkkk", "   k11111122k", "  k1111111222k", "  k44444444444k", "  k5555555555okk", "  k23ffffff32k4k", "  k23ffffff32k4k", "  k2offffffo2k4k", "  k23ffffff32kk", "  k23ffffff32k", "   kk      kk"],
 "guarda":  ["       kk", "      k44kkk", "    kkk44445k", "   k112oo2245k", "  k1112oo2223k", "  k1112oo2223k", "  koooooooooo3k", "  k13ffffff32k", "  k13ffffff32k", "  k1offffffo2k", "  k13ffffff32k", "  k13ffffff32k", "   kk      kk"],
 "haldrik": ["", "     kkkkkk", "    k111122k", "   k11112223k", "  k1111222233k", "  k4444444455k", "  k23ffffff32k", "  k23ffffff32k", "  k2o222222o3k", "  k23k3k3k332k", "  k23k3k3k332k", "   k33333333k", "    kkkkkkkk"],
 "arquivo": ["        kkk", "      kk122k", "     k11223k", "    k1111223k", "   k111oo2223k", "  k1112gg2223k", "  k2oooggooo3k", "  k25ffffff52k", "  k25ffffff52k", "  k2offffffo3k", "  k25ffffff53k", "  k25ffffff53k", "   kk      kk"],
 "vigilia": ["", "     kkkkkk", "    k111112k", "   k11111122k", "  k11111112223k", "  k1111oo1122k", "  k4ooogooo45k", "  k25ffffff52k", "  k25ffffff52k", "  k2offffffo3k", "  k25ffffff53k", "  k45ffffff54k", "   kk      kk"],
}
TUNICA = ["", "  kkk      kkk", " k111kkkkkk122k", " k11144444b223k", "k1oo14442b22oo3k", "k445k222bb2k554k", "k445k22bb22k554k", "kbbBk2bb223kbbBk", "kbbBkbb2223kbbBk", " kk kb22223k kk", "    kbboobBk", "    k22oo23k", "    k222223k", "    k322233k", "     kkkkkk"]
PLACA = ["", " kkkk      kkkk", "k1112kkkkkk1223k", "k1og21555512go3k", "k11221o44o12223k", "k5555k1gg12k5555", "k112k22oo23k123k", "k112k111112k123k", "kookk222233kkook", " kk k111112k kk", "    kbboobBk", "    k22oo23k", "    k555555k", "    k455554k", "     kkkkkk"]
MANTO = ["", "  kkk      kkk", " k111kkkkkk122k", " k1114o55o4223k", "k1oo14oggo42oo3k", "k114k4oggo4k123k", "k544k44oo44k445k", "kbbBk411224kbbBk", "kbbBk411114kbbBk", " kk k411224k kk", "    kbboobBk", "    k42oo24k", "    k412224k", "    ko1223ok", "     kkkkkk"]
CALCA = ["", "   kkkkkkkkkk", "   kbbboobbBk", "   k444oo455k", "   k44444555k", "   k44455455k", "   k445kk455k", "   k445kk455k", "   k445kk455k", "   k445kk455k", "   k445kk455k", "   k555kk555k", "   kooo kooo", "   kkkk kkkk"]
SAIA = ["", "   kkkkkkkkkk", "   kbbboobbBk", "   k114oo422k", "  k1144114422k", "  k1145114523k", "  k1145114523k", "  k1145k14523k", " k11145k145223k", " k11145k145223k", " k11145k145223k", " koooookoooook", " k33333k33333k", "  kkkkk kkkkk"]
BOTA = ["", "", "", "  kkkkk  kkkkk", "  kooook kooook", "  kbbBk  kbbBk", "  kbbBk  kbbBk", "  kbbBk  kbbBk", "  kbBBk  kbBBk", " kbbbBk kbbbBk", "kbbbBBkkbbbBBk", "kkkkkkkkkkkkkk"]
GREVA = ["", "", "  kkkkk  kkkkk", "  k112k  k112k", "  k122k  k122k", "  k223k  k223k", "  k112k  k112k", "  k122k  k122k", "  k123k  k123k", " k1122k k1122k", "kooo23kkooo23k", "k33333kk33333k", "kkkkkkkkkkkkkk"]
troca = lambda f, de, para: [l.translate(str.maketrans(de, para)) for l in f]
FORMA = {"estrada": (TUNICA, CALCA, BOTA), "cais": (TUNICA, CALCA, BOTA), "guarda": (PLACA, troca(SAIA, "124", "445"), GREVA), "haldrik": (PLACA, troca(CALCA, "45", "23"), GREVA), "arquivo": (MANTO, SAIA, BOTA), "vigilia": (MANTO, SAIA, BOTA)}
def ids(s): return ("capuz_estrada", "gibao_estrada", "calca_estrada", "botas_estrada") if s == "estrada" else (f"cabeca_{s}", f"peito_{s}", f"pernas_{s}", f"botas_{s}")

todos = []
for s, cor in COR.items():
    pal = {**FIXO, **cor}
    for nome, linhas in zip(ids(s), (CABECA[s], *FORMA[s])):
        im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        for y, l in enumerate(linhas):
            for x, c in enumerate(l[:16]):
                if c != " ": im.putpixel((x, y), tuple(int(pal[c][i:i + 2], 16) for i in (1, 3, 5)) + (255,))
        im.save(A / f"textures/item/{nome}.png")
        (A / f"models/item/{nome}.json").write_text(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"ohm:item/{nome}"}}, indent=1), encoding="utf-8")
        todos.append("ohm:" + nome)
(R / "data/ohm/tags/item/tipo/armadura.json").write_text(json.dumps({"replace": False, "values": todos}, indent=2), encoding="utf-8")
