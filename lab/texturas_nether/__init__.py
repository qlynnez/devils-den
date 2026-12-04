# -*- coding: utf-8 -*-
"""As texturas dos mobs do Nether, geradas do zero por código (a retexturização, 03/12/2026).

A especificação: docs/design/estudos/topo-do-nether/06-retexturizacao-especificacao.md. Um módulo por criatura (piglin, ghast,
hoglin, wither), cada um com `gerar(escala) -> list[Textura]` e a tabela `UV`; o `comum.py` tem a paleta, o ruído, a planificação
das caixas e as formas (as feridas, as cicatrizes, os dentes, os olhos). O comando é o `lab/gera_texturas_nether.py`.
Nenhum PNG da Mojang é lido: o gerador só ESCREVE imagens.
"""
