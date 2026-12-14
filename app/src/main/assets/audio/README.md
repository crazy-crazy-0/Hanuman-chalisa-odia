# audio/

The recording is **not committed here**.

`chalisa_odia.json` points at `hanuman_chalisa_hariharan.mp3`, but the file itself is a
commercial T-Series release (Hariharan, 1992) and the archive.org copy carries no
licence, so it does not belong in a public repository.

To build the full app, from the repository root:

```bash
./scripts/fetch_audio.sh
```

The app works without it — it becomes a complete reader with the text, the meanings
and the paath counter, and simply hides the player.

Read [Audio and Sync](../../../../wiki/05-Audio-and-Sync) before you distribute a build
that contains the recording.
