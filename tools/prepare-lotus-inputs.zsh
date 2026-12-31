#!/bin/zsh

setopt errexit no_unset pipe_fail

if (( $# != 1 )) || [[ "$1" != kotlin && "$1" != java && "$1" != presentation ]]; then
    print -u2 'Usage: zsh tools/prepare-lotus-inputs.zsh <kotlin|java|presentation>'
    exit 2
fi

readonly script=${0:A}
readonly repo=${script:h:h}
workspace=${SARGA_LOTUS_WORKSPACE:-"$HOME/sarga-workspaces/lotus-ring"}
workspace=${workspace:A}
if [[ "$workspace" == "$repo" || "$workspace" == "$repo/"* ]]; then
    print -u2 'Choose a Lotus Ring workspace outside the checkout.'
    exit 2
fi

if [[ "$1" == presentation ]]; then
    project="$workspace/presentation"
    destination="$project/src/main/storyboards"
    mkdir -p "$destination"
    for catalogue in "$repo"/shared/**/storyboards/library.yaml; do
        rsync -a --exclude=/library.yaml "${catalogue:h}/" "$destination/"
    done
    ruby -r yaml -e '
      destination, *paths = ARGV
      catalogues = paths.map { |path| YAML.safe_load(File.read(path)) }
      combined = catalogues.first.merge("boards" => catalogues.flat_map { |catalogue| catalogue.fetch("boards") })
      File.write(File.join(destination, "library.yaml"), YAML.dump(combined))
    ' "$destination" "$repo"/shared/**/storyboards/library.yaml
else
    source="$repo/$1"
    project="$workspace/$1"
    resources="$project/src/main/resources"
    mkdir -p "$resources"
    rsync -a "$source"/{build.gradle.kts,gradle.properties,gradlew,gradlew.bat,settings.gradle.kts,*lockfile,sarga.*.json} "$project/"
    for owner in gradle production project ring studio-assets; do
        rsync -a --delete --exclude=build/ --exclude=.gradle/ "$source/$owner/" "$project/$owner/"
    done
    rsync -a --delete --exclude=storyboards/ "$repo/shared/" "$project/shared/"
    for group in "$repo"/shared/**/measurements/*/*(/); do
        destination="$resources/${group:h:t}/${group:t}"
        mkdir -p "$destination"
        rsync -a --delete "$group/" "$destination/"
    done
fi
print -r -- "$project"
