# Mods da 0.6.1 — manifesto (doc GPT 006)

Os JARs de terceiros **não** vão no repositório (as licenças e a página oficial decidem a distribuição).
Baixe cada arquivo pela página indicada. Daqui do meu ambiente não consigo baixar arquivos do CurseForge,
então o SHA-256 fica para conferir aí, depois de baixar (`certutil -hashfile <arquivo> SHA256`), e anotar abaixo.

| Mod | Arquivo exato (NeoForge 1.21.1) | Página | Tamanho na página | ID interno presumido | Dependências na página |
| --- | --- | --- | --- | --- | --- |
| Falling Leaves 2.6.0 | `fallingleaves-1.21.1-2.6.0.jar` | [arquivo 9225531](https://www.curseforge.com/minecraft/mc-mods/falling-leaves-forge/files/9225531) | 150,2 KB | `fallingleaves` | nenhuma listada |
| Subtle Effects 1.15.1 | `SubtleEffects-neoforge-1.21.1-1.15.1.jar` | [arquivo 9150589](https://www.curseforge.com/minecraft/mc-mods/subtle-effects/files/9150589) | 3,3 MB | `subtle_effects` | nenhuma listada |
| Fusion 1.3.17 | `fusion-1.3.17-neoforge-mc1.21.1.jar` | [arquivo 10041117](https://www.curseforge.com/minecraft/mc-mods/fusion-connected-textures/files/10041117) | 927,6 KB | `fusion` | nenhuma listada |

SHA-256 conferido no PC (19/12/2026), arquivos baixados das páginas oficiais:

| Arquivo | SHA-256 |
| --- | --- |
| `fallingleaves-1.21.1-2.6.0.jar` | `BD61DEA7ABFBE756C9DAB53EC8BCD236E3F5DF2767AEAA57653E4B8E48FA8CE4` |
| `fusion-1.3.17-neoforge-mc1.21.1.jar` | `8038EC768A3695873D0FC1C1CF9CA008DBC5D9581A8D77B3A1CD708C767DC89A` |
| `SubtleEffects-neoforge-1.21.1-1.15.1.jar` | `C4FAF74FA63848B8CA3C48109499008B50E8519C63CDA3D0DFF4D1FCA176202D` |
| `fzzy_config-0.7.7+fix1+1.21+neoforge.jar` ([arquivo 9326327](https://www.curseforge.com/minecraft/mc-mods/fzzy-config/files/9326327)) | `414782ABA00502349DA192C1AFFCD4CBAF653119EC26605453F1B0690B3F8CC5` |
| `kotlinforforge-5.13.0-all.jar` ([arquivo 9641139](https://www.curseforge.com/minecraft/mc-mods/kotlin-for-forge/files/9641139)) | `1AA52C3E992D8EE4D1B9E9BDB0C62BF7AD03845195136D63F312ADE6F30809DE` |

**Dependência escondida:** o Subtle Effects exige o **Fzzy Config ≥ 0.7.7** (não aparece na página do CurseForge),
e o Fzzy Config exige o **Kotlin for Forge ≥ 5.3.0**. Sem os dois, o NeoForge para na tela de carregamento.
Se o jogo travar ao carregar, tire esses três arquivos: o resto continua funcionando.

## Três níveis, separados
1. **Detecção** — ao abrir o jogo, o log mostra `[OHM] imersão: ...` com `true/false` para cada mod.
   Se algum aparecer `false` estando na pasta `mods`, o ID interno é outro: me mande a linha.
2. **Integração** — o que o OHM faz com cada um (código escrito na 0.6.1):
   - **Falling Leaves**: cuida da queda esparsa de folhas em qualquer copa (inclusive as copas de cobre).
     Com ele instalado, as folhas de ambiente do OHM se desligam (`ForestAmbience`), para haver uma só fonte.
     A **folha narrativa** (a que solta da roda no clarão da onda) continua sendo do OHM, sempre.
     Configuração sugerida para a mata ficar esparsa: taxa de folhas baixa (cerca de metade do padrão) e
     sem folhas em blocos que não sejam folhagem. O nome exato do arquivo de configuração aparece em
     `config/` na primeira vez que o mod abrir; ainda não vi esse arquivo, então não inventei o nome.
   - **Subtle Effects**: poeira dos passos onde o mod suportar. O OHM não tem poeira de passos própria,
     então não há sobreposição a desligar.
   - **Fusion**: pacote opcional **"OHM + Fusion (inscrições da Agulha)"**, embutido no JAR do OHM e só
     oferecido quando o Fusion está carregado. Ele troca o modelo da pedra entalhada da Agulha por uma
     textura conectada (layout horizontal): o sulco e os glifos correm contínuos de uma pedra para a vizinha.
     Fica desligado por padrão: ligue em Opções → Pacotes de recursos. Sem o Fusion o bloco é o de sempre.
3. **Verificação em partida** — nada disso foi visto rodando (não abri o jogo, como pedido).
   Exemplo visível de cada um para você conferir:
   - Falling Leaves: na mata entre o destroço e a curva, folhas caindo das copas de cobre, poucas.
   - Subtle Effects: poeira saindo das botas ao correr na estrada de cascalho.
   - Fusion: com o pacote ligado, as faixas entalhadas do fuste da Agulha (a cada 7 blocos de altura)
     viram uma linha contínua de um lado ao outro da coluna 3×3.

## Perfil de desenvolvimento
Pasta de jogo: `C:\Users\w-jr2\OHM-Claude-Campanha\mods`. Coloque o JAR do OHM e os três acima.
O prólogo continua funcionando sem nenhum deles.

## GeckoLib (avaliação pedida pelo doc 006)
O Devorador hoje é um modelo próprio articulado em Java (seis patas, garganta com três placas, discos
sensoriais), com 14 animações escritas à mão e ligadas ao relógio da entidade. Migrar para GeckoLib
daria edição visual no Blockbench e interpolação por keyframes, mas exige refazer modelo e animações e
adiciona uma dependência obrigatória. Recomendação: manter o modelo próprio no prólogo e reavaliar
GeckoLib quando houver uma segunda criatura grande.
