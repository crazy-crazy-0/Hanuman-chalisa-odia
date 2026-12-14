#!/usr/bin/env bash
# Fetches the Hanuman Chalisa recording used by the app into assets/audio/.
#
# The file is NOT committed to this repository: it is a commercial T-Series
# release, and the archive.org copy carries no licence. Only run this if you have
# the right to use the recording, and do not redistribute the resulting APK
# without permission from the rights holder.
set -euo pipefail

URL="https://archive.org/download/hanuman-chalisa-hariharan/Hanuman%20Chalisa%20-%20Hariharan.mp3"
MD5="4f3628a2ddbab13f3ff262b12f26c34d"

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="$ROOT/app/src/main/assets/audio"
FILE="$DEST/hanuman_chalisa_hariharan.mp3"

mkdir -p "$DEST"

if [[ -f "$FILE" ]]; then
  echo "already present: $FILE"
else
  echo "downloading the recording from archive.org ..."
  curl -fL --retry 3 --progress-bar -o "$FILE" "$URL"
fi

echo -n "checking md5 ... "
actual="$(md5sum "$FILE" | cut -d' ' -f1)"
if [[ "$actual" == "$MD5" ]]; then
  echo "ok"
else
  echo "MISMATCH"
  echo "  expected $MD5"
  echo "  got      $actual"
  echo "The upstream file changed or the download was truncated."
  echo "Delete $FILE and try again, or check the item page:"
  echo "  https://archive.org/details/hanuman-chalisa-hariharan"
  exit 1
fi

echo
echo "done: $(du -h "$FILE" | cut -f1) at $FILE"
echo "The app will now show the player and highlight the verses as they are sung."
