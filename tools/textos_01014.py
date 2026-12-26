# 0.10.14: Aethr e Nhar no novo combate, uma tecla por habilidade. Executado por gen_lang.py, depois de textos_01013.py.
_ARMAS = ("espada", "lanca", "foice", "martelo", "manopla", "arco", "cajado", "grimorio")
_NOVAS = {
    "aethr.20": ("Ruptura Espacial", "Você atravessa o espaço por uma fenda e sai do outro lado. Quem está no caminho é cortado na passagem e de novo quando a cicatriz estoura.",
        "Mire para onde quer ir e pressione {n}. Parede encurta o caminho.", "Volta pela mesma fenda, cortando outra vez, enquanto ela estiver aberta.", "A fenda fecha em cerca de 2 segundos. Depois disso não há volta.", "A fenda corta igual com qualquer arma. Atravesse, golpeie pelas costas e volte."),
    "aethr.21": ("Singularidade", "Um centro sem luz atrai todos em volta com dois apertos e desaba no fim, com dano alto e postura quebrada.",
        "Mire no chão e pressione {n}.", "O centro não muda de lugar depois de aberto.", "O desabamento demora pouco mais de 2 segundos. Chefes e criaturas pesadas quase não são puxados.", "Aproveite os inimigos juntos: um golpe largo pega todos antes do desabamento."),
    "aethr.22": ("Intervalo", "Uma bolha em que os inimigos quase param. Cada golpe seu fica suspenso no ar e todos caem juntos no fim.",
        "Pressione {n} e ataque dentro da bolha.", "Solta na hora os golpes suspensos.", "Vale só dentro da bolha, por 4 segundos. Chefes ficam lentos, mas não param.", "Quanto mais golpes couberem na bolha, maior a queda no fim. Arma rápida guarda mais cortes."),
    "aethr.23": ("Inversão", "A gravidade vira: o chão solta os inimigos, um teto se forma acima deles e tudo volta ao chão de uma vez.",
        "Mire no chão e pressione {n}. Os inimigos sobem na hora e caem um segundo e meio depois.", "A queda já está marcada: não dá para adiantar.", "Quem é pesado demais não sobe, mas recebe a queda do teto.", "Enquanto eles flutuam não se defendem. Acerte no alto ou se posicione para a queda."),
    "nhar.20": ("Garras do Abismo", "Suas mãos viram garras. Três rasgos seguidos abrem o caminho à frente, e o último quebra a postura.",
        "Pressione {n} e avance com o corpo.", "Enquanto as garras durarem, a tecla não cobra de novo.", "Depois dos rasgos, as garras ficam por alguns segundos e só ferem junto com um golpe seu.", "Cada golpe certeiro ganha um rasgo a mais, com qualquer arma."),
    "nhar.21": ("Ossatura Profana", "Ossos rompem o chão em volta e dois pares de braços nascem das suas costas. Eles repetem cada golpe que você acerta.",
        "Pressione {n}, espere as costas se abrirem e ataque.", "Enquanto os braços durarem, a tecla não cobra de novo.", "Os braços só golpeiam quando você acerta. O preparo dura pouco mais de meio segundo.", "Um lado, depois o outro. No terceiro golpe os quatro descem juntos e quebram a postura."),
    "nhar.22": ("Carapaça Viva", "Placas fecham sobre o corpo e guardam parte de cada golpe recebido. Uma espinha se levanta para cada um. No fim, tudo estoura em volta.",
        "Pressione {n} antes de ser atingido.", "Abre a carapaça e solta o que ela guardou.", "Com quatro golpes ela estoura sozinha. Golpes que rompem a guarda passam com mais força.", "Quanto mais espinhas de pé, maior o estouro. Continue golpeando enquanto ela guarda."),
    "nhar.23": ("Procissão dos Mortos", "Cinco mortos se levantam ao seu lado, marcham até 8 blocos à frente ferindo quem encontram e batem juntos no fim.",
        "Vire o corpo para onde eles devem ir e pressione {n}.", "Os mortos já marcham: não dá para mudar o caminho.", "Eles andam em linha reta e param na primeira parede.", "Siga atrás deles: a marcha segura os inimigos leves para o seu golpe."),
    "nhar.24": ("Forma Primordial", "Suprema. Seu corpo cresce sob uma ossatura inteira, com cauda e dois braços enormes. A postura muda e o ataque passa a ser da fera: garra, garra, esmagamento e bote.",
        "Com o Ímpeto cheio, pressione {n}. Depois use o botão de ataque: quatro golpes em sequência, ou segure para encadear. Correndo, ela abre com o bote.", "Enquanto a forma durar, a tecla não faz nada.", "Dura cerca de 13 segundos. O preparo passa de um segundo. Você recebe menos dano, mas não fica invulnerável.", "A arma fica quieta enquanto a forma dura. Os golpes são os mesmos com qualquer uma."),
}
for _k, (_nome, _faz, _como, _segunda, _falha, _arma) in _NOVAS.items():
    _via, _n = _k.split(".")
    _i = int(_n) - 20
    _t = "a tecla 1 da página seguinte" if _k == "nhar.24" else "a tecla " + str(_i + 1)
    L.update({f"ohm.poder.{_k}": _nome, f"ohm.poder.{_k}.faz": _faz, f"ohm.poder.{_k}.como": _como.replace("{n}", _t), f"ohm.poder.{_k}.segunda": _segunda, f"ohm.poder.{_k}.falha": _falha})
    for _a in _ARMAS: L[f"ohm.poder.{_k}.{_a}"] = _arma
    L[f"ohm.som.poder_{_via}_{_n}"] = f"{_via.capitalize()}: {_nome}"
L.update({
    "ohm.atlas.requisito.novo": "Só na Arena, com o novo combate ligado. Experimentar liga o novo combate.",
    "ohm.amostra.entrada": "Novo combate ligado. Todas as armas de corpo a corpo têm golpes novos. Aethr, Orun e Nhar usam uma habilidade por tecla, de 1 a 4, e a suprema na tecla 1 da página seguinte. {amostra} volta à versão atual.",
    "ohm.amostra.ligada": "Novo combate. Segure o ataque depois de um corte para carregar o próximo. Habilidades nas teclas 1 a 4. Vire a página e use a tecla 1 para a suprema. O golpe especial também mudou.",
    "ohm.amostra.desc": "Troca os golpes e a técnica especial das armas de corpo a corpo e deixa Aethr, Orun e Nhar com quatro habilidades e uma suprema. Só na Arena.",
    "ohm.som.aethr4_volta": "A fenda devolve", "ohm.som.aethr4_cai": "O teto cai", "ohm.som.aethr4_corre": "O tempo volta a correr",
    "ohm.som.nhar4_rasga": "O corpo se abre", "ohm.som.nhar4_talho": "Garra enorme rasga", "ohm.som.nhar4_salto": "A fera cai", "ohm.som.nhar4_quatro": "Quatro braços descem",
    "ohm.som.nhar4_estoura": "A carapaça estoura", "ohm.som.nhar4_mortos": "Os mortos batem juntos", "ohm.som.nhar4_volta": "Os ossos se recolhem",
    "ohm.som.g4_lamina": "Lâmina corta fundo", "ohm.som.g4_haste": "Haste atravessa o ar", "ohm.som.g4_peso": "O chão cede", "ohm.som.g4_cobre": "Cobre canta", "ohm.som.g4_farol": "Luz se abre", "ohm.som.g4_punho": "Punhos batem em par",
})
