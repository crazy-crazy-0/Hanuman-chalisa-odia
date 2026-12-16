# audio/

`chalisa_odia.json` points at `hanuman_chalisa_hariharan.mp3` — the Hariharan recording
of the Hanuman Chalisa (T-Series, 1992), 9:41.75, 23 MB.

**The file is committed here on purpose.** The app is a listen-along reader: if the
recording disappears from the internet, the app loses its whole point. The archive.org
copy this came from is a user upload with no licence attached, so it could vanish at any
time. Keeping the file in the repository is what makes the app survive that.

The consequence: this repository now contains a commercial sound recording, so it is a
personal archive rather than a distributable product. Distributing an APK built from it
needs permission from T-Series, or a recording you own. See the README.

`scripts/fetch_audio.sh` re-downloads the same file and checks its MD5, for the case
where it is missing from a checkout or you want to confirm it is the same master.
