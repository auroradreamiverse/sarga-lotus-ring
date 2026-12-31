#!/bin/zsh

setopt errexit no_unset pipe_fail

case "${1:-}" in
    kotlin|java) dialect=$1 ;;
    *) print -u2 'Usage: zsh tools/prepare-lotus-inputs.zsh <kotlin|java>'; exit 2 ;;
esac
if (( $# != 1 )); then
    print -u2 'Usage: zsh tools/prepare-lotus-inputs.zsh <kotlin|java>'
    exit 2
fi

readonly script=${0:A}
readonly repo=${script:h:h}
readonly destination="$repo/$dialect/src/main"
mkdir -p "$destination/pipelines" "$destination/resources"
rsync -rt --delete "$repo/shared/pipelines/" "$destination/pipelines/"
rsync -rt --delete "$repo/shared/measurements/" "$destination/resources/"
