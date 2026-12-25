# Credits

This ROM stands on other people's work. Where a patch was ported, its message names the source and what was changed.

## Projects this work comes from

| Project | What came from it | Where |
|---|---|---|
| The LineageOS Project | The ROM itself | https://github.com/LineageOS |
| The Android Open Source Project | Android | https://android.googlesource.com |
| PenguinOS | Dynamic Island and its settings | https://github.com/Project-PenguinOS (frameworks_base, penguin_packages_apps_PenguinSystemUI, penguin_packages_apps_PenguinLaboratory, packages_apps_Settings) |
| PixelOS | Spoofing support and settings | https://github.com/PixelOS-AOSP (android_frameworks_base, android_packages_apps_Settings, android_vendor_custom, android_device_custom_sepolicy) |
| Neoteric-OS | Neutral no-blur colours, media and status bar fixes | https://github.com/Neoteric-OS/android_frameworks_base |
| fuzailmansuri | Nothing Phone (3a) device, kernel and vendor trees | https://github.com/fuzailmansuri |
| crDroid | At a Glance on the home screen, the weather service, custom system emoji, and many fixes | https://github.com/crdroidandroid (android_frameworks_base, android_packages_apps_Launcher3, android_packages_services_OmniJaws, android_packages_resources_apps) |
| Evolution X | Blur on more surfaces, and fixes | https://github.com/Evolution-X/frameworks_base |
| The Clover Project, NayanChavare | Status bar, cutout and init fixes in the device tree | https://github.com/TheCloverProject-Asteroids/android_device_nothing_asteroids |
| NullDebris | Glyph apps | https://github.com/NullDebris |

The Chrome style in `chrome-app/` was written for this ROM by fuzailmansuri.

Files keep their own licence headers. The root of PenguinSystemUI had no licence file when it was read on 2026-12-20, so
ask PenguinOS before publishing files from it that carry no header of their own.

## Commit authors

- **fuzailmansuri**: 59 commits
- **Dmitry Muhomor**: 22 commits
- **Akash Srivastava**: 14 commits
- **rmp22**: 9 commits
- **Pranav Vashi**: 8 commits
- **Quince**: 7 commits
- **rbnj**: SystemUI: Use untinted neutrals for no-blur keyguard bouncer (frameworks/base); SystemUI: Backport selected Neoteric-OS UI, color, and media perf fixes (frameworks/base); SystemUI: Retry flashlight discovery after boot (frameworks/base); SystemUI: Never collapse the status bar icons into a lone overflow dot (frameworks/base)
- **Fengjiang Li**: Fix memory leak in RegionSamplingHelper (frameworks/base); [MemoryLeak] Deduplicate rebindCallbacks requests in LauncherModel (packages/apps/Launcher3); [MemoryLeak] Avoid capturing owner in completeRunnableListCallback (packages/apps/Launcher3); [MemoryLeak] Fix leak of ActivityContext from stats log tasks (packages/apps/Launcher3)
- **IRedDragonICY**: SystemUI: Don't spike shade expansion when collapsing from QS (frameworks/base); SystemUI: Ignore late AOD long-press on UDFPS after unlock (frameworks/base); wm: Apply display properties skipped during a transition (frameworks/base); core: Cache Looper thread interrupt compat change (frameworks/base)
- **Joey**: animation: fix incorrect glyph index in TextInterpolator run check (frameworks/base); wm: ActivityTaskSupervisor: don't start a detached activity in realStart (frameworks/base); hwui: Skip the frame when the GL surface can't be created (frameworks/base); hwui: Stop retrying to store an oversized Vulkan pipeline cache (frameworks/base)
- **Ashwin Devi Srinivasan**: sepolicy: Label the properties that hide the custom ROM (device/lineage/sepolicy); Add device spoofing for chosen apps (frameworks/base); Add settings for device spoofing and for apps that may not use Play Integrity (packages/apps/Settings)
- **John Galt**: [scudo] Increase Android normal per-thread cache to 64 KiB (external/scudo); QuickstepBackgroundBlur: fix and protect against RenderThread crash (packages/apps/Launcher3); Launcher3: Use Math.exp in SpringAnimationBuilder (packages/apps/Launcher3)
- **HELLBOY017**: SystemUI: Backport selected Neoteric-OS UI, color, and media perf fixes (frameworks/base); SystemUI: Fix lock after sleep on screen timeout for untracked sleep reasons (frameworks/base); SystemUI: Fix QS media expansion lag with Compose media (frameworks/base)
- **Elie Maamari**: Fix lockscreen clock not updating on settings change (frameworks/base); Fix SliceBroadcastRelayHandler BroadcastReceiver Leak (frameworks/base); Fix WakeLock Leak & Permanent Doze Lockup in DozeMachine (frameworks/base)
- **Shai Barack**: Fix ContentObserver leak during unregistration (frameworks/base); Fix ThemeKey memory leak in Resources (frameworks/base); Fix Parcel leaks in SurfaceControl.Transaction (frameworks/base)
- **Pioush Garg**: Show the keyguard again when a swipe to unlock is cancelled early (frameworks/base); Fix ConcurrentModificationException in FreeformTaskTransitionHandler (frameworks/base)
- **LuK1337**: SystemUI: Show notifications right after moving the shade (frameworks/base); WindowState: Move shade to new DisplayPolicy on display change (frameworks/base)
- **Ghosuto**: SystemUI: Fix blur trails during heads-up notification dismissal (frameworks/base); Add the Dynamic Island (frameworks/base)
- **Daniel Micay**: fix upstream RecoverySystem.verifyPackage vulnerability (frameworks/base); fix Bitmap.createBitmap() for unknown source color spaces (frameworks/base)
- **Dmitrii**: SystemUI: Fix NotificationMenuRow crash on theme switch (frameworks/base); SystemUI: shade perf improvements (frameworks/base)
- **Arman-ATI**: SystemUI: QSTileImpl: guard against null long click Intent (frameworks/base); SystemUI: fix NPE in RemoteSelectionToolbar on cached reshow (frameworks/base)
- **Ido Ben-Hur**: WallpaperManagerService: Guard against an NPE in setWallpaperDimAmountForUid (frameworks/base); QuickstepAtomicAnimationFactory: Add some null checks to prevent NPEs (packages/apps/Launcher3)
- **Saikiran**: BackgroundBlurDrawable: Skip the resend before the first blur frame (frameworks/base); Add the Dynamic Island settings (packages/apps/Settings)
- **Shen Lin**: Launcher3: Fix potential ConcurrentModificationException (packages/apps/Launcher3); Launcher3: Fix crash in SurfaceTransactionApplier (packages/apps/Launcher3)
- **Banerjee, Parijat (P.)**: SystemUI: Prevent crash when refreshing CA certs for a locked user (frameworks/base)
- **xin liu**: fix NPE from concurrent access to dateFormat (frameworks/base)
- **Carson Elias**: WM Shell: Guard merge with missing track (frameworks/base)
- **hm_oyama_yo**: Handle UnsupportedOperationException from isDataConnectionAllowed in SystemUI (frameworks/base)
- **Ilia Snezhkov**: SystemUI: gate occluded keyguard fingerprint chipbar on isInteractive (frameworks/base)
- **NurKeinNeid**: SystemUI: Use untinted neutrals for no-blur shade (frameworks/base)
- **hua chai**: Fix NPE in JobServiceContext.handleOpTimeoutLocked() (frameworks/base)
- **Marvin Ramin**: Fix system server crash caused by DeadObjectException (frameworks/base)
- **Suprabh Shukla**: Avoid 3-way deadlock in AlarmManagerService (frameworks/base)
- **Ivan Chong**: Fix abandoned session leak in InputMethodManagerService (frameworks/base)
- **Nicolo' Mazzucato**: Fix animator leak in SideFpsOverlayViewBinder (frameworks/base)
- **Jingtao Liu**: Fix system_server crash in Task.updateSurfaceSize due to released SurfaceControl (frameworks/base)
- **Hawkwood Glazier**: Prevent leaking clock controller in PredrawListener (frameworks/base)
- **Achim Thesmann**: Fix system_server Watchdog ANR in addBoundClientUid (frameworks/base)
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
- **zheya**: Fix lockscreen clock showing UTC time due to missing timezone sync (frameworks/base)
- **Mohammad Hasan Keramat J**: BluetoothControllerImpl: Add null exception for getBatteryLevel() (frameworks/base)
- **Qiang Chen**: TelephonyRegistry: fix array copy and ignore invalid phoneId callbacks (frameworks/base)
- **Ibrahim Yilmaz**: Fix notifications hidden after unlock during screen off animation (frameworks/base)
- **Keith Mok**: Fix user ID iteration in PackageSetting (frameworks/base)
- **Chandru S**: Fix SIM bouncer message getting reset whenever there are 2 sims and the user is in PUK flow (frameworks/base)
- **306bobby-android**: Let the user choose the system emoji (frameworks/base)
- **chandu078**: ProxyController: Don't retry a failed radio capability revert (frameworks/opt/telephony)
- **Christian Hoffmann**: SST: Don't reset shutdown state on radio unavailable during device shutdown (frameworks/opt/telephony)
- **Pranav Santhosh**: Launcher3: Return if launcher is null in notifyRecentsOfOrientation (packages/apps/Launcher3)
- **Wen-Chien Wang**: Fix Float.NaN in FolderAnimationData when scale is zero (packages/apps/Launcher3)
- **Brandon Dayauon**: Make FocusState listeners thread safe to prevent NPE (packages/apps/Launcher3)
- **William Leshner**: Fix IndexOutOfBoundsException when initiating split from items without ComponentKey (packages/apps/Launcher3)
- **Corp Agent sandland**: Fix ConcurrentModificationException in PopupDataProvider and DotInfo (packages/apps/Launcher3)
- **LibXZR**: Launcher3: Introduce overview scrolling scale animation (packages/apps/Launcher3)
- **PugzAreCute**: Launcher3: Skip overview scale animation on tablet (packages/apps/Launcher3)
- **nift4**: Launcher3: fix overview scrolling scale animation (packages/apps/Launcher3)
- **Khargosxh18**: Launcher3: Skip non-running tasks in scroll scale loops (packages/apps/Launcher3)
- **jhonboy121**: Launcher3: Add a Clear all button and the memory in use to recents (packages/apps/Launcher3)
- **Weng Su**: [Settings] Fix memory leak in WepNetworksPreferenceController (packages/apps/Settings)
- **Mill Chen**: Fix sample sound playing issue when scrolling sound screen (packages/apps/Settings)
- **naznia**: Fix preferred network type list not refreshing on 2G toggle change (packages/apps/Settings)

## Copyright holders named in the files we added

- fruitzail: 105 files
- The PenguinOS Project: 58 files
- crDroid Android Project: 53 files
- The Android Open Source Project: 43 files
- Lunaris AOSP: 29 files
- The PixelOS Project: 8 files
- The LineageOS Project: 6 files
- PixelOS: 3 files
- The AxionAOSP Project: 3 files
- AxionOS: 2 files
- Neoteric OS: 1 files
