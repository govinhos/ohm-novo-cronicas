# Estado: 0.10.11 · Amostra da reforma do combate (25/12/2026)

O criador achou os golpes duros e os poderes pouco divertidos, e pediu combate cinematográfico, no caminho dos addons do Epic Fight. Escolheu "uma amostra completa" na Arena antes de reformar o resto. Compilou na única tentativa; revisado só por leitura, nada foi visto nem ouvido em jogo. A campanha não mudou.

**Onde.** Arena do criador, Espada de Viagem na mão. Ligada por padrão; J (ou o botão em Efeitos e comparação) volta à versão atual sem parar a luta.

- **Corpo em cadeia** (`tools/anim/corpo.py`, `CADEIA`): quadril, peito, mão da arma, mão livre e cabeça saem em tempos diferentes. Opcional por clipe; os antigos não mudam.
- **Espada:** quatro golpes que nascem da pose em que o anterior acaba (desce, volta, gira, salta e desaba); carregado (segurar depois de um corte), corrida, ar, saída da esquiva e estocada depois do aparo. O pedido espera até 10 ticks pelo corpo. Parada curta em todo acerto; corte com espessura no Photon.
- **Peso Suspenso, Trilha de Gelo, Braços da Ossatura:** o corpo inteiro faz o gesto com a espada e o efeito sai no quadro dele (8, 7 e 12 ticks). A segunda ordem de Peso Suspenso é um salto que desaba e bate no chão mesmo sem alvo.
- **Queda do Firmamento:** gesto de 2,95 s, céu que se abre sobre a área e desce no tick do dano, câmera própria só para quem usa. `config/ohm-conforto.txt` em 0 desliga a câmera. Sem proteção durante a cena: decisão do criador pendente.
- **Conserto que vale para as duas versões:** a queda do Firmamento era desenhada 16 ticks depois do dano; agora cai junto.

**Reutilizar:** `combat/Sample` (escolha do golpe pelo contexto, pedido guardado, `body` + `later` para o efeito no quadro do gesto), `client/SampleInput` (padrão de `BowInput`), `CADEIA`.

**Limites:** só a Espada de Viagem; no chão, para as técnicas; a carga não se cancela com esquiva, só soltando; a câmera da suprema pede a terceira pessoa do OHM.

**A observar:** se segurar depois do corte é natural ou atrapalha; se a parada no acerto cansa; se o corpo atravessa o chão nas técnicas que fincam a lâmina; se a câmera da suprema perde alguém de vista perto de parede.
