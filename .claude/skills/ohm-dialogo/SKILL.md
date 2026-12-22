---
name: ohm-dialogo
description: Implementar conversas, retratos, voz pixelada e bloqueio de entrada em OHM.
---

Siga a interação do clique até Talk.begin, Subtitles.talk e Cinema.talkShot. Consulte Voices se mudar o ritmo. Diferencie o parceiro da sessão de quem fala em cada linha.

- Ao andar e interagir juntos, suspenda o avanço na tentativa válida, inclusive enquanto aguarda confirmação. Preserve gravidade. Libere a entrada se o servidor recusar ou não responder. Durante a sessão ignore outro alvo e a repetição da tecla.
- Vincule câmera, retrato, nome e voz à mesma identidade. Na resposta do jogador use sua aparência. Troque o ombro quando o corpo encobrir o rosto. Bipes acompanham a digitação.
- Primeiro toque revela a linha, o próximo avança. Só entregue a próxima cena após a confirmação final e a retirada do balão. Fechamento, morte ou troca de mundo limpam a sessão. Uma tecla mantida não reinicia a caminhada.
- Para outro NPC, troque dados da conversa e enquadramento. Centralize correções de entrada para que todos se beneficiem.

## Lição 0.7.1: conversa × guarda no mesmo botão
- Intercepte o botão em `InputEvent.MouseButton.Pre` só com NPC elegível (vivo, visível, perto, sob a mira) e mande um pedido com identificador; o servidor sempre responde e a recusa solta o jogador. Nunca duas esperas, nunca chamada vanilla + pacote paralelo, e a espera não troca o modo do Epic Fight.

## Lição 0.7.2: gesto antes da fala
- Se a resposta comenta uma ação (pano na roda, madeira erguida), a ação acontece antes dela. Conversa pós-cena só com o controle devolvido, em falas soltas.

## Regra permanente: fala que orienta (0.9.1)
- Sintoma: diálogos vagos, sem dizer para onde ir. Regra: quem dá a tarefa diz quem procurar, onde fica com um ponto de referência e por quê, em frases curtas. Metáfora no máximo uma por conversa, nunca no lugar da instrução.
- Antes de uma prova, diga o que vence, o que perde e quanto dura, e pergunte. Ofereça voltar depois.
- Use `{mapa}`, `{apoio}` e os outros marcadores de tecla; nunca escreva a letra.
