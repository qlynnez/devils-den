#!/bin/bash
# lab/memoria_do_executor (a B1 da rota nova, 28/11/2026): o histograma das classes (jcmd GC.class_histogram, depois de um GC completo) de cada executor dos testes do Carros
# a cada P segundos. Os executores são os que escreveram um gc-<pid>.log na pasta da medida. Para com o arquivo <pasta>/parar.
# Uso: bash amostra.sh <pasta da medida> [segundos]
M="$1"; P="${2:-150}"
while [ ! -e "$M/parar" ]; do
  for f in "$M"/gc-*.log; do
    [ -e "$f" ] || continue
    pid=${f##*/gc-}; pid=${pid%.log}
    [ -e "$M/morto-$pid" ] && continue
    up=$(jcmd "$pid" VM.uptime 2>&1)
    case "$up" in
      *[0-9]" s"*) t=$(date +%H%M%S); jcmd "$pid" GC.class_histogram > "$M/h.tmp" 2>&1
                  { echo "# uptime: $(echo "$up" | tail -1)"; head -70 "$M/h.tmp"; echo ...; tail -1 "$M/h.tmp"; } > "$M/hist-$pid-$t.txt";;
      *) touch "$M/morto-$pid";;
    esac
  done
  sleep "$P"
done
