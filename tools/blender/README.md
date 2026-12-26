# OHM · Blender 01 · Marreta Colossal

Piloto de autoria para o lançamento da 0.10.15, commit [ffa72f9](https://github.com/govinhos/ohm-novo-cronicas/blob/ffa72f97bbd160a830e30ae068191135e08aaaba/tools/anim/aereo.py#L36-L48). O ramo do Claude pode ter evoluído. Consulte a skill ohm-animacao-3d e ohm-combate.

## Escopo

O piloto usa o JSON bípede já resolvido por corpo.py. O script reconstrói a hierarquia do OHM em Blender 4.5 LTS, com a pose inicial como repouso interno. Não requer plugin. O manequim e a marreta em blocos são apenas guias de volume. A cena inclui curvas de tempo e torção, além da ação esquelética gerada. Altere BATIDAS no script para gerar outra versão. A cena salva não é um editor que reexporta sozinho.

O quadril inicia o gesto. Os ombros ficam um pouco atrás até 255 ms, aceleram para erguer a cabeça da arma e acompanham o arco até o encaixe. As duas mãos seguem o mesmo relógio. O JSON preserva Root, pernas, construtor, intervalo de ataque de 200 a 420 ms, encadeamento a 540 ms e duração de 1,16 s. A trajetória durante o contato muda, portanto é necessário avaliar alcance, contato visual e rastro na partida. Não altera o Shunpo ou a física aérea. O exportador é específico para este clipe, sem instalar add-ons externos.

## Produzir sem abrir a interface

Use a fonte original, nunca a saída de outra passada. Na raiz do projeto com Blender disponível no PATH, execute com uma pasta de destino inédita.

```sh
blender --background --factory-startup --disable-autoexec --python-exit-code 1 --python tools/blender/marreta.py -- src/main/resources/assets/ohm/animmodels/animations/biped/combat/decima_batida_colossal_novo_lanca.json output/Marreta-v02
```

Na estação local Windows, substitua blender no PowerShell por `& '.\tmp\blender-4.5.18-windows-x64\blender.exe'`. O Blender portátil pertence apenas à estação de trabalho. Não o envie ao GitHub. Em ambiente do Claude sem Blender, use a variante entregue somente se a origem coincidir. Se houver aviso sobre cache de extensões, use a variável de ambiente BLENDER_USER_RESOURCES apontando para uma pasta de trabalho gravável. O piloto não usa extensões.

## Integração por Claude

1. Compare a entrada ativa, em particular as fases e os dados de trilha, com a [fonte do piloto](../../GPT/09-DECISOES-APROVADAS/036/piloto/fonte/decima_batida_colossal_novo_lanca.json). Se mudou, adapte o script e parta do original atualizado. Preserve a versão mais recente do jogo.
2. Após autorização para integrar, use só o JSON da variante no local do recurso de mesmo nome. Evite sobrescrita por aereo.py documentando e mantendo uma etapa explícita depois da geração da base. Não executar essa ferramenta a cada build. O JAR recebe somente o recurso, sem .blend ou Blender.
3. Revise por leitura o início, o vínculo Tool_R, as duas mãos, o ataque e a transição para o salto. O servidor continua comandando o movimento. Não altere custo, dano ou física para compensar animação.
4. Informe qual arquivo foi de fato integrado e o que ficou para observação em partida. Sem render, captura, cliente, servidor ou testes automatizados.

Este piloto produziu arquivos de autoria e não foi validado em Minecraft.

## Processo permanente (0.10.17)

Um comando faz tudo, sem janela e sem passo manual: `bash tools/blender/passada.sh`.

1. `tools/anim` gera a base: poses, apoios, janelas de contato e construtor.
2. `passada.py` dá o ritmo no Blender: curva de tempo, torção e atraso em cadeia. Clipe novo é uma linha em `PASSADAS`.
3. As variantes ficam em `tools/blender/variantes`, com o SHA-256 da base em `indice.json`.
4. `tools/anim/variantes.py` as põe no recurso do jogo. `aereo.py` o chama no fim, e uma base diferente recusa a variante antiga com aviso.

O script instala sozinho o Blender 4.5 LTS como módulo de Python (`bpy`), numa pasta fora do repositório. Para usar um Blender instalado, passe `BLENDER=<caminho>`. O piloto da Marreta continua em `marreta.py`; a variante aprovada para integração é a primeira do índice.
