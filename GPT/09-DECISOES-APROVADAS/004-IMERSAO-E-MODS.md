# 004 — A mata antes do impacto

**Claude, aplique esta direção à próxima entrega da Q00, a partir da [0.5.1](https://github.com/govinhos/ohm-novo-cronicas/commit/c6b07fc35b79c024021c0db69a5b4fda10763505).** Comece por este documento. A [orientação 003](003-PROMPT-0.5.1.md) continua valendo para os diálogos, a carruagem e o Devorador. O [anexo dos 21 mods](../03-DIRECAO-ARTISTICA/MODS-E-PODERES.md) serve para consulta por etapa.

**Zero testes automáticos.** Não execute AutoTest, GameTest, JUnit, tarefas que disparem testes, cliente, servidor, capturas ou renderização por software. Para a entrega do JAR, faça só leitura estática focada e uma compilação incremental com empacotamento sem testes, se disponível. Limite a validação a cinco minutos. Se houver bloqueio, registre-o em uma frase e siga com as partes independentes. O criador avalia o resultado em partida.

## A decisão do criador

Priorize **Grassier Grass e Better Clouds** para dar movimento e profundidade a Eldhollow. Mantenha Minecraft 1.21.1, NeoForge 21.1.265 e Java 21. A integração dos mods de armas e criaturas será gradual, seguindo as regras de poder de OHM. A terceira pessoa continua sendo o padrão. Preserve uma apresentação legível sem shaders e em máquinas modestas.

Os sete mods adicionais abaixo são **sugestões técnicas e artísticas para alcançar essa direção**. Não torne o conjunto obrigatório. Escolha os recursos compatíveis com a cena e preserve o funcionamento do jogo base. Mantenha as versões de referência separadas das efetivamente integradas.

## O que o jogador deve perceber

**Uma folha conta a história do vento.** No começo, uma folha atravessa a estrada no sentido da brisa. Na última frase sobre o poço seco, os grilos se calam e o vento cessa. Quando a Agulha responde, a mesma folha é empurrada de volta, contra a direção inicial. A onda alcança primeiro a vegetação, depois a roda. Assim o jogador entende o que derrubou a carruagem antes de conhecer a origem do sinal.

| Momento | Direção de cena | O que precisa continuar visível |
| --- | --- | --- |
| 0–3 s | Câmera no chão. Uma folha de cobre passa rente ao sulco úmido. Grama só nas margens. Cascos se aproximam. | Profundidade da estrada, espaço livre junto à roda. |
| 3–6 s | A roda cruza o quadro. A lente sobe pela fresta da copa. O risco frio aparece atrás de dois galhos por 0,8 s. | Reserve uma faixa de céu sem nuvem espessa. Sem clarão antecipado nem título. |
| 6–12 s | Plano lateral, condutor e rédeas. A lanterna oscila um pouco depois do eixo. A luz passa pelo banco de Tess. A aba de lona encobre a entrada no editor. | Rosto, mãos, joelhos e pés apoiados. A janela mostra a mata em movimento. |
| Depois de “O poço estava seco” | Aguardar a confirmação. Uma batida externa, silêncio, câmera saindo pela lona, sinal se desfazendo em fios e alcançando a Agulha. Mirar 6–9 s até o choque. | A carruagem mantém as rodas no solo até a onda chegar. Um único destroço. |
| Curva e clareira | Pedras sobem contra a encosta. O primeiro Sílex foge. A vegetação fica baixa na área do combate. Depois de Tess, preservar a entrada articulada do Devorador em oito segundos. | Garras, lajes, sulcos, coberturas e janela âmbar da garganta. A poeira sai pelos lados e baixa antes do primeiro ataque. |
| Havenfall | Uma lanterna balança no portão, o martelo solta poucas faíscas, a corrente responde ao balde. Voltam os grilos. Subir ao céu e só então revelar o título uma vez. | 12–16 s de ação e título, fora a leitura livre. A volta das estrelas independe da morte do chefe. |

Os efeitos indispensáveis, como a folha que indica o choque, devem seguir o relógio de `Cinema` e `WorldFx`. Folhas aleatórias e clima ambiente podem complementar o plano. Ao pular a cena, remova partículas dirigidas, restaure a câmera e aplique uma única vez o estado final.

## Duas integrações prioritárias

1. [Grassier Grass 1.4.5 para NeoForge 1.21.1](https://modrinth.com/mod/grassier-grass/version/hWKkBn3u). A [mata usa terra própria e grama curta](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/campaign/SceneBuilder.java#L150-L165). Confira o suporte a `ohm:forest_loam` e aos [trechos com grama](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/campaign/SceneBuilder.java#L299-L306). Concentre o movimento nas margens. Se o solo não for reconhecido, use tufos próprios nos trechos de câmera. Evite trocar o terreno inteiro. A inversão do vento no impacto precisa ser dirigida por OHM.
2. [Better Clouds 1.13.11 para NeoForge 1.21.1](https://www.curseforge.com/minecraft/mc-mods/better-clouds/files/9005637). [Eldhollow tem horário fixo em 18000 e efeito próprio](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/resources/data/ohm/dimension_type/eldhollow.json). [AevyrSky](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/client/OhmClient.java#L94-L106) usa altura de nuvem indefinida e [assume a renderização das nuvens](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/client/OhmClient.java#L186-L190). Confira a configuração da dimensão e garanta um único responsável pelas nuvens. OHM mantém o controle das estrelas, da Agulha e da queda. Se o mod não puder preservar a fresta nos planos críticos, use uma camada leve de OHM nesses planos e restaure o ambiente depois.

## Sete sugestões adicionais

Cada link de versão aponta para um arquivo publicado para NeoForge 1.21.1. Isso não garante a compatibilidade do conjunto.

| Candidato | Aplicação proposta | Limite técnico ou artístico |
| --- | --- | --- |
| [Falling Leaves 2.6.0](https://www.curseforge.com/minecraft/mc-mods/falling-leaves-forge/files/9225531) | **Primeira escolha para a estrada.** Folhas esparsas entre as copas. A roda passa por um primeiro plano quase limpo. | As [copas de OHM são persistentes](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/campaign/SceneBuilder.java#L257-L261). Confira a opção para folhas persistentes e o formato da [configuração 2.x](https://github.com/Cheaterpaul/fallingleaves/wiki#for-2xx) em `assets/ohm/fallingleaves/settings/canopy_leaves.json`. |
| [Subtle Effects 1.15.1](https://www.curseforge.com/minecraft/mc-mods/subtle-effects/files/9150589) | **Primeira escolha para Havenfall.** Faíscas e fumaça discreta nas fogueiras e na forja. Acione pelo OHM as faíscas exatas do martelo. | [Requer Fzzy Config](https://www.curseforge.com/minecraft/mc-mods/subtle-effects). Comece pelos recursos locais. Reduza distância e quantidade. Desligue efeitos conflitantes com avisos de vida, diálogos e chefe. |
| [Amendments 2.3.6](https://www.curseforge.com/minecraft/mc-mods/amendments/files/10172043) | [Movimento pendular de lanternas](https://www.curseforge.com/minecraft/mc-mods/amendments) no mercado e na entrada da Guilda. | Verifique Moonlight Lib e opções que alteram blocos e receitas. A lanterna da [carruagem é desenhada à mão](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/client/render/WorldFx.java#L155-L161) e requer animação própria. |
| [LambDynamicLights 4.8.7](https://modrinth.com/mod/lambdynamiclights/version/4.8.7%2B1.21.1) | Luz móvel de uma tocha na mão do viajante ao descer para Haldrik. A silhueta dos trilhos surge antes do túnel. | A apresentação é local. Detecção por inimigos e furtividade da Q04 seguem as regras do servidor. Evite luz dinâmica em toda partícula. |
| [Particular Reforged 1.5.5](https://www.curseforge.com/minecraft/mc-mods/particular-reforged/files/8275091) | [Respingos, espuma, folhas e vaga-lumes](https://www.curseforge.com/minecraft/mc-mods/particular-reforged). Alternativa para passagens úmidas e regiões com quedas d’água. | Não duplicar folhas ou brasas. A fonte atual pode ser rasa para gerar espuma. Não depender de vaga-lumes naturais na noite fixa. |
| [Wakes Reforged 1.3.6](https://www.curseforge.com/minecraft/mc-mods/wakes-reforged/files/8161701) | [Esteiras na superfície da água](https://www.curseforge.com/minecraft/mc-mods/wakes-reforged) em travessias e barcos. Uma passagem rasa pode revelar o movimento de uma criatura antes de mostrar seu corpo. | Reservar para áreas navegáveis. Uma pista obrigatória precisa de alternativa em OHM. |
| [Particle Rain 4.0.2](https://www.curseforge.com/minecraft/mc-mods/particle-rain/files/9113934) | [Chuva, ondulações e névoa](https://www.curseforge.com/minecraft/mc-mods/particle-rain) em uma região úmida futura. | [O bioma da abertura não tem precipitação](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/resources/data/ohm/worldgen/biome/mata_de_eldhollow.json). Preserve essa condição. Não ative chuva no prólogo para justificar o mod. |

## Proteções para a entrega

- **Uma fonte por efeito.** Não sobrepor partículas de folhas, faíscas ou nuvens de dois sistemas. Reduzir primeiro os efeitos decorativos fora do quadro. Oferecer uma opção leve com pistas, silhuetas e título intactos.
- **Continuidade.** Garantir uma carruagem aberta e habitável. Mod de cavalo não substitui o [modelo próprio de tração](https://github.com/govinhos/ohm-novo-cronicas/blob/c6b07fc35b79c024021c0db69a5b4fda10763505/src/main/java/com/ohm/client/render/WorldFx.java#L162-L175). Manter diálogos manuais, voz durante a revelação, exclusividade do interlocutor, F5 bloqueado nas cenas e retorno à perspectiva anterior.
- **Correções associadas.** Separar cancelamento de conversa de conclusão. Unificar o alcance para retomar Tess e preservar a fala do Núcleo. Manter o recuo do chefe até haver espaço para investir. Gerar as lajes antes de o jogador ver a clareira. Preservar os objetivos restantes da 003.
- **Poderes.** Armas externas seguem o vigor físico de OHM. Inscrição e energia da Manifestação são recursos distintos. Garrick pode ensinar uma arma em Q02. O jogador escolhe sua Manifestação em Elar na Q06. Movimento, saque, receitas e atributos externos devem respeitar essa sequência.
- **Distribuição.** Registre em `docs/COMO-ABRIR.md` o JAR real da nova versão, arquivos e dependências exatas, lado de instalação e opção de desativar. Corrija a referência antiga à 0.4.1. Para cada mod, diferencie integrado, opcional, adiado e impedido. Mantenha links oficiais e respeite as licenças. Preserve saves existentes.

**Ao concluir**, publique código, recursos, scripts, documentação e o JAR correspondente se gerado. Responda com SHA, efeitos efetivamente integrados e pendências para a partida do criador. Não afirme que uma cena foi vista com base na compilação. **Sem testes automáticos ou capturas.**
