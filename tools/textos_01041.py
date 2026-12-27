# 0.10.41 (orientação 060): dois espaços de arma, F por arma e por defesa, entradas e finalizações
_apoio = { # família: (nome no aparo, o que faz, nome na esquiva, o que faz)
    "espada": ("Estocada", "a ponta entra na guarda aberta e tira mais postura", "Passagem", "um passo largo pelo lado e um corte no caminho"),
    "lanca": ("Cravada", "a ponta prende os pés do inimigo leve", "Varredura", "a haste gira, empurra quem está perto e você recua"),
    "adaga": ("Dois flancos", "dois talhos seguidos no mesmo alvo", "Pelo flanco", "você sai pela diagonal; se o alvo não estiver olhando, corta mais fundo"),
    "martelo": ("Quebra-postura", "a pancada inteira vai para a postura de um só alvo", "Onda de recuo", "o chão empurra todos em volta enquanto você recua"),
    "curva": ("Fio atrasado", "um corte agora e outro logo depois, no mesmo lugar", "Através", "a lâmina passa com você pelo lado do alvo"),
    "montante": ("Queda pesada", "a folha desce inteira em um alvo", "Arco largo", "meia volta que afasta todos à frente"),
    "foice": ("Puxão", "o gancho traz o inimigo leve até você", "Volta larga", "um corte em círculo enquanto você troca de lado"),
    "manopla": ("Soco que cala", "o último soco interrompe o golpe em preparo", "Entrada", "você avança por dentro da guarda e acerta"),
    "arco": ("Ponto fraco", "uma flecha cheia no centro do corpo de quem bateu", "Leque", "três flechas abertas e um salto para trás"),
    "cajado": ("Ruptura", "um selo se prende no alvo e estala pouco depois", "Armadilha", "um círculo fica no lugar de onde você saiu e prende quem entrar"),
    "grimorio": ("Selo na página", "as folhas se fecham no alvo e seguram o inimigo leve", "Linha de atraso", "uma linha escrita diante de você atrasa quem a cruza"),
    "foco": ("Badalada", "um pulso em volta tira postura e devolve vigor aos aliados", "Abrigo curto", "uma proteção breve para o aliado ferido ou para você"),
}
for _f, (_a, _at, _e, _et) in _apoio.items():
    L[f"ohm.apoio.{_f}.aparo"], L[f"ohm.apoio.{_f}.esquiva"] = _a, _e
_armas = {"espada": ["espada", "fio_vigilia", "espada_treino"], "lanca": ["lanca", "farol_submerso"], "adaga": ["dentes_vau"], "martelo": ["decima_batida"], "curva": ["horizonte_partido", "sabre_veu"],
          "montante": ["costela_acude"], "foice": ["lua_cobre"], "manopla": ["punhos_fundidor"], "arco": ["arco_mata"], "cajado": ["cajado_vidro"], "grimorio": ["grimorio_margens"], "foco": ["foco_lanterna"]}
for _f, _ids in _armas.items():
    _a, _at, _e, _et = _apoio[_f]
    for _i in _ids:
        for _s in ("", "_colossal"):
            if _s and f"ohm.guia.armas.{_i}{_s}.apoio" not in L: continue
            L[f"ohm.guia.armas.{_i}{_s}.apoio"] = f"Depois de um aparo, {_a}: {_at}. Depois de uma esquiva perfeita, {_e}: {_et}."
L.update({
    "ohm.guia.apoio.faz": "Depois de um aparo ou de uma esquiva perfeita, a arma reserva dá um golpe e volta. A arma escolhe a família do golpe; a defesa escolhe qual dos dois sai.",
    "ohm.guia.apoio.usar": "Escolha as armas dos espaços A e B na ficha ({ficha}). Quando o ícone da reserva acender, o nome do golpe e o tempo aparecem junto dele: pressione {apoio}.",
    "ohm.licao.apoio.faca": "Pressione {apoio} antes que o anel se feche. O nome ao lado da tecla diz o que a reserva fará: aparo e esquiva pedem golpes diferentes.",
    "ohm.ficha.tecla.apoio.desc": "Logo depois de um aparo ou de uma esquiva perfeita, golpeia uma vez com a arma da reserva. O golpe muda com a defesa.",
    "ohm.ficha.tecla.troca.desc": "Troca entre os espaços A e B. Em combate a roda do mouse faz o mesmo, com a mesma espera. Com Shift, escolhe o consumível.",
    # ficha: poucas palavras, o resto é ícone
    "ohm.hud.troca.principal": "Espaço A", "ohm.hud.troca.secundaria": "Espaço B",
    "ohm.ficha.arma.escolha": "Clique na arma que vai para o %s.",
    "ohm.ficha.arma.vazia": "%s vazio. Clique para escolher, ou solte uma arma aqui.",
    "ohm.ficha.arma.trocar": "%s. Clique para trocar; botão direito guarda na mochila.",
    "ohm.ficha.arma.nenhuma": "Nenhuma arma na bolsa.",
    "ohm.ficha.arma.uso": "em uso", "ohm.ficha.arma.reserva": "reserva",
    "ohm.ficha.equipamentos.desc": "Passe o mouse em uma peça para comparar.",
    "ohm.ficha.barra.dano": "Dano", "ohm.ficha.barra.ritmo": "Ritmo", "ohm.ficha.barra.alcance": "Alcance", "ohm.ficha.barra.postura": "Postura", "ohm.ficha.barra.energia": "Energia do G",
})
