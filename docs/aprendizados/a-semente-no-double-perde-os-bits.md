---
title: A semente de 64 bits não cabe num double; guardada num double[], ela volta outra
atualizado: 17/10/2026
forca: FORTE
tema: jogo
responde: "guardo a semente (a chave) junto dos números do candidato num double[]" · "o trecho (a cidade) não foi achado pela semente" · "a junção ficou na altura do chão, não na da rodovia" · "o plano B nunca deveria rodar"
---

## A regra
- Um double guarda 53 bits de número; as sementes daqui (o `Povoados.mistura`, um splitmix64) usam
  os 64. Posta num `double[]` e lida de volta com `(long)`, a semente sai arredondada: quase nunca é a
  mesma (a conta: ~1 em 180 volta igual).
- Quem guarda uma semente (ou qualquer chave `long`) junto dos números de um candidato num `double[]`
  compara como double (`(double) t.semente() == a[i]`) ou, melhor, guarda o próprio objeto (o `Trecho`)
  num record ao lado dos números.
- O teste da conta que acha a coisa pela semente confere que ACHOU e que o resultado veio da coisa
  achada, não do plano B: o plano B silencioso ("se não achou, usa o chão cru") esconde o erro para
  sempre.

## O que foi medido
17/10/2026, a revisão do presídio fora da cidade ([[../arquitetura/08-cidades-e-estradas]], "O
presídio fora da cidade"):
- **Antes:** o `PresidiosDoMundo.trechoDaJuncao` comparava `t.semente() == (long) a[6]`. O trecho da
  junção do acesso não era achado (já no primeiro presídio conferido), e a altura da junção caía no
  plano B, o chão cru: o acesso terminava na altura do chão, não na do asfalto da rodovia (que pode
  estar num aterro ou num corte), e a conferência "a rodovia no chão na junção" (o greide a até 4 do
  chão cru) comparava o chão com ele mesmo. Os testes passavam: a rampa era conferida contra a altura
  guardada, que vinha do mesmo plano B.
- **Depois:** comparando como double, o trecho é achado em todos os acessos dos mundos 11 e 22, e o
  `PresidiosTest` confere o trecho achado e a altura da junção igual ao greide dele.
- O mesmo `(long) a[4]` está no `BasesDoMundo.trechoDaJuncao` e no `IndustriasDoMundo.trechoDaJuncao`
  (as bases militares e os distritos industriais): não foi consertado na revisão do presídio, porque
  as bases e os distritos teriam de mudar de propósito, com as provas deles. Fica para a rodada deles.

## Como usar
- Ao montar um candidato como `double[]` (a portaria, a junção, a estação...), não ponha nele a
  semente; se puser, compare como double.
- Toda busca por chave com plano B tem um teste que falha quando o plano B roda.

## Os limites
- Comparar como double pode, em tese, achar dois trechos com a mesma semente arredondada; a busca já é
  local (a até 32 blocos da junção) e só olha as rodovias, e a chance é desprezível.

## De onde veio
`mods/ruinas/src/main/java/com/devilsden/ruinas/presidio/PresidiosDoMundo.java` (trechoDaJuncao,
alturaDaJuncao) · `mods/ruinas/src/test/java/com/devilsden/ruinas/presidio/PresidiosTest.java` ·
[[../arquitetura/16-as-bases-militares]] · [[../arquitetura/15-a-industria]]
