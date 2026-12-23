# Credits

This ROM stands on other people's work. Where a patch was ported, its message names the source and what was changed.

## Projects this work comes from

| Project | What came from it | Where |
|---|---|---|
| The LineageOS Project | The ROM itself | https://github.com/LineageOS |
| The Android Open Source Project | Android | https://android.googlesource.com |
| PenguinOS | Dynamic Island, Quick Settings styles and editors, Liquid Glass, their settings pages | https://github.com/Project-PenguinOS (frameworks_base, penguin_packages_apps_PenguinSystemUI, penguin_packages_apps_PenguinLaboratory, packages_apps_Settings) |
| Lunaris AOSP | Lunaris Quick Settings style and motion, blur rim drawing, by way of PenguinOS | named in the file headers |
| PixelOS | Play Integrity settings and support; the December `Bluetooth` and `zygote` modules | https://github.com/PixelOS-AOSP (android_frameworks_base, android_packages_apps_Settings, android_vendor_custom, android_device_custom_sepolicy) |
| Neoteric-OS | Neutral no-blur colours, media and status bar fixes | https://github.com/Neoteric-OS/android_frameworks_base |
| fuzailmansuri | Nothing Phone (3a) device, kernel and vendor trees | https://github.com/fuzailmansuri |
| crDroid | At a Glance on the home screen, the weather service, custom system emoji, and many fixes | https://github.com/crdroidandroid (android_frameworks_base, android_packages_apps_Launcher3, android_packages_services_OmniJaws, android_packages_resources_apps) |
| Evolution X | Blur on more surfaces, and fixes | https://github.com/Evolution-X/frameworks_base |
| AOSP, Marshmallow | Marshmallow Land, by Dan Sandler | https://github.com/aosp-mirror/platform_frameworks_base/commit/8df3cfe6b8e6a871bcc69efdd19a632229b50384 |
| The Clover Project, NayanChavare | Status bar, cutout and init fixes in the device tree | https://github.com/TheCloverProject-Asteroids/android_device_nothing_asteroids |
| NullDebris | Glyph apps | https://github.com/NullDebris |

The Chrome style in `chrome-app/` was written for this ROM by fuzailmansuri.

Files keep their own licence headers. The root of PenguinSystemUI had no licence file when it was read on 2026-12-20, so
ask PenguinOS before publishing files from it that carry no header of their own.

## Commit authors

- **fuzailmansuri**: 24 commits
- **Dmitry Muhomor**: 21 commits
- **Ghosuto**: 17 commits
- **Saikiran**: 14 commits
- **Pranav Vashi**: 9 commits
- **redducc**: 8 commits
- **Joey**: 6 commits
- **Quince**: 6 commits
- **rmp22**: 5 commits
- **grepfox**: DynamicIsland [4/7]: Add island drawables, strings, and minimal glass helpers (frameworks/base); DynamicIsland [5/7]: Port quickactions popups, binder, and 6 chip providers (frameworks/base); DynamicIsland [6/7]: Port media chip, cards, seekbars, and Dagger bindings (frameworks/base); DynamicIsland [7/7]: Add Dynamic Island settings UI (packages/apps/Settings)
- **Akash Srivastava**: SystemUI: don't animate keyguard occlusion while the device is waking (frameworks/base); SystemUI: fix inverted back gesture dynamic threshold range (frameworks/base); SystemUI: don't crash when the transition leash is released before cleanup (frameworks/base); SystemUI: Survive tile components that no longer resolve (frameworks/base)
- **IRedDragonICY**: SystemUI: Don't spike shade expansion when collapsing from QS (frameworks/base); SystemUI: Ignore late AOD long-press on UDFPS after unlock (frameworks/base); wm: Apply display properties skipped during a transition (frameworks/base); core: Cache Looper thread interrupt compat change (frameworks/base)
- **Ashwin Devi Srinivasan**: sepolicy: Label Play Integrity staging and DroidGuard overrides [5/7] (device/lineage/sepolicy); spoof: Port Play Integrity spoofing with appcompat overrides from PixelOS [1/7,4/7] (frameworks/base); Settings: Port Play Integrity spoofing controls from PixelOS [2/7] (packages/apps/Settings)
- **rbnj**: SystemUI: Use untinted neutrals for no-blur keyguard bouncer (frameworks/base); SystemUI: Backport selected Neoteric-OS UI, color, and media perf fixes (frameworks/base); SystemUI: Retry flashlight discovery after boot (frameworks/base)
- **TwistedVision518**: DynamicIsland [4/7]: Add island drawables, strings, and minimal glass helpers (frameworks/base); DynamicIsland [5/7]: Port quickactions popups, binder, and 6 chip providers (frameworks/base); DynamicIsland [6/7]: Port media chip, cards, seekbars, and Dagger bindings (frameworks/base)
- **Elie Maamari**: Fix lockscreen clock not updating on settings change (frameworks/base); Fix SliceBroadcastRelayHandler BroadcastReceiver Leak (frameworks/base); Fix WakeLock Leak & Permanent Doze Lockup in DozeMachine (frameworks/base)
- **Shai Barack**: Fix ContentObserver leak during unregistration (frameworks/base); Fix ThemeKey memory leak in Resources (frameworks/base); Fix Parcel leaks in SurfaceControl.Transaction (frameworks/base)
- **sidharthify**: sepolicy: Label Play Integrity staging and DroidGuard overrides [5/7] (device/lineage/sepolicy); spoof: Port Play Integrity spoofing with appcompat overrides from PixelOS [1/7,4/7] (frameworks/base)
- **Pioush Garg**: Show the keyguard again when a swipe to unlock is cancelled early (frameworks/base); Fix ConcurrentModificationException in FreeformTaskTransitionHandler (frameworks/base)
- **LuK1337**: SystemUI: Show notifications right after moving the shade (frameworks/base); WindowState: Move shade to new DisplayPolicy on display change (frameworks/base)
- **Daniel Micay**: fix upstream RecoverySystem.verifyPackage vulnerability (frameworks/base); fix Bitmap.createBitmap() for unknown source color spaces (frameworks/base)
- **Dmitrii**: SystemUI: Fix NotificationMenuRow crash on theme switch (frameworks/base); SystemUI: shade perf improvements (frameworks/base)
- **Arman-ATI**: SystemUI: QSTileImpl: guard against null long click Intent (frameworks/base); SystemUI: fix NPE in RemoteSelectionToolbar on cached reshow (frameworks/base)
- **Banerjee, Parijat (P.)**: SystemUI: Prevent crash when refreshing CA certs for a locked user (frameworks/base)
- **xin liu**: fix NPE from concurrent access to dateFormat (frameworks/base)
- **Carson Elias**: WM Shell: Guard merge with missing track (frameworks/base)
- **hm_oyama_yo**: Handle UnsupportedOperationException from isDataConnectionAllowed in SystemUI (frameworks/base)
- **Ilia Snezhkov**: SystemUI: gate occluded keyguard fingerprint chipbar on isInteractive (frameworks/base)
- **NurKeinNeid**: SystemUI: Use untinted neutrals for no-blur shade (frameworks/base)
- **HELLBOY017**: SystemUI: Backport selected Neoteric-OS UI, color, and media perf fixes (frameworks/base)
- **hua chai**: Fix NPE in JobServiceContext.handleOpTimeoutLocked() (frameworks/base)
- **Marvin Ramin**: Fix system server crash caused by DeadObjectException (frameworks/base)
- **Suprabh Shukla**: Avoid 3-way deadlock in AlarmManagerService (frameworks/base)
- **Ivan Chong**: Fix abandoned session leak in InputMethodManagerService (frameworks/base)
- **Nicolo' Mazzucato**: Fix animator leak in SideFpsOverlayViewBinder (frameworks/base)
- **Jingtao Liu**: Fix system_server crash in Task.updateSurfaceSize due to released SurfaceControl (frameworks/base)
- **Hawkwood Glazier**: Prevent leaking clock controller in PredrawListener (frameworks/base)
- **Achim Thesmann**: Fix system_server Watchdog ANR in addBoundClientUid (frameworks/base)
- **Fengjiang Li**: Fix memory leak in RegionSamplingHelper (frameworks/base)
- **konglingjie**: Fixed the issue where the panel wouldn't collapse after clear all. (frameworks/base)
- **Ana-Maria Dragos**: Fix Use-After-Free crash in PowerManagerService wake lock release (frameworks/base)
- **Andy Barrett-Sprot**: Fix notification logging memory leak (frameworks/base)
- **kenway214**: SystemUI: Restore notification visibility after dozing transition (frameworks/base)
- **SagarMakhar**: Fix crash when moving floating app to split screen (frameworks/base)
- **beingashwani**: SystemUI: Fix per-frame blur RenderEffect recompilation causing jank (frameworks/base)
- **You Tian**: pm: clear tracked changed states in PackageStateMutator (frameworks/base)
- **Wu Shaokang**: Fix NavBar haptic feedback after Bluetooth device disconnect (frameworks/base)
- **Hecheng Yu**: ActionChain: Do not call collectExistenceChange if transition is null (frameworks/base)
- **pbzin**: WallpaperManagerService: Recover missing static wallpaper colors (frameworks/base)
- **Chara**: WallpaperManagerService: Fix boot delay when wallpaper colors are cached (frameworks/base)
- **Bruno Martins**: SystemUI: Fix UDFPS dim layer opacity and animation cleanup (frameworks/base)
- **inferno0230**: BubbleTransitions: Fix NPE (frameworks/base)
- **Fakhri Adi Saputra**: SystemUI: Keep the display on when a biometric unlock ends a pulse (frameworks/base)
- **shunkawakami**: Fix NumberPicker onValueChanged triggered multiple times. (frameworks/base)
- **Jacob Keeler**: Abandon STOPPING process for starting user (frameworks/base)
- **Artem Smirnov**: fix restored file mtime being set in seconds instead of milliseconds (frameworks/base)
- **Scott Mertz**: MountService: ensure VolumeRecord with UUID exists before modifying (frameworks/base)
- **Minkyoung Kim**: hwui: Preserve in-memory shader cache on reload to prevent cache loss (frameworks/base)
- **Hyeongseop Shim**: End sessions when a display is removed (frameworks/base)
- **祖金伟**: KeyguardViewMediator: Skip animation frames on a released leash (frameworks/base)
- **inthewaves**: SystemUI: run scroll capture tile handling on main thread (frameworks/base)
- **sc.chang**: Fix selection handle edge detection in offset TextViews (frameworks/base)
- **bkchoi**: Query highest refresh rate early in SettingsProvider to prevent deadlock (frameworks/base)
- **Tracy Zhou**: Fix weird blur drawable blending issue when pulling up bouncer (frameworks/base)
- **Ido Ben-Hur**: WallpaperManagerService: Guard against an NPE in setWallpaperDimAmountForUid (frameworks/base)
- **Frost**: Settings: Port Play Integrity spoofing controls from PixelOS [2/7] (packages/apps/Settings)

## Copyright holders named in the files we added

- The Android Open Source Project: 121 files
- The PenguinOS Project: 111 files
- fruitzail: 99 files
- crDroid Android Project: 53 files
- Lunaris AOSP: 35 files
- (c) 2016 Vladimir Kharlampidi: 23 files
- The PixelOS Project: 14 files
- The LineageOS Project: 13 files
- PixelOS: 3 files
- The AxionAOSP Project: 3 files
- AxionOS: 2 files
- The LunarisAOSP Project: 1 files
