---
title: O Iris lê a luz na mão pelo estado padrão do bloco do item, e só a do jogador local
atualizado: 02/12/2026
forca: FORTE
tema: jogo
responde: "o item novo vai iluminar na mão?" · "a lanterna apagada ilumina na mão" · "o lampião aceso e o apagado podem ser um bloco só com uma propriedade?" · "o outro jogador vê a luz da minha mão?" · "sem o shader a luz na mão aparece?"
---

## A regra
- Com o shader (o Iris 1.7.6), a luz na mão é a **emissão do ESTADO PADRÃO do bloco do item**: o `IdMapUniforms$HeldItemSupplier.update`
  faz o cast do item para o `IrisItemLightProvider` (a API v0, aplicada a todo `Item`), e o padrão dele é: se é `BlockItem`,
  `getBlock().defaultBlockState().getLightEmission()`; senão, 0. A propriedade do estado (a chama baixa, o aceso/apagado) **não chega à
  mão**: o que acende e o que apaga na mão são **dois blocos com dois itens** (o aceso emite no estado padrão, o apagado emite 0).
- A cor e o brilho do grupo vêm do `item.properties` do shader (o id do ITEM, não o do bloco).
- **Só o jogador local:** o Iris lê o `Minecraft.getInstance().player` (o `heldBlockLightValue` e o `heldBlockLightValue2` são da câmera).
  A luz na mão de OUTRO jogador não aparece para ninguém sem um mod de luz dinâmica.
- **Sem o shader, nada** (a Q44: o LambDynamicLights ficou fora). As criaturas do Devils Den leem a luz na mão no servidor pela mesma conta
  (a `Percepcao.emissao`), para todo jogador e com ou sem o shader.
- Nenhuma dependência do Iris nem código no cliente: basta o item ser `BlockItem` do bloco certo e o `HANDHELD_LIGHTING` ligado no perfil.

## O que foi medido
- **O Topo do Nether, etapa 3 (02/12/2026, o lampião):** o `lampiao` (o estado padrão `baixa=false`, a luz 15) e o `lampiao_apagado` (0)
  são dois blocos com dois itens; a `Percepcao.luzNaMao` dá 15 com o aceso nas duas mãos e 0 com o apagado (o GameTest
  `GameTestsE3.aLuzNaMao`). A luz no chão com cada coisa na mão, sem e com o shader, está nos roteiros `topo-nether-e3-mao` e
  `topo-nether-e3-mao-shader` (o `lab/mede_lampiao.py`; os números no [[../arquitetura/21-as-criaturas]], 4.16). O Iris foi lido no jar
  com o `javap` pelo desenhista (`docs/design/estudos/topo-do-nether/03-etapa3-especificacao.md`, seção 10).
