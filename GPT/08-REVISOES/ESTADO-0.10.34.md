# Estado da 0.10.34-claude

Orientação [053](../09-DECISOES-APROVADAS/053/README.md). Ramo `claude/project-thread-nyyztc`. Contém a 0.10.33.

- **Implementada:** tudo o que está abaixo.
- **Compilada:** sim, na 1ª. SHA-256 `ec2e4b1d3da44b66dee263b07b816612e1a20c0d9ca4372f659078ec6214fd85`.
- **Instalada:** ainda não.
- **Observada em jogo:** não. Só revisada por leitura.

## Novo
- **Entrada de cada chefe**, com o ritmo do Último Badalo: barras, planos, nome grande e linha menor. Repetir a luta na mesma sala usa a versão curta; dá para pular.
  - Quebra-Rodas sobe do fundo do açude. Dorso de Cobre chefe cai enrolado do teto da mina, quica e se abre. Devorador de Ecos rasga a clareira e sai pelos ganchos. Iven desce da noite, crava o sabre na ponte e diz duas falas.
- **Sala viva em todas:** o impacto abre o teto e muda o chão em anel; cada fase traz outra matéria e outra cor de céu.
  - Açude: as pedras secas mudam de lugar na segunda fase.
  - Mina (sala nova): quatro pilares de cobre. O Dorso que bate num pilar o derruba, e esse choque vale por dois. Sempre sobram dois; a troca seguinte os repõe.
  - Clareira (sala nova): quatro pedras que servem de abrigo e trocam desde a primeira fase. O salto do Devorador desfaz a que ele atinge.
  - Ponte: teto e piso mudam; nada se move, para não atrapalhar o corpo a corpo.
- **Queda de cada chefe:** ele resiste, cede, tomba, e a câmera fica com ele até o silêncio. Cerca de 5,5 segundos, sem dano para ninguém. O relatório vem depois.
- **Golpe final:** quando o golpe de um chefe mataria, ele chega à pessoa, arma, segura e acerta; o corpo cai e a tela escurece em "Você caiu". 4,2 segundos. A luta continua perdida.
- 18 sons novos.

## Mudou
- **Armas não quebram:** as do OHM e as comuns (espadas, machados, arcos, bestas, tridente, maça). Inclui as que já estão na bolsa.
- O Dorso chefe começa mais longe na sala dele.
- O teto do céu ganhou uma cor por chefe na segunda fase; o do Badalo é o mesmo.

## Onde está
`entity/Palco` (contrato da cena), `entity/Colosso` (entrada, queda e golpe final comuns), `entity/Devorador`, `yard/SalaViva` (substitui `Campanario`; uma linha por sala em `PLANS`), `yard/Yard.farewell`, `client/cinema/BossStage`. Textos em `tools/textos_01034.py`. Regra em `ohm-cena`.

## Ficou igual
Luta, sala e números do Badalo; vida, dano e postura de todos; modelos; Devorador do prólogo e menor; Dorso comum; campanha; saves; armaduras e ferramentas gastam como antes.

## Pendências e limites
- Tudo isso só acontece na Arena, com um chefe só, luta inteira e na sala dele. Outra sala, treino de um golpe e alvo parado seguem diretos. O golpe final vale em qualquer sala da Arena.
- Em grupo, só a morte de quem abriu a sala tem o golpe final; o convidado volta à entrada, como antes.
- O golpe final e as poses da queda usam movimentos que cada chefe já tinha; nenhuma animação nova no Blender.
- Os planos encolhem com o corpo do chefe por conta, e não foram vistos.

## O que observar
- Alguma câmera atravessa parede ou corta o chefe do quadro?
- O Devorador sai do chão sem flutuar? O Dorso quica e se abre sem tranco?
- Os pilares da mina caem na hora do choque?
- No golpe final, o chefe acerta onde a pessoa está e ela fica caída?
- A queda cansa quando a luta se repete?

## Skills usadas
ohm-cena, ohm-combate, ohm-animacao-3d, ohm-engenharia, ohm-otimizacao, ohm-arte.
