# 005 — Claude, conclua o prólogo de OHM

**NÃO RODE TESTES AUTOMÁTICOS.** Não abra cliente, servidor ou renderizador. Sem AutoTest, GameTest, JUnit, capturas ou ciclos de tentativa. Não execute `test`, `check` ou `build`. Mantenha `ohm.autotest` desativado. Faça leitura estática focada. Para gerar o JAR, no máximo uma compilação incremental com empacotamento sem testes, como `gradlew jar -x test` se essa tarefa continuar isolada. Limite a validação a cinco minutos. Registre qualquer bloqueio em uma frase e prossiga com as partes independentes. O criador avalia em partida.

O criador aprovou o [parecer da 0.5.2](../08-REVISOES/PARECER-004-0.5.2.md) e o [caderno de direção](../03-DIRECAO-ARTISTICA/005-A-BATIDA-QUE-CHEGA-ANTES.md). Trabalhe a partir de `7769328`, preservando alterações posteriores e saves. Leia só as seções necessárias. Você conduz toda a implementação. Concentre esta entrega em Q00.

## 1. Tess e continuidade

- Use distância real para abrir, retomar e cancelar conversas. Uma sessão por jogador. Preserve avanço manual, voz durante a revelação e câmera do interlocutor. Evite avisos falados concorrentes.
- Na confirmação de “Agora bateu primeiro”, reserve a transição até devolver o controle. Ninguém pode abrir outra conversa nesse intervalo. Dispare uma única entrada do chefe.
- Guarde a vitória do grupo e a entrega individual do Núcleo, inclusive para ausentes. Se Tess estiver longe, mantenha a fala pendente até a confirmação. Permita retomada no portão sem duplicar o item.

## 2. Carruagem e queda

- Preserve os 12 s até o editor. Mostre a folha de cobre prendendo na ferragem, o risco frio na fresta, o condutor segurando as rédeas, a lona aberta e os passageiros sentados. Faça a passagem para o interior pela mesma presilha.
- Só depois da confirmação de “O poço estava seco”, conte cerca de 8 s até o choque. Use um relógio comum para câmera, silêncio, estrelas, sinal, Agulha e onda. Os animais reagem antes. A vegetação dobra conforme a frente passa. A roda só levanta e a folha se solta quando o impacto chega. Dê cerca de 0,65 s para o giro e preserve um único destroço.
- Mantenha terceira pessoa fluida, F5 protegido nas cenas e restauração da perspectiva. Preserve pistas visuais sem shaders ou mods externos.

## 3. Estrada, combate e Havenfall

- Garanta o primeiro contato com Tessa e uma espada por jogador. Distingua socorrer, marcar a roda e seguir. Salve a escolha do grupo e reflita o resultado na patrulha e, futuramente, na chamada de Serah.
- Meça o caminho pela trilha. Pistas aos 25 e 50 blocos, bloqueio aos 75–90 e mais 15–22 até Tess. Libere o segundo Sílex só após a morte do primeiro. Exija duas derrotas.
- Preserve os oito segundos de entrada do Devorador. Fixe os ganchos na pedra durante a tração. Destaque o peso dos seis apoios, a argila nas juntas, os discos vibrando e a garganta âmbar. Um único rugido de apresentação. Garra, investida, pulso. Limite as tentativas de recuo. A placa caída permanece no chão mesmo após cura. Reinicie o estado ao recomeçar a luta. Garanta vitória com a espada e movimento comum.
- Mire 14 s em Havenfall, fora a leitura livre. Portão, consequência da escolha, forja, corrente e balde com eco normal, grilos, subida ao céu estrelado e só então título único. Reserve o poço que se antecipa para Merrow, Q03.

## 4. Mods e entrega

Documente as dependências de Better Clouds, inclusive YetAnotherConfigLib. Confirme identificadores e evite grama duplicada. Priorize **Fusion** em pacote visual opcional para o friso da Agulha e musgo de Havenfall. Mantenha os demais candidatos do caderno como referências futuras. Nenhum deles é requisito para concluir Q00.

Publique as mudanças, documentação, recursos e JAR se gerado. Informe brevemente o SHA, o que implementou, pendências e o que depende da partida do criador. Diferencie integração escrita de resultado visto no jogo.
