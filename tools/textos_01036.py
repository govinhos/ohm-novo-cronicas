# 0.10.36 (orientação 055): beber a poção e o que Iven diz durante a luta
_F = {
    "aparo": ("Boa mão.", "Quem te ensinou isso?", "Esse você viu. Veja o próximo.", "Já era hora de alguém responder."),
    "quebra": ("Ainda estou de pé.", "Faz anos que ninguém abre a minha guarda.", "Aproveite. Não vai acontecer duas vezes."),
    "acerta": ("Devagar demais.", "Olhe para o sabre, não para mim.", "Levante essa guarda.", "Foi assim com os outros."),
    "fraco": ("Mais um desses e acabou.", "Ainda dá tempo de voltar."),
    "gole": ("Beba depois.", "Eu não espero ninguém beber.", "Largue esse frasco."),
    "longe": ("A ponte é curta. Venha.", "Vai lutar daí?", "Fugir não paga nada."),
    "gaiola": ("Fique onde está.", "São cinco fios. Conte."),
    "passo": ("Não pisque.", "Vou passar."),
    "folego": ("Cinco. De um fôlego só.",),
    "fio": ("Cuidado com o que eu deixo para trás.",),
    "quinta": ("Quinta, sua vez.", "Agora com ela."),
    "baixo": ("Estou cansado. Você também.", "Chega. Vamos acabar com isso."),
    "flecha": ("Flecha? Aqui?", "Essa eu também corto."),
    "costas": ("Você deu a volta. Certo.", "Pelas costas também vale."),
    "guarda": ("Bater na minha guarda não adianta.", "Já entendi esse golpe."),
    "fim": ("Você fica.", "Eu avisei."),
}
for _k, _v in _F.items():
    for _i, _t in enumerate(_v): L[f"ohm.fala.iven.{_k}.{_i + 1}"] = _t
L.update({
    "ohm.som.pocao36_tira": "Um frasco sai do cinto",
    "ohm.som.pocao36_rolha": "A rolha salta",
    "ohm.som.pocao36_gole": "Alguém bebe",
    "ohm.som.pocao36_alivio": "Alguém recupera o fôlego",
})
