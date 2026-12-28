# Efeitos bonitos e leves

## De onde vem o peso
- O custo de um efeito transparente é **camadas vezes área de tela** ([Unreal](https://docs.unrealengine.com/4.27/RenderingAndGraphics/ParticleSystems/Optimization)). A quantidade de partículas quase não importa; o tamanho delas na tela, sim. Dobrar largura e altura de uma folha quadruplica a área.
- [Num caso real](https://www.pocketgamer.biz/vfx-optimisation-in-midcore-games-commonly-overlooked-techniques-and-advanced-methods/), um impacto caiu de 30 partículas para 2 pintando a onda e o clarão na textura; uma fumaça foi de 200 para 50 com peças maiores e poucas faíscas.
- Luz do Photon: [pesa a área iluminada, não o número](https://low-drag-mc.github.io/LowDragMC-Doc/en/photon2/dynamic-lights/). Oito luzes custaram cerca de 0,5 ms numa RTX 4080 Super a 1080p, medida do autor. Na GTX 1650 será bem mais; não há medida.
- [Instanciar só compensa com muitas peças iguais](https://low-drag-mc.github.io/LowDragMC-Doc/en/photon2/shaders-and-gpu/vertex-formats-and-instancing.html): material, malha ou camada diferente quebra o lote.

## Receita de um golpe grande (proposta)
1. **Um corpo sólido** (pedra, gelo, metal): malha opaca, sem mistura. É o que dá peso e quase não custa.
2. **Uma forma clara** que diz a direção: arco, anel ou coluna. Uma folha, no máximo duas.
3. **Um clarão curto**, de 3 a 5 ticks, com luz de alcance pequeno.
4. **Poucos restos**: 8 a 15 lascas, e poeira pintada na textura.
5. **O chão responde**: marca, rachadura ou bloco que salta.
6. **Silêncio depois.** Efeito que não some rouba a leitura do próximo.

Parece feio quando: tudo é branco e somado; a borda da folha aparece; o efeito nasce inteiro de uma vez; nada toca o chão; ele cobre o corpo do chefe. Confira esses cinco antes de acrescentar camada.

## Técnicas que os mods usam
| Técnica | Quem | Como | No OHM |
|---|---|---|---|
| Céu e névoa tingidos | Cataclysm tem uma entidade de cor de céu com raio, duração e saída suave | Só cor, custo quase zero | `BossStage.sky` e `haze` já existem: usar por elemento e por fase |
| Hora do céu | Night Lich muda a hora só no computador de quem vê | Nada vai ao servidor | Mesmo princípio de `CityLight` |
| Tremor | Cataclysm: força cai com o quadrado da distância e do tempo. Golpe comum 0,1; investida 0,25 a 0,3 | Soma de fontes na câmera | Guardar a força alta só para o golpe maior |
| Bloco que salta | Cataclysm cria uma entidade por bloco | Pesa na rede com muitos blocos | Evitar; use `client/vfx/Soil` |
| Espinhos do chão | Void Blossom manda **um** pacote com as posições e o cliente desenha por 10 ticks | Barato e sincronizado | Modelo para qualquer golpe de área |
| Efeito preso ao osso | [Photon & EpicFight](https://modrinth.com/mod/photon-epicfight), só para 1.20.1 | Segue a junta da animação | `Blades` já faz com a lâmina; falta a mão e a boca dos chefes |
| Efeito de tela | [Photon](https://low-drag-mc.github.io/LowDragMC-Doc/en/photon2/post-processing/built-in-effects-blending-and-masks.html): vinheta, tinta, borrão radial, separação de cor, distorção | Só roda no quadro em que é pedido | Proposta: 4 a 6 ticks no aparo perfeito, na virada de fase e na suprema |
| Névoa com volume | [Photon](https://low-drag-mc.github.io/LowDragMC-Doc/en/photon2/java-api/dynamic-lights-api.html), `FogVolume`, até 32 por quadro | Custa por amostra | Só no perfil cinematográfico, uma por arena |

O OHM usa hoje a malha própria, `PhotonLights.flash` e a distorção. Efeito de tela e `FogVolume` não estão em uso.

## Limites para a GTX 1650 (proposta, a confirmar em jogo)
| | Reduzido | Padrão | Cinematográfico |
|---|---|---|---|
| Folhas grandes ao mesmo tempo, perto | 2 | 4 | 7 |
| Luzes curtas por golpe | 0 | 1 | 3 |
| Luz com sombra | não | não | 1 |
| Efeito de tela | não | 1, até 6 ticks | 1, até 10 ticks |
| Névoa com volume | não | não | 1 |

Aviso de área e prazo é igual nos três. Comece pelo padrão e só suba depois que o criador disser que está fluido.

## Pedidos dele já anotados que entram aqui
- **Aura branca da carga:** trocar a casca clara em volta do corpo por luz curta na arma e poeira subindo do chão. Casca branca somada denuncia a malha.
- **Arma na frente da câmera:** é enquadramento, não efeito. A câmera confere o lado livre antes do corte, ou a arma some enquanto cruza a lente.
- **Transformação do Nhar:** corpo escurece, a forma nova cresce do peito para as mãos, e só no fim vem o estouro. Hoje falta o meio.
