# Our ROM customisations

Everything that makes this LineageOS 24.0 (Android 17, `android-17.0.0_r1`) build for the Nothing Phone (3a) ours, in one place.

- `patches/<project>/`: numbered patches keep their original authors, and work ported from another ROM is under the name of whoever wrote it there (`authors.json`). Patches numbered 09xx are changes made directly in the tree, one per feature.
- The Chrome Quick Settings style itself is in `patches/frameworks/base` (`ChromeQuickSettings.kt`, `ChromeLook.kt`, `ChromeLevel.kt`) with its pickers in `patches/packages/apps/Settings`.
- `base.txt`: the exact commit each project's patches start from.
- `manifests/`: the local manifests to sync with.
- `bootanimation/`: our boot animation as a plain zip that works in any newer ROM, with a GIF preview.
- `chrome-app/`: source of the Chrome Quick Settings and island preview app. Its `build.sh` expects the ROM tree in `../lineage`, or set `ROM_TREE`.
- `PATCHES.md` lists every change, and `CREDITS.md` says whose work it is.

Put it on a clean tree: copy `manifests/` to `.repo/local_manifests/`, run `repo sync`, then `./apply.sh <tree>`.
Each commit here is one feature, by its main author (`features.json`). Fixes picked from other projects get a commit each, with their author, date and a `Source:` link (`links.json`).

The device tree (apart from our boot animation, colour mode and wallpaper, which are patches here), `hardware/nothing` (vibration, fingerprint, sensors), `hardware/dolby` and the vendor blobs have their own repositories on https://github.com/fuzailmansuri, branch `lineage-24.0`. `manifests/` syncs them, so they have no other patches here.
Refresh it after changing the ROM: `./collect.py <tree>`, then `./history.py` to rebuild the commits. It checks that each patch rebuilds the same files.

Left out on purpose: signing keys, proprietary binaries, and build output.
