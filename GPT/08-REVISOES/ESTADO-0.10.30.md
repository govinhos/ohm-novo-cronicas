# Estado da 0.10.30-claude

Orientação [049](../09-DECISOES-APROVADAS/049/README.md), mais os pedidos do criador de 27/12/2026: vigor, vida perdida, atordoamento, câmera, visual de dois chefes e Orun refeito sem guardar elementos. Ramo `claude/project-thread-nyyztc`.

- **Implementada:** tudo o que está abaixo.
- **Compilada:** sim, na 1ª. SHA-256 `79e06ede2806c7f460776f689e3a0b509818baf1a523cfe6dc2a5081720a149f`.
- **Instalada:** sim, em 27/12/2026, em `mods`, SHA conferido. A 0.10.29 ficou em `versoes` como `ohm-0.10.29-claude.instalada.jar`.
- **Observada em jogo:** o criador lutou só contra o Último Badalo (27/12/2026) e achou fácil demais; depois o jogo fechou.

## 0.10.30.1-claude: o fechamento
- **Sintoma:** jogo fecha com `Rendering entity in world`, `NoSuchElementException` em `ColossoModel.part`, segundos depois de o Iven entrar em luta.
- **Causa, lida no log:** o passo rápido da 0.10.30 inclina a peça `raiz` do modelo; a do Iven se chama `raiz_iven`.
- **Correção:** nome certo no Iven; peça inexistente vira aviso no log em vez de fechar o jogo. As peças pedidas pelos quatro modelos foram conferidas uma a uma. Nada mais muda.
- **Compilada:** na 1ª. SHA-256 `ab97e2d33d7392ecfb2297cda3fea6fa99e8f0ecfc7e21cb9fa75e44f4d2808b`.
- **Instalada:** sim, em 27/12/2026, SHA conferido; a 0.10.30 ficou em `versoes` como `ohm-0.10.30-claude.instalada.jar`.

## Mudou
- **Aparo:** vale para todo golpe que não é vermelho, inclusive onda, pisão, queda e pancada no chão. Janela única de 7 ticks (era 4). Vale o toque do cliente, mesmo sem vigor. Guarda segurada não apara área, e o jogo explica por quê. O golpe segue inteiro para os outros jogadores.
- **Vigor:** esquiva 11 (era 16), guarda 14 (era 22), golpe custa 40% do que custava, acertar devolve 3, regeneração mais rápida. Aparo devolve 18 no golpe comum, 26 na onda, 30 no azul. Não foi retirado: agora mede só a defesa.
- **Vida perdida:** nenhum golpe tira mais de 38% da vida cheia; o que acerta até 30 ticks depois de outro fere 40%. Azul sem aparo não zera mais o vigor. Dano dos chefes igual.
- **Atordoamento:** Badalo ajoelha 84 ticks (era 48), Devorador 92 (70), Dorso tonto 104 (84), Quebra-Rodas encharcado 144 (124), Iven aparado 46 (30).
- **Mobilidade:** a conta do passo rápido exigia mais espaço do que o passo tinha, então chefe largo nunca saía do lugar. Corrigida. Cada chefe se move e responde a seu jeito a quem fica nas costas, foge, atira de longe ou segura a guarda.
- **Segundas fases** (Badalo, Dorso, Quebra-Rodas, Devorador): preparo mais curto, golpes que se ligam com aviso inteiro e mais frequentes conforme a vida cai. A primeira fase tem menos golpes. Iven continua com uma fase.
- **Sinais:** aro azul aos pés de quem vai receber a onda, que se fecha no instante do aparo; vermelho só no que não se apara.
- **Câmera:** recua e sobe até o chefe caber no quadro, abre mais durante o golpe e acompanha até a metade um chefe que se desloca rápido.
- **Manifestações:** preparo de 3 a 6 ticks (era 4 a 12), custo e recarga menores, toque adiantado espera 9 ticks em vez de se perder. O Ímpeto sobe também com golpe comum que acerta.
- **Visual:** Badalo (rosácea acesa, dentes no lábio do sino, estandartes rasgados) e Iven (casaco longo, gola alta, meia capa, diadema). Fonte: `tools/bb/cria01030.py`.

## Orun refeito
Sem coleta, cargas, matérias ou fusões; a tecla U não faz mais nada nele. É o mesmo com J ligado ou não.
- **1 Fogo, dano:** corte que incendeia. De novo: o rastro irrompe.
- **2 Água, resposta:** puxa; o primeiro golpe comum que chegar perde 60% e volta como onda. De novo: solta antes e devolve 14 de vigor.
- **3 Terra, postura:** placas que cobrem de um golpe comum. De novo: são arremessadas.
- **4 Ar, movimento:** passo para o lado pedido. De novo: estocada; se acertar, o passo volta na hora.
- **Página + 1, Convergência:** os quatro no mesmo círculo, em 26 ticks (eram 42).
Sons e efeitos dos quatro refeitos. O código das fusões antigas segue em `OrunNova`, sem tecla que o alcance.

## Novo
12 sons (`tools/gen_sounds2.py`), `tools/anim/apressa.py` (encurta preparo sem refazer o clipe), textos em `tools/textos_01030.py`.

## Ficou igual
Vida e dano dos chefes, armas e golpes do jogador, campanha, saves, combo aéreo, Iven em uma fase.

## Pendências e limites
- Tempos e valores são ponto de partida.
- Decidir com o jogo se o vigor fica.
- Entrada cinematográfica e arena que se transforma: 0.10.31, no Último Badalo primeiro.
- Fusões antigas de Orun: apagar o código quando o criador aprovar o novo.

## Onde testar
Arena.
- Badalo, golpes 3 e 7, perto e longe: a onda se apara no aro azul? A segunda onda pede outro toque?
- Guarda segurada e toque na mesma onda; golpe vermelho com defesa erguida.
- Chefe em chão livre e ao lado de uma coluna; flecha alta e baixa.
- F depois de um aparo. Dois jogadores no mesmo pulso.
- Orun: cada tecla uma vez e duas vezes; a estocada de ar devolve o passo? A suprema enche numa luta?
- O vigor deixou de atrapalhar?

## Skills usadas
ohm-combate, ohm-golpes, ohm-animacao-3d, ohm-arte, ohm-engenharia.
