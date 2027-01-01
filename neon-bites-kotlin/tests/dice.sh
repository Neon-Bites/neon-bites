#!/bin/bash
# dice.sh <game> <step>: which code rolled the dice in that step, web | kotlin
cd "$(dirname "$0")"; S=/tmp/claude-0/s/175575099048/scratchpad
sed "s#\${__dirname}/twin/\${jobs\[i\].name}.json#$S/twd.json#; s/window.__n++; return D0();/window.__n++; const v = D0(); if (window.__s === $2) console.log('R ' + window.__n + ' ' + new Error().stack.split('\\\\n').slice(2, 5).map(x => x.trim().split(' ')[1].split('\/').pop()).join('<')); return v;/; s/for (let n = 0; n < J.steps; n++) {/for (let n = 0; n < J.steps; n++) { window.__s = n;/; s/p.on('pageerror'/p.on('console', m => console.log(m.text())); p.on('pageerror'/" twin.js > $S/twd.js
(for i in 0 1 2; do node $S/twd.js $i 3 $1 & done; wait) | grep "^R" > $S/jl.txt; DICE=$2 TWIN=$1 LINES_=1200 /home/user/kt.sh TwinTest > $S/kl.txt; paste -d'#' $S/jl.txt <(sed 's/^ *//' $S/kl.txt | grep "^R") | cut -c1-200; grep "CRASH\|FAIL" $S/kl.txt | cut -c1-300
