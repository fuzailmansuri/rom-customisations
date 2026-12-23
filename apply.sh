#!/bin/bash
# Puts the customisations onto a freshly synced tree.   usage: apply.sh <path to the tree> [project ...]
# First copy manifests/ into <tree>/.repo/local_manifests and run repo sync.
# Stops at the first project that is not clean or not at the expected commit; nothing is overwritten.
set -euo pipefail
H=$(cd "$(dirname "$0")" && pwd); T=$(cd "${1:?usage: apply.sh <tree> [project ...]}" && pwd); shift
while read -r base p; do
  [ $# -eq 0 ] || [[ " $* " == *" $p "* ]] || continue
  cd "$T/$p"; shopt -s nullglob
  [ -z "$(git status --porcelain --untracked-files=no)" ] || { echo "$p has uncommitted changes; stopped"; exit 1; }
  git cat-file -e "$base^{commit}" 2>/dev/null || { echo "$p: commit $base is missing; fetch it first"; exit 1; }
  git checkout -q -B custom "$base"
  c=("$H/patches/$p"/[0-9]*.patch); [ ${#c[@]} -eq 0 ] || git am -q --keep-non-patch --whitespace=nowarn "${c[@]}"
  echo "done $p"
done < "$H/base.txt"
