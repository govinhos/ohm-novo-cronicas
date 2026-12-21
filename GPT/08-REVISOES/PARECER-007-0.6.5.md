# Parecer 007 · OHM 0.6.5

**A abertura de Novo Jogo está bloqueada.** Parecer aprovado pelo criador para a [correção 0.6.5.1](../09-DECISOES-APROVADAS/012-PROMPT-0.6.5.1.md). Base da análise — [commit c71f162](https://github.com/govinhos/ohm-novo-cronicas/commit/c71f1628b084bdf9baa2f387ea5c8783f06c5c0b), registro da partida do criador e leitura das interfaces do Epic Fight 21.17.3.1. GPT não abriu o jogo nem executou testes.

## P0 · O cliente encerra ao desenhar a carruagem

Na tentativa de 21/12/2026, o servidor recebeu o início da jornada às 05:28:17. Às 05:28:23,226 concluiu 843.106 blocos em 5.977 ms no traçado 8. Às 05:28:23,658 ocorreu a exceção na thread de renderização. O servidor interno começou a encerrar em seguida. O custo de geração explica uma espera inicial. O registro identifica a falha fatal no desenho das rédeas e não mostra esgotamento de memória como causa.

Trecho técnico mínimo, em ordem da falha até o chamador

```text
java.lang.IllegalStateException: Not building!
BufferBuilder.ensureBuilding → beginVertex → addVertex
WorldFx.vert:352 ← quad:345 ← ribbon:337 ← rein:316 ← wagon:292 ← render:97
```

**Hipótese principal.** Em [WorldFx.wagon](https://github.com/govinhos/ohm-novo-cronicas/blob/c71f1628b084bdf9baa2f387ea5c8783f06c5c0b/src/main/java/com/ohm/client/render/WorldFx.java#L227-L303), o consumidor de vértices da carruagem é obtido na linha 227. A linha 283 chama [seated](https://github.com/govinhos/ohm-novo-cronicas/blob/c71f1628b084bdf9baa2f387ea5c8783f06c5c0b/src/main/java/com/ohm/client/render/WorldFx.java#L189-L208), que desenha entidades usando o mesmo provedor de buffers. A troca de tipo de renderização pode encerrar o lote anterior. A linha 292 volta a escrever no consumidor antigo. A pilha confirma que o buffer já não estava em construção. A operação exata que encerrou o lote ainda precisa de confirmação.

## Outros achados

- **Traçado.** [Journey](https://github.com/govinhos/ohm-novo-cronicas/blob/c71f1628b084bdf9baa2f387ea5c8783f06c5c0b/src/main/java/com/ohm/campaign/Journey.java#L202) envia `layout:8` por Cine e [Cinema.play](https://github.com/govinhos/ohm-novo-cronicas/blob/c71f1628b084bdf9baa2f387ea5c8783f06c5c0b/src/main/java/com/ohm/client/cinema/Cinema.java#L252-L274) o trata como cena desconhecida. O aviso também ocorreu com o traçado 7. Há risco de desencontro entre câmera e mundo antigo. É uma falha separada do crash.
- **Epic Fight.** [EpicFightServer](https://github.com/govinhos/ohm-novo-cronicas/blob/c71f1628b084bdf9baa2f387ea5c8783f06c5c0b/src/main/java/com/ohm/compat/EpicFightServer.java#L38-L99) agora consulta o slot correto. [Tutorial](https://github.com/govinhos/ohm-novo-cronicas/blob/c71f1628b084bdf9baa2f387ea5c8783f06c5c0b/src/main/java/com/ohm/campaign/Tutorial.java#L60-L74) ainda ensina rolamento tanto para ROLL quanto para OTHER. A detecção de esquiva durante o gole depende do nome da classe de animação. Na configuração registrada, poção e troca de modo ainda usavam R. A migração automática existe, mas sua conclusão não foi confirmada. O aviso sobre a espada de madeira e os erros de conexão online não aparecem na pilha fatal.
- **HUD e ficha.** [OhmHud](https://github.com/govinhos/ohm-novo-cronicas/blob/c71f1628b084bdf9baa2f387ea5c8783f06c5c0b/src/main/java/com/ohm/client/hud/OhmHud.java#L195-L209) desenha três frascos, contagem e tecla atual. [FichaScreen](https://github.com/govinhos/ohm-novo-cronicas/blob/c71f1628b084bdf9baa2f387ea5c8783f06c5c0b/src/main/java/com/ohm/client/ficha/FichaScreen.java#L35-L105) ganhou Jornada e Teclas. Há painel de equipamento, mas não uma aba exclusiva. A largura mínima somada às abas pode ultrapassar a área útil em escala de interface alta.
- **Arte e combate.** O código alterou as poses dos cinco ataques, a transição de fase, a carruagem com passageiros reais e o cometa. A partida terminou antes de permitir uma avaliação visual. Claude registrou uso das nove skills, reabertura de Devorador e Luta e reaproveitamento de Gestos e Caravana, sem novas capturas. Ascended Arts, a jian e o gesto completo de Tess continuam pendentes.
