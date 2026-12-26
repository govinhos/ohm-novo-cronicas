# Estado da 0.10.19-claude

Orientação [038](../09-DECISOES-APROVADAS/038/README.md). Ramo `claude/project-thread-nyyztc`. Tudo revisado só por leitura e conta: nada foi visto ou ouvido em jogo.

## Causas e correções
- **Foice fora da mão**: a haste do projeto está em x = 13, e a exibição contava com x = 8. Eram 5 pixels de desvio e mais 10 graus de inclinação. Agora a haste passa pela mão, em primeira e terceira pessoa. A Marreta perdeu a mesma inclinação.
- **Golpe no vento**: o Epic Fight prende a direção do corpo quando o golpe começa, e o OHM continuava girando o jogador em volta do alvo. Agora o corpo aponta para o alvo durante todo golpe aéreo, e a troca de flanco espera o contato.
- **Alcance da Foice**: a caixa cobria a haste. Agora cobre a lâmina curva, também no chão. O jogador fica mais perto do alvo no ar (Foice 1,9 para 1,55 bloco; Marreta 1,5 para 1,4).
- **Confirmação do contato**: 1 tick depois de a janela abrir, em vez de 4. A mesma passagem não fere duas vezes.
- **Salto livre**: o golpe procura o inimigo que também está no ar, até 4,5 blocos à frente.
- **Impacto com autor**: parada, lente e quadro só para quem bateu. O som é contado por jogador.
- **Miniboss** só é lançado com `yields()` e sem guarda.
- **Quebra de combo** no oitavo golpe. O ar conta até seis e avisa; o aviso repete no primeiro golpe do chão.
- **Queda sem chão** termina em queda comum, sem pouso, dano ou poeira.
- **Lugar do contato** pela cabeça da Marreta e pelo fio da Foice (`WeaponMarks.meet`).
- **Matéria** em `creature/Matter`, com lascas, faíscas e dois sons novos (`toque9_pedra`, `toque9_metal`).

## Sem mudança
Nenhum clipe foi refeito no Blender. Parada, impulso da lente e quadro mantêm os números da 0.10.18.

## Observar na partida
- As duas mãos na haste da Foice, parado, andando, em primeira pessoa e no ar.
- Os cinco golpes aéreos da Foice acertando com a lâmina, e se a câmera acompanha sem incomodar.
- Se a Foice no chão ficou com alcance demais.
- A queda final batendo no alvo, e o aviso da quebra de combo ao voltar do ar.

## Entrega
Compilou na primeira tentativa, sem testes. SHA-256 `dbad07b910d53bc05b1c70e015dede7c919fd0dbf229d35b73bcefb1bbfb220e`.

## Pendência conhecida
O Quebra-Rodas responde como metal ao golpe, mas o casco dele é de pedra. É uma linha em `creature/Matter`, percebida depois da única compilação; entra na próxima.

Instalada em 26/12/2026, SHA conferido. A 0.10.18 ficou em `versoes` como `ohm-0.10.18-claude.instalada.jar`.
