---
name: ohm-mods
description: Integrar mods, recursos visuais e configurações opcionais de OHM.
---

Identifique o efeito pedido e a versão real de Minecraft e NeoForge no projeto. Consulte a entrada específica em GPT/03-DIRECAO-ARTISTICA/MODS-E-PODERES.md e a decisão aprovada correspondente. Verifique dependências, lado cliente ou servidor e licença do arquivo escolhido.

Escolha um responsável por efeito. Exemplo de Q00, a folha narrativa continua sincronizada pelo OHM mesmo quando o mod produz folhas ambientais. Evite partículas e áudio duplicados. Isole dependências opcionais para que sua ausência não impeça carregar a campanha. Preserve leitura dos golpes sem shaders.

Registre versão, instalação reproduzível, configuração e efeito esperado em docs/COMO-ABRIR.md. Distinga mod detectado, recurso configurado e resultado observado em partida. Não redistribua JARs sem licença apropriada.

Lição da 0.6.5.1 (Epic Fight). Sintoma: a espada da viagem atacava como soco. Causa: `data/ohm/capabilities/weapons/espada_viagem.json` usava campos de tipo de arma (`category`, `combos`) e não tinha `"type"`, então o item ficava sem capacidade e caía no punho. Regra: arquivo de item = `"type": "epicfight:<preset>"` + `attributes` (`common` ou `one_hand`/`two_hand`) e, se quiser, `collider`. Combos próprios exigem um tipo de arma separado; antes de criar, confira o formato no jar instalado.

## Lição 0.7.0: Epic Fight 21.17.3.1 conferido no jar
- Teclas `key.epicfight.*`: switch_mode R, lock_on G, dodge Alt esq., guard botão direito, attack/weapon_innate_skill botão esquerdo. EF não usa Z.
- PlayerPatch: isEpicFightMode/toEpicFightMode(boolean)/getPlayerMode, getStamina/getMaxStamina/setStamina(float)/setStaminaRegenAwaitTicks(int). `isBattleMode` NÃO existe.
- Câmera: `EpicFightCameraAPI.getInstance()` com isTPSMode/isLockingOnTarget. Camadas de HUD do EF têm namespace `epicfight`: ocultar só com a HUD do OHM visível e registrar o nome uma vez.
- Ainda não conferidos: formato `combos` de tipo de arma e API para tocar animação no servidor.

## Lição 0.7.1: guarda e tipos de arma do Epic Fight (conferido no bytecode)
- A guarda/aparo do EF recusa só `epicfight:unblockable` (constante UNBLOCKALBE) e algumas tags vanilla; `bypasses_shield` é ignorada. Dano já resolvido pelo OHM vai nessa tag.
- Tipo de arma em `data/<ns>/capabilities/weapons/types/<nome>.json`: `category` e `collider` {number, size[3], center[3], decimais} obrigatórios; `combos` por estilo (`one_hand`...), penúltimo = investida e último = aéreo; erro só aparece quando um item usa o tipo (`Error while deserializing datapack` / `Can't read item capability`).
- Animações: `yesman.epicfight.gameasset.Animations` (AnimationAccessor) + `LivingEntityPatch.playAnimationSynchronized(accessor, float)` no servidor.

## Lição 0.7.2: estado no item
- Papel de equipamento fica num componente do próprio item: acompanha o exemplar entre inventários e impede duplicação. Backpacked 3 tem espaço próprio e dispensa Curios.

## Lição 0.9.0: tecla própria também cede
- Ao entrar uma tecla nova, a do OHM é que muda se houver conflito com a escolha do jogador. Página de mod confirma publicação, não convivência: registre a diferença em `docs/MODS-<versão>.md`.

## Lição 0.9.1: dois mapas
- O minimapa é nativo e some sozinho se houver JourneyMap, Xaero ou VoxelMap; objetivo e bússola continuam. Função que outro mod popular também faz precisa dessa saída.

## Regra 0.9.2: cinco níveis
- Pesquisado, arquivo localizado, detectado, integrado, confirmado em partida. Só o relato do criador leva ao último. Dado que ninguém leu é "não conferido".

## Lição 0.10.3: corpo e trava do Epic Fight
- Sintoma: traços do povo sumiam em combate. Causa: o Epic Fight só repete `RenderLayer` de classe registrada, e camada anônima cai na genérica. Regra: camada do jogador tem classe própria e entra em `compat/EpicFightLooks`, presa à articulação.
- A trava dele aceita qualquer ser vivo. Quem escolhe o alvo é `client/LockOn`: a entidade entra antes de `setLockOn`.

## Lição 0.10.8: tecla nova
- Sintoma: a coleta de Orun abria os emotes. Causa: a tecla padrão foi escolhida sem olhar as dos mods instalados. Regra: confira o `options.txt` do criador antes de escolher, e corrija a configuração salva com `client/KeyCare`; mudar só o padrão não alcança quem já jogou.

## Regra 0.10.9: Photon 2 como dependência opcional
- Só `client/vfx` conhece o Photon, e só `Vfx` é chamada de fora. Sem o mod, ou se ele falhar, `Vfx.on()` é falso e a malha antiga do OHM desenha. Nunca importe `com.lowdragmc` fora dessa pasta.
- Para jogar: os JARs `-all` de Photon 2.2.14 e LDLib2 2.2.52. Para compilar: os simples dos dois e o KilaGraph, em `dependencias/`, fora do repositório.
- Photon é GPL-3.0 e LDLib2 é LGPL-3.0: use só a API, não copie código nem redistribua os JARs. Distribuir o OHM ligado ao Photon exige decidir a licença antes.

## Lição 0.10.10: mod que corta partículas
- Sintoma: a 0.10.9 ficou igual à 0.10.8, sem erro no log. Causa: o Subtle Effects decide se desenha pela caixa e pela posição comuns de `Particle`, e o Photon as deixa na origem do mundo. Regra: toda cena passa por `client/vfx/Culling.spare` antes de entrar no mundo. Ao integrar um mod que desenha, procure nos outros mods quem intercepta o mesmo ponto.

## Lição 0.10.15: golpe no ar do Epic Fight 21.17.3.1 (lido no bytecode)
- `AirSlashAnimation` já multiplica o dano por 1,5, move na vertical e não para o corpo. Desconte isso no valor do golpe e escreva `move_vertically: false` no clipe se a altura for do servidor.
- `setDeltaMovement` com `hurtMarked` no servidor funciona durante a animação: ela preserva a velocidade vertical. A esquiva dele não sai no ar; ali a tecla é lida por `client/SampleInput`.

## Lição 0.10.16: Epic Fight 21.17.3.1
- A barra de vida dele sobre a cabeça obedece ao campo `ClientConfig.healthBarVisibility`. `Plates.foreign` o põe em NONE na campanha e devolve a escolha do jogador na saída. O arquivo de configuração não é tocado.
- `getTarget` do jogador serve no servidor para a trava e para a mira (`EpicFightServer.target`).

## Lição 0.10.17: vigor do Epic Fight 21.17.3.1 (lido no bytecode)
- A volta do vigor não olha o movimento. O que a segura é a espera de 30 ticks que toda ação e todo gasto reiniciam; `EpicFightServer.awaitAtMost` a encurta quando a ação acaba.
- A esquiva dele cobrava antes e o OHM devolvia a diferença. Agora o preço entra no evento `CONSUME_SKILL` (`readyPrice`): uma cobrança só. `SkillConsumeEvent` usa `getEntityPatch`.

## Lição 0.10.18: som de golpe do Epic Fight
- `swing_sound` sai quando a janela de contato abre, não quando o corpo começa. Arquivo com o pico no fim soa atrasado: ponha o pico nos primeiros 100 ms.

## Lição 0.10.19: a mão do Epic Fight
- A arma entra na junta `Tool_R` com 0,13 para dentro e meia-volta de 90 graus em x: o ponto (x, y, z) da exibição vira (x, z, −y − 0,13). A caixa (`collider`) usa esse mesmo referencial, com `size` em metades; confira se cobre a parte que fere.
- Os golpes dele ignoram a proteção de meio segundo do alvo; quem evita o segundo dano é a lista `getCurrentlyAttackTriedEntities`.

## Lição 0.10.46: filme claro do Photon e guia do Epic Fight
- Sintoma: película branca sobre o corpo ao carregar. Causa lida no `kila.fsh`: a distorção multiplica a cópia da tela pela textura; sem a cópia, sobra a textura cinza-clara. Regra: não use distorção do Photon; quem precisa de dobra da tela faz o próprio sombreador.
- O contorno do alvo é opção do Epic Fight e volta se o jogador recarregar a configuração: `Plates.outline` a desliga de tempos em tempos.
- O Epic Fight desenha a arma lendo a mão durante `render`. Para escondê-la, esvazie a mão só dentro dessa chamada e devolva no `finally`.
