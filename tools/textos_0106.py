# 0.10.6 (doc 028, As Trilhas de Elar). Executado por gen_lang.py, depois de textos_0105.py.
# As teclas 1 a 3 são livres: os fundamentos deixam de citar uma tecla fixa. {manifesta4} é sempre a suprema.
import re as _re
_TECLA = "a tecla da habilidade"
for _k in list(L):
    if _re.fullmatch(r"ohm\.poder\.(aethr|orun|nhar)\.[123]\.\w+", _k): L[_k] = _re.sub(r"\{manifesta[123]\}", _TECLA, L[_k])

_ARMAS = ("espada", "lanca", "foice", "martelo", "manopla", "arco", "cajado", "grimorio")
# O caminho natural de cada arma nas técnicas que ferem pelo gesto dela (Powers.gesture).
_ALVO = dict(espada="{m} cruza o alvo em dois cortes", lanca="{m} segue reta, atravessa o alvo e alcança quem estiver atrás",
             foice="{m} abre meia-volta e pega todos à sua frente", martelo="{m} estoura num anel em volta do alvo, um instante depois",
             manopla="{m} concentra tudo num ponto só, colado ao alvo", arco="{m} estoura onde a flecha pegou",
             cajado="{m} salta do alvo para mais dois, com força menor em cada um", grimorio="{m} fecha um círculo em volta do alvo")
_CORPO = dict(_ALVO, espada="{m} se abre em dois cortes cruzados à sua frente", martelo="{m} estoura num anel à sua frente",
              manopla="{m} concentra tudo num ponto a um passo de você", arco="{m} sai em linha longa, como um tiro", cajado="{m} sai em linha longa pela ponta do cajado",
              grimorio="{m} fecha um círculo a dois passos de você")
# Por onde a arma participa quando a regra é a mesma para todas.
_USO = dict(espada="a diagonal da espada", lanca="a estocada", foice="a curva da foice", martelo="a queda do martelo", manopla="o punho",
            arco="a flecha", cajado="o raio", grimorio="o círculo da página")


def _trilha(p, k, nome, faz, como, segunda, falha, materia=None, fim="", corpo=False, uso=None, **proprias):
    """Com `materia`, o golpe da habilidade segue o caminho da arma; sem ela, `uso` diz onde o gesto da arma entra ({a})."""
    b = f"ohm.poder.{p}.{k}"
    L[b] = nome
    L[b + ".faz"], L[b + ".como"], L[b + ".segunda"], L[b + ".falha"] = faz, como, segunda, falha
    for a in _ARMAS:
        t = proprias.get(a)
        if t is None and materia: t = (_CORPO if corpo else _ALVO)[a].format(m=materia) + "." + (" " + fim if fim else "")
        if t is None: t = uso.format(a=_USO[a])
        L[f"{b}.{a}"] = t[0].upper() + t[1:]


_SO = "Não tem segundo toque: a habilidade age sozinha."
_VALE = "Enquanto ela está ativa, a tecla não cobra de novo."

# ------------------------------------------------------------------ Aethr
_trilha("aethr", 4, "Finta de Vidro", "Você cancela o golpe que preparava e desliza de lado. No lugar fica a sua silhueta de vidro, que se parte.",
        "Pressione a tecla da habilidade segurando {esquerda} ou {direita}, mesmo no meio do preparo.", _SO,
        "Não fere e não deixa você invulnerável. Parede encurta o passo.",
        uso="Larga {a} no meio do gesto, sem gastar a carga, e você já sai pronto para outro ataque.",
        arco="Solta a corda sem gastar a flecha e muda você de lugar antes do próximo tiro.", cajado="Interrompe o feitiço antes de ele ser cobrado e muda você de lugar.",
        grimorio="Fecha a página antes de o feitiço ser cobrado e muda você de lugar.")
_trilha("aethr", 5, "Linha Rasante", "Seu próximo ataque desce ao chão e corre 5 blocos rente ao piso, por baixo da guarda.",
        "Pressione a tecla da habilidade e ataque na direção dos inimigos.", _VALE,
        "Para no primeiro degrau alto. Se você não atacar a tempo, a linha se apaga.",
        uso="O risco de marfim nasce onde {a} toca o chão e corre à frente.",
        arco="O risco sai dos seus pés quando a flecha encontra alguma coisa.", cajado="O risco sai dos seus pés quando o raio encontra alguma coisa.", grimorio="O risco sai dos seus pés quando o feitiço encontra alguma coisa.")
_trilha("aethr", 6, "Passo de Pluma", "Um salto leve de até 3 blocos, também sobre água rasa. Ao pousar, o peso volta de uma vez e golpeia.",
        "Olhe para onde quer pousar e pressione a tecla da habilidade.", _SO, "Pede pouso firme à frente. Não atravessa abismo nem parede.",
        materia="O peso devolvido", corpo=True)
_trilha("aethr", 7, "Prumo", "Por 2 segundos seus pés se prendem ao chão. O primeiro golpe comum que você receber quase não empurra, e o impulso desce e joga longe quem estiver perto.",
        "Pressione a tecla da habilidade pouco antes de um golpe comum chegar.", _VALE, "Você ainda perde vida com o golpe. Ataques azuis e vermelhos não são segurados.",
        uso="{a} não perde o ritmo com a pancada: dá para responder logo depois.",
        lanca="A haste fica firme contra a investida e você responde de longe.", martelo="Você termina a pancada pesada sem ser empurrado.",
        arco="Você mantém a mira mesmo quando alguém acerta você.", cajado="Você mantém o raio na direção certa mesmo sob impacto.", grimorio="Você continua no lugar enquanto a página se abre.")
_trilha("aethr", 8, "Passo de Volta", "Seu próximo acerto deixa um corte de vidro no alvo e puxa você até 2 blocos para trás, para o ponto de onde partiu.",
        "Pressione a tecla da habilidade, avance e acerte.", _VALE, "Se o golpe errar, você fica lento por um instante. Algo atrás de você encurta a volta.",
        materia="O vidro", fim="Você já está longe.", arco="O vidro estoura onde a flecha pegou, e você recua para longe do alvo.",
        cajado="O vidro salta do alvo para mais dois, e você recua para longe dele.")
_trilha("aethr", 9, "Margem Segura", "Crava uma marca por 4 segundos. Um toque leva você até 2 blocos na direção dela, e um aliado pode usá-la no seu lugar.",
        "Pressione a tecla da habilidade num lugar seguro. O aliado aceita agachando.", "Puxa você para a marca, uma vez só.",
        "Precisa de chão firme. Sai em falso se houver parede no caminho ou se você estiver em cima da marca.",
        uso="Entre com {a}, acerte e use a marca para sair antes da resposta.", arco="Deixe a marca atrás de você: atire até alguém chegar perto e recue.",
        cajado="Deixe a marca atrás de você: lance até alguém chegar perto e recue.", grimorio="Deixe a marca fora do círculo do feitiço e recue para ela.")
_trilha("aethr", 10, "Ângulo Cego", "Marca uma face de pedra. O ataque que tocar nela dobra e sai na direção da sua mira, com o alcance que ainda restava.",
        "Olhe para uma parede inteira a até 12 blocos e pressione a tecla da habilidade. Depois ataque a face marcada.", _VALE,
        "Só pega em bloco inteiro. Parede no novo caminho encerra o ataque.",
        materia="O ataque desviado", arco="Atire na face e já mire no alvo: a flecha sai dela e estoura em quem encontrar.",
        cajado="Lance na face e já mire no alvo: o raio sai dela e salta para mais dois.", grimorio="Acerte a face com o feitiço e já mire no alvo: um círculo se fecha nele.")
_trilha("aethr", 11, "Contrapeso", "Depois de um aparo perfeito, você guarda a força do golpe. O próximo acerto a devolve e quebra a postura do inimigo.",
        "Apare no instante certo, pressione a tecla da habilidade logo em seguida e acerte em até 3 segundos.", _VALE, "Sem aparo perfeito recente, nada é guardado. Trocar de arma joga a carga fora.",
        materia="A força guardada")
_trilha("aethr", 12, "Linha de Corte", "Um fio quase invisível entre dois pontos do chão. O primeiro inimigo que cruzar perde postura e fica preso por um instante.",
        "Mire no chão e pressione a tecla da habilidade para cravar a primeira ponta.", "Crava a segunda ponta e estica o fio.",
        "As pontas precisam ficar entre 1,5 e 9 blocos, com caminho livre. Não prende chefes.",
        uso="Estique o fio entre você e o inimigo e use {a} para atrair quem vier.", martelo="Estique o fio e empurre alguém contra ele com a pancada.",
        foice="Estique o fio e puxe alguém através dele com a curva da foice.", arco="Estique o fio à sua frente: quem correr até você para alcançar o arco cruza por ele.",
        cajado="Estique o fio à sua frente e continue lançando enquanto alguém vem.", grimorio="Estique o fio na borda do círculo: quem fugir dele cruza a linha.")
_trilha("aethr", 13, "Câmara de Prismas", "Suprema. Duas faces de vidro ligadas abrem um atalho no espaço. Três ataques entram pela primeira e saem no ponto que você marcou.",
        "Com o Ímpeto cheio, mire no destino e pressione {manifesta4}. Depois ataque.", "Muda o ponto marcado para onde você estiver mirando.",
        "Cada ataque apaga uma face. Um aliado pode usar uma delas atacando ao lado do vértice.",
        uso="{a} entra no vértice e cai como um pilar de vidro no ponto marcado, mesmo com o alvo longe.")
_trilha("aethr", 14, "Queda do Firmamento", "Suprema. Pedras sobem e param no alto sobre uma área larga. Dois segundos depois, tudo desaba, quebra a postura e prende os leves.",
        "Com o Ímpeto cheio, mire no chão a até 12 blocos e pressione {manifesta4}.", "O céu já está caindo: não dá para mudar o lugar.",
        "Quem sair da área a tempo escapa. Nenhum bloco do mundo é quebrado.",
        uso="A área é a mesma com qualquer arma. Segure o inimigo dentro dela com {a} até as pedras caírem.")
_trilha("aethr", 15, "Constelação Imóvel", "Suprema. Grava uma estrela onde você está. Durante 6 segundos você pode voltar a ela uma vez, e a passagem deixa um corte no lugar de onde você saiu.",
        "Com o Ímpeto cheio, pressione {manifesta4} em chão firme. Aliados agachados por perto, até dois, também gravam a própria estrela.",
        "Volta à sua estrela. O aliado volta agachando.", "Não devolve vida, mana nem carga. Parede no caminho, ou mais de 14 blocos, impede a volta.",
        uso="Avance sem medo com {a}: a volta corta quem ficou perto de você.", arco="Grave a estrela longe, chegue perto para um tiro certeiro e volte.",
        cajado="Grave a estrela longe, chegue perto para acertar vários e volte.", grimorio="Grave a estrela fora do círculo, atraia os inimigos e volte.")

# ------------------------------------------------------------------ Orun
_trilha("orun", 4, "Fagulha Errante", "Colhe a centelha do seu último acerto e a lança no chão. Ela estoura, queima e fica acesa por 5 segundos como fonte de calor.",
        "Logo depois de acertar alguém, mire no chão e pressione a tecla da habilidade.", _SO, "Precisa de um acerto recente, e cada acerto solta uma centelha só. Não incendeia o cenário.",
        uso="A centelha salta do lugar onde {a} acertou e vai até a sua mira.")
_trilha("orun", 5, "Têmpera", "O calor da arma encontra a água e o metal endurece. Sua próxima defesa correta de um golpe comum empurra e desequilibra quem bateu.",
        "Com calor e água por perto, pressione a tecla da habilidade e defenda em até 6 segundos.", _VALE, "Sem calor ou sem água, não sai. O calor que estava na arma é gasto.",
        materia="O choque do metal temperado")
_trilha("orun", 6, "Enxerto", "Planta uma semente no inimigo ou no chão. Quando a água toca nela, uma raiz nasce e prende.",
        "Mire no alvo e pressione a tecla da habilidade. Depois molhe o ponto com Orvalho, com Vapor ou levando o alvo até a água.", _VALE, "Uma semente por vez. Sem água em 6 segundos, ela seca.",
        materia="A raiz")
_trilha("orun", 7, "Casca Viva", "Uma casca de árvore cresce sobre você, ou sobre o aliado que estiver na sua mira, e segura um quarto do próximo golpe comum.",
        "Pressione a tecla da habilidade. Para proteger alguém, olhe para a pessoa a até 10 blocos.", _VALE, "Racha no primeiro golpe. Não segura ataque azul, vermelho nem de área.",
        uso="Dá fôlego para completar {a} mesmo com alguém em cima de você.", arco="Dá fôlego para puxar a corda até o fim mesmo com alguém em cima de você.")
_trilha("orun", 8, "Orvalho", "Puxa a água de uma fonte e deixa uma poça de 2 blocos onde você mira. Ela serve de água para todas as outras habilidades de Orun.",
        "Com água por perto, mire no chão e pressione a tecla da habilidade.", _VALE, "Uma poça por vez, por 5 segundos. Não fere.",
        uso="Molhe o chão sob o inimigo e use {a} para mantê-lo ali enquanto a raiz ou o vapor chegam.")
_trilha("orun", 9, "Respiro", "O calor bate no chão molhado e vira um jato que lança você até 3 blocos para o lado ou para trás.",
        "Com calor, em chão úmido, segure {esquerda} ou {direita} e pressione a tecla da habilidade. Sem direção, você vai para trás.", _SO, "Não conta como esquiva perfeita. Gasta o calor da arma.",
        uso="Muda o lado de onde {a} vai entrar.", arco="Abre distância para o próximo tiro.", cajado="Abre distância para o próximo feitiço.", grimorio="Abre distância para armar a próxima página.")
_trilha("orun", 10, "Rastro de Forja", "Seu próximo ataque arrasta fogo pelo chão. A faixa fica 4 segundos, marca quem atravessar e serve de fonte de calor.",
        "Perto de calor, pressione a tecla da habilidade e ataque na direção em que a faixa deve sair.", _VALE, "Uma faixa por vez. Ela apaga no primeiro inimigo que marcar.",
        uso="O fogo desce por onde passa {a} e risca o piso à frente.", arco="A faixa se acende à sua frente quando a flecha acerta.", cajado="A faixa se acende à sua frente quando o raio acerta.", grimorio="A faixa se acende à sua frente quando o feitiço acerta.")
_trilha("orun", 11, "Caminho de Raízes", "Abre uma trilha de folhas de 6 blocos. Quem andar por ela, você ou um aliado, gasta menos vigor na próxima esquiva.",
        "Em chão úmido, olhe para onde quer abrir o caminho e pressione a tecla da habilidade.", _VALE, "Vale uma esquiva por pessoa. Não muda o momento em que a esquiva protege.",
        uso="Entre pela trilha com {a} e guarde a esquiva barata para sair.")
_trilha("orun", 12, "Válvula", "Prende fogo e água juntos na mão. Quanto mais você segura, mais forte sai o jato que empurra e interrompe.",
        "Com calor e água, pressione a tecla da habilidade e espere os três anéis encolherem.", "Solta o jato em cone. Um anel por segundo, até três.", "Se passar de 3 segundos sem soltar, a pressão se perde.",
        uso="O cone é o mesmo com qualquer arma. Abra espaço com ele e entre com {a} antes que o inimigo se arrume.")
_trilha("orun", 13, "Sol de Fornalha", "Suprema. Um pequeno sol nasce preso à sua arma por 8 segundos. Três acertos explodem em fogo e deixam brasas que o grupo inteiro pode usar.",
        "Perto de calor e com o Ímpeto cheio, pressione {manifesta4} e acerte.", _VALE, "Precisa de uma fonte de calor, ou de um golpe recente, para nascer.",
        uso="{a} carrega o sol: cada acerto solta uma explosão em volta do alvo.", arco="O sol viaja com a flecha e explode onde ela acertar.", cajado="O sol viaja com o raio e explode no alvo.")
_trilha("orun", 14, "Bosque de Um Instante", "Suprema. Três raízes gigantes rompem o chão à sua frente, uma depois da outra, e jogam para longe quem estiver em volta.",
        "Com o Ímpeto cheio, olhe para os inimigos e pressione {manifesta4}.", _VALE, "Um chefe só recebe a primeira pancada por inteiro. As raízes não barram aliados.",
        uso="As raízes nascem no mesmo lugar com qualquer arma. Avance atrás delas com {a}.")
_trilha("orun", 15, "Maré de Caldeira", "Suprema. Uma onda de vapor e fogo varre 10 blocos à sua frente e, dois segundos depois, volta puxando tudo. A volta quebra mais a postura.",
        "Com calor e água por perto e o Ímpeto cheio, pressione {manifesta4} para ver o caminho.", "Confirma, e a onda sai. Você tem 3 segundos.", "Sem as duas fontes, não sai e nada é gasto.",
        uso="A onda é a mesma com qualquer arma. Prepare {a} para quando ela voltar trazendo os inimigos.")

# ------------------------------------------------------------------ Nhar
_trilha("nhar", 4, "Garra de Passagem", "Depois de um acerto, seus dedos viram garra, prendem no ar e puxam você para o flanco do inimigo.",
        "Acerte alguém, segure {esquerda} ou {direita} e pressione a tecla da habilidade.", _SO, "Precisa de um acerto recente, com o alvo a até 6 blocos. Não atravessa o corpo dele.",
        uso="Coloca você no lado aberto do inimigo para {a} entrar de novo.")
_trilha("nhar", 5, "Fibra Tensa", "O músculo do braço estica como corda. Se você golpear no pulso certo, a fibra estala e a pancada desmonta a postura.",
        "Pressione a tecla da habilidade, espere o estalo e o brilho no braço e ataque nesse instante.", _VALE, "Cedo ou tarde demais, sai um golpe comum.",
        materia="A fibra solta")
_trilha("nhar", 6, "Escama de Ombro", "Um ombro se cobre de escamas. O golpe comum que vier daquele lado quase não empurra.",
        "Segure {esquerda} ou {direita} para escolher o ombro e pressione a tecla da habilidade.", _VALE, "O outro lado continua aberto. Vale um golpe, em até 3 segundos.",
        uso="Cubra o lado que {a} deixa aberto.", lanca="Cubra o ombro que guia a haste.", arco="Cubra o ombro da mão que segura o arco.", grimorio="Cubra o braço que segura o livro.")
_trilha("nhar", 7, "Muda Breve", "Você larga no chão a pele que acabou de segurar um golpe, recua um passo e se livra da lentidão.",
        "Logo depois de defender um golpe ou de perder uma placa, pressione a tecla da habilidade.", _SO, "Sem defesa ou placa nos últimos 3 segundos, não há pele para soltar.",
        uso="Sai do aperto e deixa espaço para recomeçar com {a}.")
_trilha("nhar", 8, "Passo Feral", "Você dispara rente ao chão. O próximo acerto rasga o alvo e joga você para o lado escolhido.",
        "Segure {esquerda} ou {direita}, pressione a tecla da habilidade e golpeie em até 2 segundos.", _VALE, "Se errar, o vigor não volta e o passo lateral se perde.",
        materia="A garra")
_trilha("nhar", 9, "Postura de Pedra", "Placas descem para as pernas e prendem você ao chão por 3 segundos. Quase nada empurra você.",
        "Pressione a tecla da habilidade antes de mirar ou de preparar um golpe pesado.", _VALE, "Você anda devagar. Rolar desfaz a postura.",
        uso="Deixa você completar {a} sem ser tirado do lugar.", arco="Deixa você puxar a corda até o fim com a mira firme.", cajado="Deixa você sustentar o raio com a mira firme.", grimorio="Deixa você armar a página sem ser empurrado.")
_trilha("nhar", 10, "Segundo Pulso", "Seu coração bate duas vezes. Acerte, mude de lugar e acerte de novo: um terceiro golpe sai sozinho do seu braço.",
        "Pressione a tecla da habilidade e intercale dois acertos com um passo.", _VALE, "Parado, o segundo acerto não conta. O terceiro golpe gasta vigor e não abre outra sequência.",
        materia="A garra dupla")
_trilha("nhar", 11, "Pele de Retorno", "Depois de uma boa defesa, uma placa guarda a pancada. O próximo acerto a quebra contra o inimigo e destrói a postura dele.",
        "Defenda, pressione a tecla da habilidade logo em seguida e acerte em até 4 segundos.", _VALE, "Sem defesa recente, não há o que guardar. A placa não devolve dano sozinha.",
        materia="A placa quebrada")
_trilha("nhar", 12, "Troca de Pele", "Seu corpo lembra a última ação, ataque ou defesa. Faça a oposta e as placas migram: um golpe extra sai e um pouco de vigor volta.",
        "Pressione a tecla da habilidade. Ataque e depois defenda, ou defenda e depois ataque, em até 5 segundos.", _VALE, "Repetir a mesma ação não troca a pele. Uma defesa errada também não conta.",
        materia="A pele em troca")
_trilha("nhar", 13, "Caçada Sem Rastro", "Suprema. Você fareja uma presa e o corpo vira o de um caçador. Cada acerto nela solta garras e leva você para o lado. O terceiro deixa a postura dela aberta.",
        "Com o Ímpeto cheio, olhe para o inimigo a até 16 blocos e pressione {manifesta4}. Ande para o lado enquanto golpeia.", _VALE, "Só vale contra a presa marcada. Sem vê-la, o corpo não avança.",
        uso="{a} abre a ferida e três garras a seguem.", arco="As garras aparecem na presa a cada flecha, sem tirar você da distância.", cajado="As garras aparecem na presa a cada raio, sem tirar você da distância.",
        grimorio="As garras aparecem na presa a cada feitiço, sem tirar você da distância.")
_trilha("nhar", 14, "Bastião de Quitina", "Suprema. Uma muralha viva cresce à sua frente por 7 segundos. Ela segura três golpes comuns e protege quem estiver atrás de você.",
        "Com o Ímpeto cheio, vire-se para o perigo e pressione {manifesta4}.", _VALE, "Os lados ficam abertos e você anda devagar. Ataques azuis e vermelhos passam inteiros.",
        uso="Cada placa que racha empurra quem bateu. Responda com {a} nessa abertura.")
_trilha("nhar", 15, "Forma Ancestral", "Suprema. Você deixa de ser só uma pessoa: vira Predador ou Carapaça por 9 segundos. Um aparo perfeito troca uma forma pela outra e prepara uma resposta brutal.",
        "Com o Ímpeto cheio, pressione {manifesta4} segurando {esquerda} para Predador ou {direita} para Carapaça.", _VALE, "Só o aparo perfeito troca de forma, e uma vez. O tempo não recomeça.",
        uso="A resposta depois da troca sai com {a}: dois cortes largos que afundam a postura.")

# ------------------------------------------------------------------ armas com desenho próprio nos fundamentos
def _dela(arma, **t):
    for c, v in t.items():
        p, k = c[:-1], c[-1]
        assert f"ohm.poder.{p}.{k}" in L
        L[f"ohm.poder.{p}.{k}.{arma}"] = v


_dela("espada_treino", aethr1="O pomo bate primeiro e desequilibra; dois cortes cruzados vêm depois.", aethr2="Um pilar curto cai no contragolpe.", aethr3="Uma linha curta empurra quem ficou perto de você.",
      orun1="Um leque de brasa morna sai da madeira.", orun2="Raízes pequenas prendem quem estiver à sua frente.", orun3="Um sopro largo afasta sem queimar.",
      nhar1="A réplica alcança alguns passos a mais.", nhar2="A placa devolve um empurrão em leque.", nhar3="Cada troca de postura solta uma batida curta à frente.")
_dela("dentes_vau", aethr1="Cada lâmina entra por um flanco: dois pares de cortes, um depois do outro.", aethr2="O primeiro peso prende e o segundo desaba onde as lâminas se cruzam.", aethr3="Uma incisão fina e comprida corta o caminho da volta.",
      orun1="Uma lâmina marca o alvo e a outra abre o fogo num leque.", orun2="A raiz prende o pé do inimigo na sua saída.", orun3="Dois cortes de vapor, e a marca estoura quando você se afasta.",
      nhar1="O segundo fio vai mais longe que o primeiro e puxa o alvo.", nhar2="As placas cobrem os dois lados e respondem em toda a volta.", nhar3="Dois cortes curtos seguem cada passo.")
_dela("fio_vigilia", aethr1="A réplica entra por outro lado, num arco largo.", aethr2="O peso da defesa cai num arco que quebra a postura.", aethr3="Ao voltar, uma linha responde na direção em que você olha.",
      orun1="O fio temperado queima em arco à sua frente.", orun2="As raízes crescem em círculo à volta de você e prendem.", orun3="Uma parede de vapor avança e protege quem está atrás.",
      nhar1="A réplica alcança bem mais longe.", nhar2="A placa guarda a pancada e devolve num arco que quebra a postura.", nhar3="Cada defesa muda as placas de lugar e solta um arco curto.")
_dela("costela_acude", aethr1="Uma faixa larga de vidro se abre com o giro da lâmina.", aethr2="O peso cai na faixa central, à sua frente, e quebra a postura.", aethr3="Ao chegar, um corredor largo se abre e empurra.",
      orun1="A lâmina inteira pega fogo e queima uma faixa larga.", orun2="Raízes se abrem para os dois lados e prendem.", orun3="O vapor estoura no alvo e depois empurra em leque.",
      nhar1="A mão guia estica o braço, e a faixa do golpe vai mais longe.", nhar2="O ombro reforçado devolve a pancada em arco.", nhar3="Uma faixa curta acompanha cada corte.")
_dela("horizonte_partido", aethr1="Uma lâmina de vidro vai, espera e volta pelo mesmo caminho, puxando.", aethr2="O peso vem na volta do corte e puxa todos.", aethr3="Ao chegar, um arco largo corta à sua frente.",
      orun1="A brasa marca na ida, num arco aberto.", orun2="A raiz corre pela curva da lâmina e prende.", orun3="O vapor acende na volta e puxa em linha.",
      nhar1="A saída do corte se alonga numa linha fina e distante.", nhar2="A placa cobre o lado aberto e responde num arco amplo.", nhar3="No segundo passo, cortes cruzados se abrem no alvo.")
_dela("farol_submerso", aethr1="Uma linha de luz abre o caminho, e um pilar cai onde ela termina.", aethr2="A ponta afunda e o peso desce como uma âncora que quebra a postura.", aethr3="Ao chegar, uma linha muito longa retoma a direção do olhar.",
      orun1="O calor corre até o fim do feixe e estoura lá.", orun2="Raízes nascem em círculo a alguns passos de você e prendem.", orun3="Uma fenda estreita e comprida de vapor quebra a postura.",
      nhar1="O alcance cresce mais que o de qualquer outra arma.", nhar2="A mão firme devolve a pancada em linha.", nhar3="Um golpe curto acompanha cada toque da ponta.")
_dela("foco_lanterna", aethr1="Um círculo pequeno se abre no alvo e empurra.", aethr2="O primeiro pulso cai pesado e prende quem estiver perto.", aethr3="Ao chegar, um anel empurra todos à sua volta.",
      orun1="O aro quente deixa o chão ardendo por 2 segundos.", orun2="As raízes crescem num círculo largo à sua volta e prendem.", orun3="O vapor abre um leque e afasta, protegendo quem está atrás.",
      nhar1="A luz se estica num cone que empurra de longe.", nhar2="A placa responde em círculo e afasta todos.", nhar3="Cada defesa solta um leque curto que empurra.")

# ------------------------------------------------------------------ avisos, duplas e telas
L.update({
 "ohm.dica.poder.vazia": "Esta tecla está vazia. Escolha uma habilidade na tela das trilhas.",
 "ohm.dica.poder.sem_impeto": "Falta Ímpeto. Defesas perfeitas e efeitos bem usados enchem a barra.",
 "ohm.dica.poder.aparo": "Primeiro um aparo perfeito, depois esta habilidade.",
 "ohm.dica.aethr.pouso": "Não há onde pousar aí na frente.",
 "ohm.dica.aethr.face": "Mire em um bloco inteiro de parede ou de piso, a até 12 blocos.",
 "ohm.dica.aethr.fio": "O fio precisa de 1,5 a 9 blocos e de caminho livre entre as pontas.",
 "ohm.dica.orun.sem_impacto": "Acerte alguém primeiro: a centelha nasce do impacto.",
 "ohm.dica.orun.piso_seco": "O chão está seco. Vá para perto da água ou use o Orvalho.",
 "ohm.dica.orun.valvula": "O golpe quebrou sua concentração. A pressão se perdeu.",
 "ohm.dica.nhar.ancestral": "A Forma Ancestral já ocupa o corpo. Espere ela terminar.",
 "ohm.dica.orun.mare": "Este é o caminho da onda. Pressione {manifesta4} de novo para soltar.",
 "ohm.dica.nhar.sem_acerto": "Acerte alguém primeiro e fique por perto.",
 "ohm.dica.nhar.sem_placa": "Você ainda não tem pele para soltar. Defenda um golpe antes.",
 "ohm.dica.nhar.sem_defesa": "Defenda um golpe primeiro.",
 "ohm.dica.nhar.sem_presa": "Olhe para um inimigo a até 16 blocos.",

 "ohm.pacto.janela": "Vapor e peso juntos. Falta a garra de Nhar para completar o trio.",
 "ohm.relatorio.modelos": "Comparação entre o modelo %s, na tentativa anterior, e o modelo %s, nesta.",
 "ohm.relatorio.alterado": "Estas duas tentativas não se comparam: houve ajuda ou recurso livre, ou o encontro e o poder mudaram.",
 "ohm.pacto.0": "Reação de grupo: Prisma cruzado", "ohm.pacto.1": "Reação de grupo: Estufa suspensa", "ohm.pacto.2": "Reação de grupo: Caçada de retorno",
 "ohm.pacto.3": "Reação de grupo: Horta de cinzas", "ohm.pacto.4": "Reação de grupo: Casca de enxerto", "ohm.pacto.5": "Reação de grupo: Troca de guarda", "ohm.pacto.6": "Trio: O terceiro toque",

 "ohm.trilha.titulo": "As trilhas de Elar", "ohm.trilha.usar": "Tecla %s", "ohm.trilha.conjunto": "Conjunto pronto",
 "ohm.trilha.eco.0": "Parceiro: não", "ohm.trilha.eco.1": "Parceiro: Aethr", "ohm.trilha.eco.2": "Parceiro: Orun", "ohm.trilha.eco.3": "Parceiro: Nhar", "ohm.trilha.eco.4": "Parceiros: trio",
 "ohm.trilha.eco.desc": "Um parceiro de treino responde às suas marcas com o poder escolhido. Serve para ver sozinho as reações de grupo.",
 "ohm.trilha.impeto.livre": "Ímpeto livre", "ohm.trilha.impeto.normal": "Ímpeto normal", "ohm.trilha.impeto.desc": "Livre: a suprema está sempre pronta. Normal: a barra enche com defesas perfeitas e efeitos bem usados.",
 "ohm.trilha.ficha": "Ver em cada arma", "ohm.trilha.pontos": "Na campanha: %s pontos", "ohm.trilha.escolha": "Escolha um poder acima.",
 "ohm.trilha.custo": "Custa %s · volta em %s", "ohm.trilha.custo.suprema": "Todo o Ímpeto · volta em %s",
 "ohm.trilha.nivel.0": "Fundamento", "ohm.trilha.nivel.1": "Técnica", "ohm.trilha.nivel.2": "Domínio", "ohm.trilha.nivel.3": "Suprema",
 "ohm.trilha.antes": "<", "ohm.trilha.depois": ">",
 "ohm.trilha.ramo.aethr.0": "Eixo", "ohm.trilha.ramo.aethr.1": "Massa", "ohm.trilha.ramo.aethr.2": "Âncora",
 "ohm.trilha.ramo.orun.0": "Brasa", "ohm.trilha.ramo.orun.1": "Seiva", "ohm.trilha.ramo.orun.2": "Vapor",
 "ohm.trilha.ramo.nhar.0": "Tendão", "ohm.trilha.ramo.nhar.1": "Pele", "ohm.trilha.ramo.nhar.2": "Muda",
 "ohm.lab.trilhas": "Trilhas e teclas", "ohm.lab.trilhas.desc": "As 45 habilidades: veja o que cada uma faz e escolha qual fica em cada tecla.",
 "ohm.poder.numeros.suprema": "Gasta todo o Ímpeto · volta em %s · dura %s", "ohm.tecla.manifesta4": "Suprema",
 "ohm.lab.provar.aethr": "Com as teclas de início: {manifesta1} dobra o próximo ataque, {manifesta2} tira o peso e {manifesta3} crava o retorno. {manifesta4} solta a suprema.",
 "ohm.lab.provar.orun": "Fique perto do braseiro. Com as teclas de início: {manifesta1} acende a arma, {manifesta2} chama as raízes do canal e {manifesta3} junta calor e água. {manifesta4} solta a suprema.",
 "ohm.lab.provar.nhar": "Defenda a cabeçada do Javali e aperte {manifesta2}: a pele guarda aquele golpe e o anula uma vez quando ele repetir. {manifesta1} alonga o próximo ataque e {manifesta3} muda a forma.",

 "ohm.som.impeto": "Ímpeto cheio", "ohm.som.pacto": "Poderes se encontram", "ohm.som.pacto_trio": "Três poderes se encontram",
 "ohm.som.poder_aethr_13_dobra": "Aethr: ataque atravessa o prisma", "ohm.som.poder_aethr_14_queda": "Aethr: pedras desabam", "ohm.som.poder_aethr_15_volta": "Aethr: volta à estrela",
 "ohm.som.poder_orun_7_racha": "Orun: casca racha", "ohm.som.poder_orun_12_solta": "Orun: pressão solta", "ohm.som.poder_orun_13_impacto": "Orun: sol explode",
 "ohm.som.poder_nhar_13_fecho": "Nhar: garras se fecham", "ohm.som.poder_nhar_14_racha": "Nhar: placa racha", "ohm.som.poder_nhar_15_vira": "Nhar: o corpo muda", "ohm.som.poder_nhar_15_resposta": "Nhar: resposta ancestral",
})
for _p in ("aethr", "orun", "nhar"):
    for _n in range(4, 16): L[f"ohm.som.poder_{_p}_{_n}"] = f"{_p.capitalize()}: {L[f'ohm.poder.{_p}.{_n}']}"
