# 037 · OHM 0.10.18 · Marreta Colossal e Foice Colossal

**Aprovada pelo criador.** Trabalhar sobre a [0.10.17 de Claude](https://github.com/govinhos/ohm-novo-cronicas/tree/adb0efb44cc6d5479bec9485f480b26241d7d1d2), preservando avanços locais. Consultar a orientação na main e trazer só os documentos necessários. O código da main está em outra versão.

[Prompt](Prompt-0.10.18.txt) · [Coreografia, Hitstop, Camera Impulse, Motion Trails e Impact Frames](Movimento-e-impacto.md) · [Relatório da 0.10.17](https://github.com/govinhos/ohm-novo-cronicas/blob/adb0efb44cc6d5479bec9485f480b26241d7d1d2/GPT/08-REVISOES/ESTADO-0.10.17.md)

## Avaliação que deve orientar esta versão

O criador gostou do rumo das habilidades. As articulações físicas e a automação do Blender foram os avanços técnicos mais importantes da 0.10.17. Os quatro recursos de lançamento e finalização das duas armas coincidem com as respectivas variantes. A maior parte das poses dos ataques básicos e intermediários continua vindo da coreografia anterior. O código comprova a integração dos recursos. A qualidade percebida ainda depende da partida.

**A prioridade agora é fazer essa infraestrutura aparecer a cada golpe.** O primeiro ataque, mesmo sem magia ou partículas, deve revelar o peso da Marreta ou o domínio de distância da Foice. Terminar as duas famílias antes de levar o processo às demais. Produzir poses novas, contato legível, recuperação fluida e áudio com personalidade. Manter as Manifestações, os tamanhos definitivos, a HUD da 035, os saves, a campanha e o modo anterior. Não trazer de volta versões menores nos pares Grande ou Colossal.

## Ordem de execução

1. Corrigir a sessão aérea e o ciclo de habilidades. Resolver custos, controle, minibosses e geração do piloto.
2. Fazer os golpes da Marreta e da Foice completos, do movimento ao impacto, seguindo [Movimento e impacto](Movimento-e-impacto.md). Partir da Arena com J ligado. Deixar claro o que já funciona na campanha.
3. Incluir recuperação corporal e reação de chefe sem mexer nas regras de postura ou na IA fora do escopo. Documentar a quebra defensiva do jogador como estudo futuro. Preservar a entrega das duas armas.

## P0 · Desconexão e encerramento da sessão

Risco de exceção herdado da 0.10.16, identificado por leitura em [Juggle.step e leave](https://github.com/govinhos/ohm-novo-cronicas/blob/adb0efb44cc6d5479bec9485f480b26241d7d1d2/src/main/java/com/ohm/combat/Juggle.java#L389-L403). Em RISE, antes do Shunpo, há lançador, mas parts pode estar vazia. Se o lançador desconectar ainda vivo, o ramo hasDisconnected pode acessar parts.get(0) sem sucessor. O lançador em espera também escapa de of(sp), que percorre apenas participantes.

- Separar dono em espera de participante confirmado. Se o dono sair e houver aliado válido, transferir uma vez, sem reiniciar relógio, saldo ou finalização. Se não houver ninguém e o dono for inválido, concluir a sessão e devolver a criatura ao mundo. Manter a espera normal quando o lançador continua válido. Resolver também a saída de quem iniciou o mergulho.
- J desligado, morte, arena reiniciada, desconexão, mudança de dimensão e cancelamento precisam alcançar RISE, AIR e FINISH. Limpar vínculos, filas, previsão, gravidade, IA, câmera e trava individual. Separar a proteção contra dano de queda de soft do bloqueio de poderes. Nunca retirar proteção só para devolver o controle da habilidade. Permitir desbloqueio imediato em cancelamento explícito, sem deixar a tecla antiga disparar. Em saída aérea normal, manter a regra de pouso da 036.
- Garantir finalização idempotente, inclusive se duas rotas de saída coincidirem. Não anular gravidade ou efeitos de outros mods. Sem acesso a listas vazias, alvo órfão ou impacto duplicado.

## P1 · Habilidades e reembolso

Em [Manifest.press e hush](https://github.com/govinhos/ohm-novo-cronicas/blob/adb0efb44cc6d5479bec9485f480b26241d7d1d2/src/main/java/com/ohm/combat/Manifest.java#L381-L426), pendK e pendCost sobrevivem à execução. Sample.waiting consulta uma fila genérica. [AethrFour.shut](https://github.com/govinhos/ohm-novo-cronicas/blob/adb0efb44cc6d5479bec9485f480b26241d7d1d2/src/main/java/com/ohm/combat/AethrFour.java#L145-L156) também usa essa fila para sons atrasados. Assim um som pendente pode ser confundido com uma conjuração por executar.

- Identificar a conjuração pela ação, jogador, Manifestação e habilidade. Guardar apenas o débito efetivo e a recarga daquela ativação. Fechar a pendência tanto na execução imediata quanto no callback, descarte ou cancelamento. Reembolsar uma única vez se a habilidade paga for cancelada antes do efeito. Nunca zerar a recarga de uma conjuração concluída ou mais recente, nem conceder reserva por uso grátis.
- Distinguir efeitos já lançados, sons, tarefas de animação e comandos futuros. Preservar efeitos legítimos em curso. Recusar novas ativações no servidor antes do gasto e no cliente antes da previsão, inclusive em Tudo livre, coop e para comandos em trânsito. Descartar teclas antigas até nova pressão. Conservar Shunpo, golpes, esquiva, troca C com saldo preservado e finalização.
- Rever o fechamento de canais da técnica, arco e magia. Impedir que uma soltura de tecla seja interpretada como novo disparo.

## P1 · Vigor e esquiva

[Vigor.dodgePrice](https://github.com/govinhos/ohm-novo-cronicas/blob/adb0efb44cc6d5479bec9485f480b26241d7d1d2/src/main/java/com/ohm/combat/Vigor.java#L81-L94) recusa pelo custo bruto antes do desconto. EpicFightServer.price no cliente usa só o traje. Suits.dodgeCost e OrunTrail.stride consomem vantagens ao consultar. Rever também Juggle.dodge e Aerial.dodge.

- Separar cotação sem efeitos colaterais e confirmação do gasto. Calcular o preço final antes de verificar saldo. Mesma regra para previsão, validação, HUD e cobrança. Servidor decide, cliente deve conhecer o desconto ou não antecipar uma negativa incorreta. Aplicar cada bônus de um uso somente na esquiva aceita e iniciada. Proteger contra consulta repetida do Epic Fight, débito adicional da compensação e consumo em animação recusada.
- Manter base 16. Com carga média, bônus Orun de 20% e 14 disponíveis, o preço é 12,8 e restam 1,2. Preservar Errante, carga, Tudo livre, custo aéreo aplicável e limites de Impulso.
- Conferir por leitura o caminho efetivo de regeneração do Epic Fight. Limitar a espera a 13 ticks ou 10 com o talento não garante sozinho que o contador avance. Caminhada em qualquer direção deve recuperar como repouso após a espera. Preservar as regras de sprint, guarda, quebra e suspensão. Não duplicar a fonte de vigor. Se a integração por reflexão falhar, registrar uma única vez e manter comportamento seguro.

## P1 · Hitstun, combo breaker e minibosses

- Em [Control](https://github.com/govinhos/ohm-novo-cronicas/blob/adb0efb44cc6d5479bec9485f480b26241d7d1d2/src/main/java/com/ohm/combat/Control.java#L62-L143), Links.chain da Marreta estima 158 ticks, mas o teto é 110. A soma inclui folga e arremate e não mede a duração real. Recalcular a janela de uma sequência legal com os tempos de contato efetivos e velocidade do clipe. Não elevar automaticamente o teto a 158. Proteger a primeira sequência contínua, sem permitir que uma sequência reiniciada, troca C, alvo alternado ou outro jogador prorrogue o limite.
- Por alvo, contar comandos aceitos uma vez. Subimpactos, efeitos, ataques periódicos e VFX não renovam a janela. Conservar aviso âmbar, som e passo defensivo seguro. Usar oito comandos terrestres como referência de quebra, sem cortar a cadeia prevista. Não acumular tempo no ar. Preservar os limites da 035 e fazer a transição para o chão sem nova prisão infinita.
- Separar a resistência de 20 ticks do histórico que pede 15 ticks de liberdade. A condição de resistência deve comparar o relógio do servidor com o prazo, sem depender da remoção do estado ou de a postura continuar aberta. Evitar disparar outra quebra no primeiro golpe após a proteção. Limpar o estado em morte, remoção e reinício.
- [Devorador](https://github.com/govinhos/ohm-novo-cronicas/blob/adb0efb44cc6d5479bec9485f480b26241d7d1d2/src/main/java/com/ohm/entity/Devorador.java#L49-L91) tem postura própria e o papel MINIBOSS não passa pela condição de Poised. Integrar o estado real à decisão de interrupção, à IA e à HUD. Usar a medida equivalente de postura quando existir, ou a abertura explícita da criatura se não houver escala contínua. Não inventar uma segunda barra. Proteger golpes anunciados e respeitar a abertura. Aplicar aviso de quebra também à barra superior de miniboss quando pertinente. Manter chefe real imune ao lançamento e ao controle comum.
- Reação física de chefe é visual. Fazer o Devorador absorver pancadas nas placas, pescoço, mandíbula e patas com amplitude menor nas preparações. Mostrar maior reação na abertura. Preservar sinais, alcance, alvo, relógio de ataque e colisão. Manter as juntas da Garça, Javali, Rastejante e Dorso. Na queda, comprimir e recuperar o apoio antes de voltar à guarda, sem dano duplo nem espera adicional de IA.

## P2 · Autoria e manutenção

O piloto da Marreta consta no índice, mas não em PASSADAS. O processo precisa conseguir recriar os quatro recursos anteriores e os novos a partir da fonte limpa. Reutilizar a curva específica do piloto, preservar a ligação ao gerador e evitar nova passada sobre a saída. Incluir os geradores corretos para os básicos terrestres. Não presumir que aereo.py os recria. Gerar em pasta intermediária e só promover resultados completos. Falha de Blender não deve substituir recursos vigentes por versões antigas. Regenerar Links com elos.py quando as fases mudarem. Nenhum Blender no JAR.

**Estudo para depois.** Propor em poucas linhas uma saída defensiva do jogador contra prisão contínua, com condição, custo, recarga e sinal. Não habilitar uma fuga gratuita nem criar tecla ou sistema extra nesta entrega.

## Disciplina de execução

Usar as skills por etapa. ohm-engenharia e ohm-combate para estado e custo, ohm-golpes e ohm-animacao-3d para clipes, ohm-arte, ohm-mods e ohm-otimizacao para apresentação e integração. Consultar apenas as seções aplicáveis. Preservar a regra de conforto e de ausência de tremor contínuo da skill de golpes. Atualizar somente lições reutilizáveis.

Sem subagentes, testes automáticos, validadores, --medir, benchmarks, Minecraft, servidor, capturas, renders ou simulações de teste. Manter ohm.autotest desligado. Geradores de recursos e Blender em segundo plano apenas para autoria. Buscas pontuais e diffs pequenos. Nada de imprimir matrizes completas, binários, MP4, logs ou histórico inteiro. No máximo uma compilação incremental final sem testes, até cinco minutos, sem repetir em caso de erro.

Publicar por bloco na branch do Claude. Se houver JAR e acesso à instalação local, fazer backup da 0.10.17 e instalar a 0.10.18. Distinguir claramente commit, compilação, instalação e validação em partida. Informar clipes de fato integrados por arma, valores finais, skills usadas e pendências. A avaliação visual cabe ao criador.
