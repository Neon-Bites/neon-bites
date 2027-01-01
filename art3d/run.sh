#!/bin/bash
# ./run.sh jobs.json [--force]  : render with 4 workers
cd "$(dirname "$0")"; for i in 0 1 2 3; do ./venv/bin/python job.py $1 4 $i $2 > out/log_$(basename $1 .json)_$i.txt 2>&1 & done; wait; grep -a -h -A12 FAIL out/log_$(basename $1 .json)_*.txt | head -60; echo "done: $(cat out/log_$(basename $1 .json)_*.txt | grep -a -c ^OK)"
