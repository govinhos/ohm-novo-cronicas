# Estado: 0.10.12 · O novo estilo em cinco armas (25/12/2026)

O criador jogou a 0.10.11, gostou dos golpes e dos efeitos e pediu: carga com cena própria, o estilo nas outras armas, mais efeitos e animações quanto mais rara a arma, e o método guardado em skill. Compilou na única tentativa; revisado só por leitura e pela conta de `--medir`, nada foi visto nem ouvido em jogo. A campanha não mudou.

**Onde.** Arena do criador, J troca com a versão atual.

- **Armas:** Espada de Viagem, Lança da Patrulha e Dentes do Vau (incomuns), Fio da Vigília (rara), Horizonte Partido (épica). 43 clipes novos em `tools/anim/estilo.py`; 20 são a sequência antiga refeita com o corpo em cadeia, 23 são novos.
- **Raridade:** incomum tem quatro golpes; rara ganha ecos e o arremate (atacar de novo depois da carga cheia); épica ganha quinto golpe, arremate duplo e mais camadas em corte, carga e contato.
- **Golpe segurado** (`client/vfx/Charges`): a arma acende e bebe luz do chão, pulsa ao encher e solta poeira, aro e faíscas; a lente fecha e abre com o corte.
- **Skill:** `.claude/skills/ohm-golpes`.

**Reutilizar:** `Sample.STYLES` (uma linha por arma), `estilo.refaz` e `estilo.carga`, `Sample.rank`, `Charges.Edge`.

**Decidido pelo criador:** Orun com uma tecla por elemento (1 fogo, 2 água, 3 terra, 4 ar), sem coleta e sem fusões. Fica para a 0.10.13.

**Limites:** sem o Photon a carga só tem corpo, som e lente; Dentes com outra coisa na mão esquerda usam os golpes de antes; as técnicas de corpo inteiro só valem com as três espadas. Farol Submerso, punhos e colossais ainda não têm o estilo.

**A observar:** se as camadas da épica escondem o inimigo; quadros por segundo com a carga da Horizonte; se a lança solta da mão nos giros; se o arremate sai fácil demais.
