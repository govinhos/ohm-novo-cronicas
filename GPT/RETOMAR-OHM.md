# OHM · Guia para retomar o projeto em outro chat

**26 de dezembro de 2026 · 0.10.23-claude · orientação 042 · contém spoilers**

Este documento registra o trabalho até o [commit df9f14b](https://github.com/govinhos/ohm-novo-cronicas/tree/df9f14b15a5305200a708995a7af47b4454949c3). O ramo de backup conserva a árvore versionada e o histórico desse ponto. Serve como memória de projeto. Não inclui a conversa integral, os mundos, as configurações locais, a instalação do Minecraft nem o JAR atual em `dist`.

## Mensagem para colar no próximo chat

> Continue o projeto OHM em português do Brasil. Leia este guia e a revisão mais recente do ramo ativo do Claude em govinhos/ohm-novo-cronicas. A última base revisada aqui é df9f14b, versão 0.10.23, orientação 042. Confira se há commits posteriores e se o Claude mudou de ramo. Compare o código com as decisões e meus relatos. Separe o que está publicado, instalado, observado em jogo e apenas proposto. Atue como revisor e diretor de narrativa, arte e gameplay. Claude implementa. Use poucas leituras dirigidas, sem testes automáticos nem abrir o jogo. Apresente achados por prioridade com evidências e aguarde minha aprovação para publicar novas orientações.

## Onde continuar

1. Consulte o [ramo do Claude](https://github.com/govinhos/ohm-novo-cronicas/tree/claude/project-thread-nyyztc), confira o último commit e leia `gradle.properties`. Na data deste guia, `main` parava em `819cb6f`, orientação 037, e o ramo ativo continha esse histórico mais 159 commits. Nunca conclua que o desenvolvimento parou só porque a main não mudou.
2. Abra [o índice GPT](README.md), a [042](09-DECISOES-APROVADAS/042/README.md) e o [estado da 0.10.23](08-REVISOES/ESTADO-0.10.23.md). Esses links relativos mostram a fotografia salva. Para descobrir novidades, consulte também os mesmos caminhos no ramo ativo.
3. Compare os commits seguintes com `df9f14b15a5305200a708995a7af47b4454949c3`. Se o trabalho migrou, confira ancestralidade, versão e relatórios antes de comparar. Não desenvolver no ramo de backup. Uma restauração, se necessária, deve começar em um ramo novo a partir desse commit.
4. A última orientação escrita por GPT foi a [037](09-DECISOES-APROVADAS/037/README.md). Claude documentou 038–042. A 042 registra liberdade para experimentar e diz que a avaliação do criador está pendente. Consulte o número livre antes de preparar outra orientação. Não reutilize 038 nem trate 043 como aprovada.

## Como a equipe trabalha

- O criador decide, joga e relata a experiência. Claude implementa código, recursos, animações, integração e versões. GPT revisa, cuida de continuidade, direção artística, design, estudos e prompts. As atribuições antigas dos Orquestradores servem como contexto histórico.
- Em revisões, não rodar testes automáticos, abrir Minecraft, disparar clientes, compilar ou produzir capturas em lote. Ler o diff e os trechos necessários. Nos prompts ao Claude reforçar as skills pertinentes em [ .claude/skills ](../.claude/skills/), economia de tokens e ausência de testes automáticos. Para uma entrega autorizada, conferir o processo indicado na versão vigente antes de compilar. Pedir resumo curto, ramo, SHA e pendências honestas.
- O usuário prefere prompts prontos para colar e protótipos legíveis no celular. Se pedir só o prompt, entregar apenas o prompt. Uma orientação publicada não prova recebimento. Buscar evidência no ramo de trabalho.
- Preservar saves e alterações do Claude. Não publicar conteúdo pessoal, caminhos da máquina, mundos ou bibliotecas de terceiros. A pasta GPT pública tem autorização para lore com spoilers.

## O que faz OHM ser OHM

**Campanha.** Terceira pessoa, combate inspirado em souls e hack and slash, com liberdade de exploração. O prólogo individual percorre a Estrada de Eldhollow, a queda da luz, os Rastejantes, Tess, o Devorador e a chegada a Havenfall. A abertura deve contar a história pelo ambiente, sem a antiga conversa do poço. Havenfall deve ser uma fortaleza habitada. A Guilda prepara a saída para o mundo aberto e o encontro com amigos. Preservar a exploração além da rota da missão e condicionar a progressão narrativa às escolhas de cada jogador.

**Limites da lore.** A caravana testemunha um “cometa”, uma reação Aethari e um tremor. A explicação interna envolve o sinal de Ohm Cósmico amplificado pela Agulha. Guardar os segredos da Constelação, Lucien e o conflito entre a história oficial e a verdade. Manter a escolha individual em Elar. Diferenciar as propostas de próximos capítulos do cânone.

**Manifestações.** Aethr altera espaço, tempo e gravidade. Orun atua nos processos naturais e combina elementos. Nhar transforma o corpo e explora adaptação e o sombrio. Em cada área jogável nova ou reformada, prever água e fogo ou calor interativos, inclusive nas fases de arenas fechadas. Os planos de uma quarta via secreta continuam separados da entrega atual.

**Arsenal.** Nos pares de escala, manter somente a versão Grande ou Colossal em todo o jogo, inclusive treino e recompensas. A família deve ser reconhecível pelo gesto, peso, alcance e som. A afinidade da peça, a maestria da família e a Manifestação são camadas distintas no estudo de progressão. Preservar os sons de Grimório, Cajado e Lanterna. Priorizar animação corporal, contato do fio ou da cabeça da arma, rastros fluidos, pausa breve no acerto, impulso de câmera confortável e impactos localizados. Não encobrir os sinais azuis e vermelhos do inimigo.

## Estado técnico conferido

Minecraft 1.21.1, NeoForge 21.1.265. Na pasta de mods conferida havia Epic Fight 21.17.3.1, Photon 2.2.14, LDLib2 2.2.52 e `ohm-0.10.23-claude.jar`. O SHA-256 lido no arquivo instalado coincidiu com o relatório de entrega.

```text
18a94d8dbc6dff84aebca323509f41fb54d88f925517fe87689a25f2cd36abef
```

Isso confirma a cópia instalada naquela pasta. O carregamento em jogo, a sensação das animações, o áudio e dois jogadores simultâneos não foram verificados nesta revisão. As experiências abaixo são da **Arena com J ligado**. Não presumir transferência para a campanha.

| Versão | Mudanças que importam para a continuidade |
|---|---|
| [0.10.19](08-REVISOES/ESTADO-0.10.19.md) · [038](09-DECISOES-APROVADAS/038/README.md) | Corrigiu a empunhadura da Foice, o contato com o alvo, a autoria dos efeitos em dupla, a condição de lançamento de minibosses, o oitavo golpe e a queda sem piso. |
| [0.10.20](08-REVISOES/ESTADO-0.10.20.md) · [039](09-DECISOES-APROVADAS/039/README.md) | Inércia, desfechos, silhuetas residuais, transições e reação por material. Quebra-Rodas passou a responder como pedra. |
| [0.10.21](08-REVISOES/ESTADO-0.10.21.md) · [040](09-DECISOES-APROVADAS/040/README.md) | Separou ataque de salto e perseguição aérea. Espada Grande Colossal recebeu 22 gestos e três golpes intermediários no ar. |
| [0.10.22](08-REVISOES/ESTADO-0.10.22.md) · [041](09-DECISOES-APROVADAS/041/README.md) | Foco leve, entrada aérea com comando guardado, ajustes de dano e Horizonte Partido com 24 gestos. Outras seis armas ganharam impactos. |
| [0.10.23](08-REVISOES/ESTADO-0.10.23.md) · [042](09-DECISOES-APROVADAS/042/README.md) | Foco por golpe, continuidade da sequência após habilidade, entrada do aliado, 22 gestos de poderes e Forma Primordial, seis perfis de impacto e nove combinações de Enlace. |

**Controles e regras.** B ou Tab têm precedência sobre o foco leve. Para perseguir o inimigo lançado, pular e atacar. Um salto comum conserva um único golpe. Do Shunpo aceito ao pouso, as habilidades ficam presas. O personagem que continua no chão mantém acesso aos poderes, sem atingir o alvo suspenso. Chefes reais não sobem. O miniboss precisa estar vulnerável. O recurso aéreo é de 10 de Impulso por alvo, compartilhado em dupla. A Marreta consome 5 por golpe, a Foice 2, a Espada Grande 3 e o Horizonte 2. O Shunpo custa 8 de vigor.

**Enlace.** O efeito de uma habilidade compatível abre uma janela de 60 ticks, cerca de três segundos a 20 TPS, para um golpe. Orun tem Fogo, Água, Terra e Ar. Aethr tem Ruptura, Singularidade e Inversão. Nhar tem Carapaça e Procissão. Garras, Ossatura, Intervalo e supremas ficam fora. Não confundir a continuação da sequência de arma com o bônus do Enlace.

## Parecer de revisão para levar adiante

Os cinco problemas da revisão 037 receberam alterações correspondentes no código. Há autoria do contato em [WeaponFx](../src/main/java/com/ohm/combat/WeaponFx.java#L125-L144), filtro local em [Impact](../src/main/java/com/ohm/client/render/Impact.java#L120-L139), proteção do miniboss em [Aerial](../src/main/java/com/ohm/combat/Aerial.java#L278-L284), contagem em [Control](../src/main/java/com/ohm/combat/Control.java#L66-L90), aproximação do contato pela pose em [WeaponMarks](../src/main/java/com/ohm/client/render/WeaponMarks.java#L119-L134) e saída sem piso em [Juggle](../src/main/java/com/ohm/combat/Juggle.java#L534-L550). A aproximação visual tem uma alternativa quando a pose não pode ser lida.

**Pontos em aberto por leitura, sem reprodução em jogo**

1. **Enlace e classes à distância.** [Manifest](../src/main/java/com/ohm/combat/Manifest.java#L562-L580) só chama `Bond.hit` no evento direto e exclui `Bow.landing()` e `Technique.striking`. O [arco](../src/main/java/com/ohm/combat/Bow.java#L429-L446) e os [feitiços](../src/main/java/com/ohm/combat/Spells.java#L865-L871) usam outros caminhos. Definir a regra dessas armas. Se elegíveis, consumir no primeiro acerto real e evitar duplicação em área. Se exclusivas do corpo a corpo, explicar a restrição antes do gasto.
2. **Alvo móvel.** [Bond](../src/main/java/com/ohm/combat/Bond.java#L32-L84) grava a posição no contato. [Forms](../src/main/java/com/ohm/combat/Forms.java#L131-L154) procura vítimas na área depois de 2 a 6 ticks. O golpe pode afastar o alvo antes da repetição. Distinguir efeitos presos ao inimigo dos que devem permanecer no terreno.
3. **Foco e obstáculos.** [Focus](../src/main/java/com/ohm/client/Focus.java#L66-L83) exige visão livre para escolher um alvo, mas a retenção durante o golpe não repete essa exigência nem o limite inferior de altura. Observar inimigos que passam atrás de colunas ou caem de um patamar.
4. **Entrada em dupla.** [Juggle.joins](../src/main/java/com/ohm/combat/Juggle.java#L139-L148) permite guardar a intenção sem a verificação de tempo restante de [pursue](../src/main/java/com/ohm/combat/Juggle.java#L261-L288). Perto do fim, o amigo pode pular sem entrar. Unificar a condição e comunicar a recusa.

**Próximas decisões.** O criador ainda precisa avaliar a força da Foice, a clareza dos poderes e o Enlace. A quebra de combo do próprio jogador segue proposta. Espada de Viagem, Lança, Dentes do Vau, Fio da Vigília, Farol Submerso e Punhos não receberam o ciclo completo de gestos no Blender, combo aéreo e desfecho. Claude sugeriu Lança, Punhos e mais criaturas articuladas para a 0.10.24, depois levar à campanha somente o que for aprovado para a 0.11.0. Antes de expandir, recomendo resolver o alcance do Enlace e a entrada em dupla. Estas recomendações não constituem uma nova orientação aprovada.

## Referências para consultas pontuais

- [Cânone](01-CANONE/BASE.md) · [Eldhollow](02-HISTORIA/ELDHOLLOW.md) · [Campanha e Guilda](09-DECISOES-APROVADAS/021/01-Campanha.md) · [Roadmap](09-DECISOES-APROVADAS/031/031-Roadmap.md)
- [Direção permanente de áreas](09-DECISOES-APROVADAS/025/Direcao-permanente.md) · [Artbook III](10-ARTES-CONCEITUAIS/ARTBOOK-VOL-03/README.md) · [Referência de movimento](09-DECISOES-APROVADAS/034/referencia.mp4)
- [Afinidades](09-DECISOES-APROVADAS/031/Afinidades.md) · [Árvores](09-DECISOES-APROVADAS/028/Trilhas.md) · [Atlas histórico](09-DECISOES-APROVADAS/029/Atlas-45.md) · [Quarta via](09-DECISOES-APROVADAS/029/Quarta-Via.md)
- [Combate aéreo](09-DECISOES-APROVADAS/035/README.md) · [Piloto Blender](09-DECISOES-APROVADAS/036/piloto/) · [Movimento e impacto](09-DECISOES-APROVADAS/037/Movimento-e-impacto.md) · [Produção atual no Blender](../tools/blender/README.md)
