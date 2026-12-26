# Estado: 0.10.14 · Aethr e Nhar com uma tecla por habilidade (26/12/2026)

Revisado só por leitura. Nada foi visto nem ouvido em jogo; nenhum teste ou validador foi executado, por pedido do criador. A campanha não mudou.

**Decidido pelo criador:** o estilo da 0.10.13 é o padrão artístico e mecânico das próximas versões. Aethr e Nhar seguem o molde do Orun novo. Só na Arena, com J ligado; desligado, volta tudo o que existia.

| Tecla | Aethr | Nhar |
|---|---|---|
| 1 | Ruptura Espacial: atravessa por uma fenda; de novo, volta por ela | Garras do Abismo: três rasgos; as garras seguem os golpes |
| 2 | Singularidade: atrai em dois apertos e desaba | Ossatura Profana: quatro braços repetem os golpes certeiros |
| 3 | Intervalo: bolha que segura os golpes e solta todos juntos | Carapaça Viva: guarda parte do dano e estoura em volta |
| 4 | Inversão: os inimigos sobem e o teto cai | Procissão dos Mortos: cinco mortos marcham e batem juntos |
| Página + 1 | Queda do Firmamento | Forma Primordial: corpo, postura e quatro golpes de fera |

- **Armas:** estilo novo em todas as de corpo a corpo, inclusive Farol, Punhos, colossais e treino.
- **G:** gesto, cena e som novos; dano, custo e tempo iguais aos de antes.
- **Onde:** regras em `combat/Four`, `AethrFour` e `NharFour`; cenas em `client/vfx/AethrScenes`, `NharScenes` e `ArtScenes`; gestos em `tools/anim/vias.py`, `estilo_peso.py` e `tecnicas.py`; corpo em `tools/bb/cria01014.py`.
- **Reutilizar:** receitas em `ohm-golpes`.

**Limites:** arco, cajado, grimório e sino usam outro sistema de ataque e seguem com os golpes e o G de antes. Sem o Photon, o desenho é simples. Danos e tempos são hipóteses. A suprema não dá invulnerabilidade.

**A observar:** se a volta pela fenda é natural; se o Intervalo deixa claro que os golpes estão guardados; se os braços e a Forma Primordial tapam o inimigo; se as garras encaixam nas mãos; se o G das armas pesadas acerta no momento do som.
