# Estado: 0.10.5 (24/12/2026)

Cumpre o prompt 027. Só revisado por leitura; nada foi visto em jogo.

- **Arena** (`client/yard/YardScreen`, `yard/Lab`): página inicial com Nenhuma, Aethr, Orun e Nhar, "Experimentar", quatro linhas de atalho, treino livre ou simulação e controles independentes de mana, vigor, reserva e recarga. "O que cada uma faz" abre a ficha com texto, desenho e números por arma.
- **Pontos ilimitados:** a Arena usa uma cópia temporária da maestria. Um clique põe ou tira, com requisitos e ramos resolvidos; Limpar tudo, Copiar campanha, conjuntos A e B em memória. Só `Progress.saved` grava.
- **Manifestações** (`combat/Manifest`, um `Kit` por poder; golpes na tabela `combat/Powers`, 72 combinações): Aethr refeito, Orun e Nhar novos. Reserva própria de 60, volta de 4 por segundo após 2 s. Dano secundário não ativa outro poder, maestria nem recompensa de aparo.
- **Pátio das Duas Fontes:** canal, barro e dois braseiros. Fonte de verdade acende um sinal em volta.
- **Recursos, só na Arena:** Modelo A (mana para feitiço, reserva própria) e Modelo B (cajado e grimório pagam vigor: 4, 7, 20 e 18; a barra de mana mostra a reserva). O Foco segue a regra vigente. O relatório compara lançamentos, recusas e tempo sem vigor para esquivar.
- **Correções 027:** proteção do alvo só cede ao contato novo do jogador (`Contacts`); o retorno do Aethr confere a chegada e mantém a âncora se a rota estiver fechada; recargas sobrevivem a trocar ou limpar o poder; arco, antebraços e corda inclinam em sete alturas; as três colossais têm descanso próprio; `Diagram` lê os números do combate (`combat/Numbers`, `Gestures.times`).
- **Sons:** dez novos para os poderes. Nenhum `magia_*` mudou.

**Limites conhecidos:** a Décima Batida colossal descansa atravessada nos dois ombros; a Costela e a Lua, no direito. Andar e correr com elas ainda usam as poses do Epic Fight. Salas da Arena montadas antes desta versão não ganharam água nem fogo: só o Pátio das Duas Fontes. O tempo dos golpes comuns de espada, lança e arco no diagrama é aproximado.

**Decisão do criador:** Modelo A ou B; números de custo, dano e recarga dos poderes.

**Fora desta versão:** tudo o que está em Horizonte.md. A 0.10.6 não foi iniciada.

**Skills:** ohm-engenharia, ohm-combate, ohm-animacao-3d. **Pranchas do Artbook III:** 02, 04, 05, 08, 09 e 10.
