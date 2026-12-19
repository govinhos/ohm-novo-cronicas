---
name: ohm-otimizacao
description: Reduzir custo de efeitos, renderização e memória de OHM preservando informações de jogo.
---

Consulte client/Graphics e o chamador do efeito. Separe trabalho por quadro, por tick e por evento. Localize multiplicadores como entidades visíveis, partes do modelo, partículas por emissor e duração.

- Com partículas decorativas em zero, preserve o aviso de golpe, o limite de cobertura, a folha narrativa e a direção da onda. Reduza primeiro poeira, lascas pequenas e névoa distante. Reutilize os níveis de qualidade existentes.
- Evite buscas no mundo inteiro, leitura de arquivos e reconstrução de geometria estática por quadro. Descarte cedo efeitos fora do alcance visual. Para a estrela distante, componha o horizonte sem forçar carga de chunks.
- Limite a vida dos efeitos. Remova referências à cena, sons e emissões ao trocar de mundo, morrer ou pular um plano. Confira se outro mod já produz o mesmo efeito.
- Relate o custo removido e o que depende de observação em partida. Só atribua ganho de FPS ou memória quando houver medição comparável fornecida pelo criador.
