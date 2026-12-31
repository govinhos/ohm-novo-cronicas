# 0.10.54: passivas da árvore (orientação 072). Chave: código da passiva (100 a 105) mais um, como nas habilidades.
_P = {
    "aethr": [
        ("Maré Própria", "O aparo perfeito puxa todos para quem bateu.", "Quando você apara no tempo certo, abre-se um ponto de gravidade em quem atacou. Os outros inimigos são arrastados para junto dele e todos se ferem.", "O que observar: o aro violeta se fecha no chão, embaixo de quem bateu."),
        ("Instante Roubado", "A esquiva perfeita atrasa quem bateu.", "Quando você esquiva no último instante, quem atacou passa cerca de um segundo a um terço do ritmo.", "O que observar: o corpo dele fica lento, e o golpe seguinte também."),
        ("Segundo Corte", "Depois da esquiva perfeita, seu golpe corta duas vezes.", "A esquiva no último instante deixa um fio claro na sua cintura. O próximo golpe que acertar abre o mesmo corte outra vez, logo depois.", "Você tem 3 segundos para acertar."),
        ("Peso em Dobro", "Quem está caído ou no ar recebe pedras.", "Acertar um inimigo de postura quebrada, ou erguido pela Inversão, faz o peso cair só sobre ele.", "Acontece no máximo uma vez a cada 2 segundos."),
        ("Hora Devolvida", "O aparo perfeito adianta suas recargas.", "Cada aparo no tempo certo devolve 2 segundos à recarga de todas as técnicas. A suprema não muda.", "O que observar: os números das teclas saltam para baixo."),
        ("Fio Contínuo", "A força da habilidade fica na arma por dois golpes.", "Ruptura, Singularidade e Inversão já deixam a matéria delas no seu próximo golpe. Com esta passiva, ela vale por dois golpes.", "O que observar: o fio na cintura continua lá depois do primeiro acerto."),
    ],
    "orun": [
        ("Brasa nos Pés", "Depois da esquiva perfeita, seu golpe sai em chamas.", "A esquiva no último instante acende a sua arma. O próximo golpe que acertar leva o fogo junto.", "Você tem 3 segundos para acertar."),
        ("Vapor", "Fogo e água no mesmo inimigo explodem.", "Ferir com água quem você acabou de queimar, ou o contrário, solta uma explosão de vapor que fere e empurra quem está em volta.", "Você tem 5 segundos entre um elemento e o outro."),
        ("Chão Firme", "O aparo perfeito ergue pedra em quem bateu.", "Quando você apara no tempo certo, o chão racha embaixo de quem atacou e as lascas pesam na postura dele.", "O que observar: três lascas de pedra sobem no inimigo."),
        ("Nunca o Mesmo", "Trocar de elemento adianta os outros.", "Usar um elemento diferente do último devolve 1,5 segundo à recarga dos outros. Repetir o mesmo não devolve nada.", "O que observar: os números das outras teclas saltam para baixo."),
        ("Areia", "Terra e depois ar prendem numa tempestade.", "Ferir com ar quem você acabou de ferir com terra levanta areia em volta dele por um segundo e meio. Ela fere várias vezes e segura os inimigos leves.", "A ordem importa: primeiro a terra, depois o ar, em até 5 segundos."),
        ("Terreno Seu", "Onde você usa um elemento, a reserva volta mais rápido.", "O lugar em que você usou o último elemento fica seu por 6 segundos. Lutar perto dele recupera a reserva sem esperar.", "O que observar: um fio da cor do elemento gira no lugar."),
    ],
    "nhar": [
        ("Mãos da Cova", "O aparo perfeito prende quem bateu.", "Quando você apara no tempo certo, mãos saem do chão e agarram quem atacou. Inimigos leves ficam presos. Chefes perdem postura.", "O que observar: tendões sobem pelas pernas do inimigo."),
        ("Couro Vivo", "O aparo perfeito cria uma placa que segura o próximo golpe.", "Quando você apara no tempo certo, uma placa de osso cresce em você. O próximo golpe comum que ferir você chega pela metade e quebra a placa.", "A placa espera por 6 segundos."),
        ("Fôlego de Caça", "A esquiva perfeita devolve vigor.", "Esquivar no último instante devolve um quinto do seu vigor, para você continuar em cima da presa.", "O que observar: a barra de vigor sobe na hora."),
        ("Quem Cai Serve", "Cada queda deixa a Procissão pronta.", "Derrubar um inimigo, ou acertar um que perdeu a postura, deixa a Procissão dos Mortos pronta outra vez. Mãos de osso também seguram quem você ferir em seguida.", "Contra chefes, vale uma vez por quebra de postura."),
        ("Fome", "Bater em quem está aberto cura você.", "Enquanto a postura do inimigo está quebrada, cada golpe seu recupera meio coração.", "O que observar: a vida sobe a cada acerto."),
        ("Três sem Resposta", "Três acertos sem ser ferido soltam as garras.", "A cada três golpes que você acerta sem ser ferido, garras escuras rasgam o alvo junto com a arma. Levar um golpe zera a conta.", "O que observar: três riscos escuros com beira de osso no terceiro acerto."),
    ],
}
for _p, _l in _P.items():
    for _i, (_n, _r, _f, _c) in enumerate(_l):
        L.update({f"ohm.poder.{_p}.{101 + _i}": _n, f"ohm.caminho.resumo.{_p}.{101 + _i}": _r, f"ohm.poder.{_p}.{101 + _i}.faz": _f, f"ohm.poder.{_p}.{101 + _i}.como": _c})
L.update({
    "ohm.caminho.passiva": "Passiva",
    "ohm.caminho.passiva.ativa": "Sempre ativa",
    "ohm.caminho.passiva.regra": "Não ocupa tecla. Vale enquanto você usa esta Manifestação.",
    "ohm.trilha.nivel.4": "Base do Caminho", "ohm.trilha.nivel.5": "Alto do Caminho",
})
