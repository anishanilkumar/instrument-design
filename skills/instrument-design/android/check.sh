#!/usr/bin/env bash
# Checks that a Compose palette has the same colours as starter.css.
#   android/check.sh [path/to/Theme.kt]    default: InstrumentTheme.kt beside this
set -eu
here="$(cd "$(dirname "$0")" && pwd)"
kt="${1:-$here/InstrumentTheme.kt}"
bad=0
for t in ground panel panel-lit arc arc-dim gold alert engrave ink ink-dim slate slate-dim; do
  name="$(echo "$t" | awk -F- '{ printf "%s", $1; for (i = 2; i <= NF; i++) printf "%s%s", toupper(substr($i, 1, 1)), substr($i, 2) }')"
  css="$(sed -nE "s/^  --$t: #([0-9a-fA-F]{6});.*/\\1/p" "$here/../starter.css" | head -1 | tr a-f A-F)"
  app="$(sed -nE "s/^ *val $name: Color = Color\\(0xFF([0-9a-fA-F]{6})\\).*/\\1/p" "$kt" | head -1 | tr a-f A-F)"
  if [ -z "$css" ] || [ "$css" != "$app" ]; then echo "FAIL  $t: css ${css:-missing}, kt ${app:-missing}"; bad=1; fi
done
[ $bad = 0 ] && echo "The palettes match"
exit $bad
