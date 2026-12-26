# 033 · OHM 0.10.14 · Aethr e Nhar na Arena

Direção aprovada. A referência é o combate das versões 0.10.11 a 0.10.13, incluindo a fluidez dos golpes, as cargas e a simplicidade do Orun. [Prompt para Claude](Prompt-0.10.14.txt).

## Escopo

Continuar na branch de desenvolvimento da 0.10.13. Consultar a orientação na main sem substituir trabalho local. Só na Arena do criador, com o novo combate ligado por J. Manter Orun funcionando, preservar Tudo livre e os perfis do Photon. Com J desligado restaurar as técnicas anteriores. Campanha, saves, IDs e pontos de Elar ficam intactos. Não reintroduzir versões menores de armas que têm variante Grande ou Colossal.

Aproveitar Lab.sample, OrunFour, Manifest.Kit, Sample.body/later e as cenas Photon da 032. Criar um conjunto por Manifestação. Usar os atalhos configuráveis de Orun, com 1 a 4 para ações diretas e Página + 1 para a suprema. Sem coleta, fusões ou páginas intermediárias. HUD e ficha devem refletir o modo ativo, com ícone próprio, nome, verbo de ação, custo, recarga e tecla real. Corrigir o ícone da suprema de Orun. Não estender a reformulação inteira da árvore a esta entrega.

## Aethr · Escolher onde e quando o inimigo será atingido

| Tecla | Ação | Corpo, resultado e som |
|---|---|---|
| 1 | Ruptura Espacial | O ombro abre uma fenda oblíqua. Cruzar uma distância curta até o último ponto seguro e deixar um corte que fecha atrás do viajante com um estalo. Limitar a um acerto por alvo. |
| 2 | Singularidade | A mão fecha um núcleo de luz. Fragmentos espiralam para dentro e inimigos leves convergem para o ponto escolhido. Um grave crescente cessa quando a esfera colapsa. |
| 3 | Intervalo | Abrir a palma. Suspender brevemente movimentos e projéteis hostis próximos no volume marcado. Abafar o som local e devolver o movimento com um clique. Preservar direção e autoria. Sem pausa global ou efeito em aliados. |
| 4 | Inversão | Erguer o braço e puxá-lo de volta. Alvos leves sobem e atingem o chão em um pulso vertical. Respeitar teto, terreno e limites de queda. Evitar dano de queda duplicado. |
| Página + 1 | Queda do Firmamento | Reutilizar a cena do céu da 0.10.11. Comprimir o espaço acima da área marcada e fazer a coluna tocar o solo no instante do dano. Preservar câmera opcional, conforto e a possibilidade de interrupção durante o preparo. |

Silhueta marfim, planos deslocados, poeira suspensa e contraste entre silêncio e impacto. Singularidade reúne. Intervalo compra tempo. Inversão abre uma oportunidade. Chefes recebem pressão de postura limitada em vez de deslocamento forçado ou paralisação contínua. Evitar contornar os avisos de ataques obrigatórios.

## Nhar · Transformar o corpo para mudar a maneira de lutar

| Tecla | Ação | Corpo, resultado e som |
|---|---|---|
| 1 | Garras do Abismo | Transformar os antebraços e executar cortes alternados com avanço curto. Garras surgem antes do primeiro contato e deixam riscos de osso e ameixa. Som seco por contato. |
| 2 | Ossatura Profana | Braços extras se abrem em sequência. Acompanhar ataques confirmados com um golpe secundário limitado por intervalo. Não disparar a partir do próprio eco. Reutilizar peças articuladas de Nhar. |
| 3 | Carapaça Viva | Placas se fecham das costelas aos ombros. Absorver dano comum dentro de um limite e quebrar as placas de forma visível. Preservar o desafio do aparo e da esquiva obrigatórios. |
| 4 | Procissão dos Mortos | Invocar por tempo limitado ecos de inimigos comuns derrotados na Arena. Usar uma silhueta de treino quando não houver histórico. Limitar invocações, excluir chefes, aliados, saque, XP e novas cadeias de invocação. |
| Página + 1 | Forma Primordial | Mudar postura, volume, silhueta e ataques básicos temporariamente. Dar sequência própria de garra, golpe cruzado e esmagamento, com final claro. Conservar arma e armadura originais. Indicar duração restante e restaurar controles e aparência ao terminar. |

Nhar precisa ser reconhecível pela anatomia com partículas reduzidas. Usar gestos de escápula, cotovelo, punho e dedos, com sons de articulação e placas. Compatibilizar com traços raciais e proporções. Evitar que a mão ou a arma escondam o alvo.

## Regras de produção

- Usar ohm-golpes e ohm-animacao-3d para encadear quadril, tronco, mãos e cabeça. Cada habilidade precisa de preparação, contato e saída distintos. Compatibilizar com as armas da Arena sem gerar uma cópia de cada gesto para cada arma. Documentar exceções de montaria, arco e salto.
- Usar ohm-combate e ohm-engenharia para validar alvos, estados e custos no servidor. Interrupção antes do impacto cancela eventos pendentes. Limpar modificadores, invocações, câmera e efeitos ao morrer, trocar de modo ou Manifestação, sair e reiniciar a Arena. Restaurar projéteis suspensos sem duplicá-los. Não herdar arremate carregado de outra arma.
- Usar ohm-arte, ohm-mods e ohm-otimizacao para VFX e SFX próprios. Sincronizar gesto, som, luz e contato. O padrão já precisa ser expressivo. Manter alertas inimigos legíveis e o diagnóstico do Photon. Limitar partículas, luzes e ecos simultâneos. Sem editor manual.
- Economia de tokens. Consultar só as skills de cada etapa e símbolos relevantes. Sem subagentes, históricos extensos ou regeneração de acervo. Gerar apenas os recursos necessários. Não rodar testes automáticos, --medir, validadores automáticos, Minecraft, servidor, editor, simulações, renders, capturas ou benchmarks. No máximo uma compilação incremental final sem testes. Se houver bloqueio, registrar sem repetir tentativas.
- Entregar commits por bloco e resumo curto com JAR se gerado, comandos, skills usadas e pendências. Avaliação visual, sonora e de balanceamento pelo criador. Não declarar validação em jogo.

## Próximas etapas · contexto, sem executar agora

0.10.15 leva o método às colossais, punhos e armas físicas restantes. 0.10.16 cobre arco, cajado, grimório e lanterna. 0.10.17 trata das árvores e interface. 0.10.18 revisa equilíbrio, inimigos e chefes. A passagem à campanha e a expansão após Havenfall ficam para a 0.11.0 após aprovação do criador.
