# Radar de mods · 0.9.2

**Nenhum mod novo entra na 0.9.2** e nenhum arquivo foi baixado ou executado. O OHM funciona sozinho. As páginas citadas foram consultadas nas
versões anteriores e no radar da orientação 021; nesta rodada não foram abertas de novo.

**Níveis:** *pesquisado* (só a página) · *arquivo localizado* (link exato para 1.21.1 NeoForge) · *detectado* (o código pergunta se está instalado) ·
*integrado* (o código muda com ele) · *confirmado em partida* (o criador viu funcionar). **Nenhuma linha abaixo está registrada como confirmada
nesta versão.** "Não conferido" quer dizer que ninguém leu essa informação.

| Mod | Nível | Versão e fonte | Dependências | Lados | Configuração | Conflitos e limites |
|---|---|---|---|---|---|---|
| Epic Fight | integrado, opcional | [21.17.3.1](https://www.curseforge.com/minecraft/mc-mods/epic-fight-mod/files/8175609) | conferir na página | cliente e servidor | teclas dele cedem às do OHM | Sem ele não há vigor, guarda nem corpo dos golpes. Nomes internos são lidos por reflexão: outra versão pode mudar |
| Shoulder Surfing Reloaded | integrado, opcional | [arquivo 8950385](https://www.curseforge.com/minecraft/mc-mods/shoulder-surfing-reloaded/files/8950385) | não conferido | cliente | `camera_ombro` em `config/ohm-controles.txt` | Nas cenas a câmera é do OHM |
| Better Clouds | integrado, opcional | [1.13.11](https://www.curseforge.com/minecraft/mc-mods/better-clouds/files/9005637) | YetAnotherConfigLib | cliente | `nuvens` em `config/ohm-ceu.txt` | O OHM esconde as nuvens em algumas cenas |
| Grassier Grass | integrado, opcional | [1.4.5](https://modrinth.com/mod/grassier-grass/version/hWKkBn3u) | não conferido | cliente | `grama` em `config/ohm-ceu.txt` | A onda de vento da queda é do OHM |
| Falling Leaves | integrado, opcional | [2.6.0](https://www.curseforge.com/minecraft/mc-mods/falling-leaves-forge/files/9225531) | não conferido | cliente | nenhuma do OHM | Com ele, as folhas de ambiente do OHM se desligam |
| Subtle Effects | integrado, opcional | [1.15.1](https://www.curseforge.com/minecraft/mc-mods/subtle-effects/files/9150589) | não conferido | cliente | nenhuma do OHM | A poeira dos passos é dele |
| Fusion | integrado, opcional | [1.3.17](https://www.curseforge.com/minecraft/mc-mods/fusion-connected-textures/files/10041117) | não conferido | cliente | pacote de recursos embutido, desligado por padrão | Só texturas |
| LambDynamicLights | detectado | [4.8.9+1.21.1](https://modrinth.com/mod/lambdynamiclights/version/4.8.9+1.21.1) | não conferido | cliente | nenhuma do OHM | Só aparece no log |
| JourneyMap, Xaero, VoxelMap | detectado | JourneyMap [6.0.1](https://www.curseforge.com/minecraft/mc-mods/journeymap/files/8448452); os outros sem arquivo localizado | não conferido | cliente | minimapa em auto, sim ou não, no mapa grande | O minimapa do OHM sai de cena. Eles não recebem nossos sinais |
| GeckoLib | detectado | [arquivo 7707149](https://www.curseforge.com/minecraft/mc-mods/geckolib/files/7707149) | não conferido | não conferido | nenhuma | Modelos continuam próprios |
| Continents, Tectonic, In Control! | arquivo localizado | ver `021/04-Radar-de-mods.md` | não conferido | não conferido | nenhuma | Mudam terreno ou fauna: só em mundo novo e perfil separado. In Control! é beta |
| Lootr, Small Ships | arquivo localizado | ver `021/04-Radar-de-mods.md` | não conferido | não conferido | nenhuma | Baú por jogador precisa respeitar as peças protegidas |
| Simply Swords, Curios, Backpacked, Patchouli | pesquisado | ver `MODS-0.9.0.md` | Backpacked: Framework | não conferido | nenhuma | Decisões da 0.9.0 sem mudança. O Bestiário ficou nativo |

## Para mudar um nível
- *Detectado*: a linha `[OHM] integrações:` ou `[OHM] imersão:` do log do criador.
- *Confirmado em partida*: relato do criador com a versão do mod, a do OHM e a data.
- Baixar qualquer arquivo pede autorização para aquele arquivo.
