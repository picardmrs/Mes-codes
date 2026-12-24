#!/bin/sh
# Starts N citizens (default 30) of mixed kinds, with the given options.
# Out of every 10 citizens: 5 ordinary, 2 doctors, 2 firefighters, 1 journalist.
# Ctrl-C sends SIGINT to the whole foreground process group: every citizen
# leaves the city cleanly; this script waits until they have all left.
# Usage: ./spawn.sh [N] [citizen options]   e.g. ./spawn.sh 30 -u
N=${1:-30}
[ $# -gt 0 ] && shift
trap 'echo; echo "Ctrl-C: the citizens are leaving the city..."' INT
i=0
while [ "$i" -lt "$N" ]; do
    case $((i % 10)) in
        5|6) kind=d ;;
        7|8) kind=f ;;
        9)   kind=j ;;
        *)   kind=o ;;
    esac
    ./bin/citizen -t "$kind" "$@" > /dev/null &
    i=$((i + 1))
done
echo "$N citizens started (options: $*). Ctrl-C to make them leave."
wait        # interrupted by Ctrl-C...
wait        # ...then wait until every citizen has left
echo "All the citizens have left."
