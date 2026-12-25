# What is in patches/

Written by collect.py. Every commit keeps its author inside its patch file.

## build/soong

- Use less memory while Soong sets up the build (fuzailmansuri)
- Allow a device to leave ro.build.fingerprint to init (fuzailmansuri)

## device/lineage/sepolicy

- sepolicy: Label the properties that hide the custom ROM (Ashwin Devi Srinivasan)
- sepolicy: Label the custom emoji font (fuzailmansuri)

## device/nothing/asteroids

- asteroids: Add new Camera and Messaging icons (fuzailmansuri)
- asteroids: rro: Allow adaptive colors from the light sensor (fuzailmansuri)

## external/GrapheneMessaging

- Messaging: Name the module GrapheneMessaging and replace the Lineage app (fuzailmansuri)

## external/scudo

- [scudo] Increase Android normal per-thread cache to 64 KiB (John Galt)

## frameworks/av

- camera: Zoom in smaller steps in Camera1 apps (fuzailmansuri)

## frameworks/base

- SystemUI: Prevent crash when refreshing CA certs for a locked user (Banerjee, Parijat (P.))
- Show the keyguard again when a swipe to unlock is cancelled early (Pioush Garg)
- fix NPE from concurrent access to dateFormat (xin liu)
- WM Shell: Guard merge with missing track (Carson Elias)
- Handle UnsupportedOperationException from isDataConnectionAllowed in SystemUI (hm_oyama_yo)
- SystemUI: gate occluded keyguard fingerprint chipbar on isInteractive (Ilia Snezhkov)
- SystemUI: Show notifications right after moving the shade (LuK1337)
- WindowState: Move shade to new DisplayPolicy on display change (LuK1337)
- add workaround for USS.loadPendingEventsLocked system_server crash (Dmitry Muhomor)
- SystemUI: fix one-handed mode background color underflow (Dmitry Muhomor)
- SystemUI: Use untinted neutrals for no-blur shade (NurKeinNeid)
- SystemUI: Use untinted neutrals for no-blur keyguard bouncer (rbnj)
- SystemUI: Backport selected Neoteric-OS UI, color, and media perf fixes (rbnj, HELLBOY017)
- Fix NPE in JobServiceContext.handleOpTimeoutLocked() (hua chai)
- Fix system server crash caused by DeadObjectException (Marvin Ramin)
- Avoid 3-way deadlock in AlarmManagerService (Suprabh Shukla)
- Fix abandoned session leak in InputMethodManagerService (Ivan Chong)
- Fix animator leak in SideFpsOverlayViewBinder (Nicolo' Mazzucato)
- Fix system_server crash in Task.updateSurfaceSize due to released SurfaceControl (Jingtao Liu)
- Prevent leaking clock controller in PredrawListener (Hawkwood Glazier)
- Fix system_server Watchdog ANR in addBoundClientUid (Achim Thesmann)
- Fix memory leak in RegionSamplingHelper (Fengjiang Li)
- Fix lockscreen clock not updating on settings change (Elie Maamari)
- Fixed the issue where the panel wouldn't collapse after clear all. (konglingjie)
- Fix ContentObserver leak during unregistration (Shai Barack)
- Fix ThemeKey memory leak in Resources (Shai Barack)
- Fix Parcel leaks in SurfaceControl.Transaction (Shai Barack)
- Fix Use-After-Free crash in PowerManagerService wake lock release (Ana-Maria Dragos)
- Fix notification logging memory leak (Andy Barrett-Sprot)
- Fix SliceBroadcastRelayHandler BroadcastReceiver Leak (Elie Maamari)
- Fix WakeLock Leak & Permanent Doze Lockup in DozeMachine (Elie Maamari)
- SystemUI: Restore notification visibility after dozing transition (kenway214)
- SystemUI: don't animate keyguard occlusion while the device is waking (Akash Srivastava)
- SystemUI: fix inverted back gesture dynamic threshold range (Akash Srivastava)
- UsbManagerInternalImpl: fix handling of enableUsbDataInternal() value (Dmitry Muhomor)
- SystemUI: don't crash when the transition leash is released before cleanup (Akash Srivastava)
- SystemUI: Fix blur trails during heads-up notification dismissal (Ghosuto)
- SystemUI: Fix notifications flickering over bouncer (Pranav Vashi)
- biometrics: Handle HIDL fingerprint HAL death on scheduler handler (Pranav Vashi)
- usagestats: fix quadratic removal of usage events (Dmitry Muhomor)
- Fix crash when moving floating app to split screen (SagarMakhar)
- StorageManagerService: Fix NPE computing mount mode before services are ready (Pranav Vashi)
- SystemUI: Fix per-frame blur RenderEffect recompilation causing jank (beingashwani)
- SystemUI: Don't spike shade expansion when collapsing from QS (IRedDragonICY)
- services: Fixing high-res wallpaper performance issue (rmp22)
- services: Fixing window exit animation concurrency bug (rmp22)
- pm: clear tracked changed states in PackageStateMutator (You Tian)
- core: Fix dispatch detach window race (rmp22)
- Fix NavBar haptic feedback after Bluetooth device disconnect (Wu Shaokang)
- hwui: Bumping hwui shader cache for fewer fling stalls (rmp22)
- core: Avoid DeadSystemException recursion when dropbox is unavailable (Quince)
- ActionChain: Do not call collectExistenceChange if transition is null (Hecheng Yu)
- WallpaperManagerService: Recover missing static wallpaper colors (pbzin)
- WallpaperManagerService: Fix boot delay when wallpaper colors are cached (Chara)
- animation: fix incorrect glyph index in TextInterpolator run check (Joey)
- SystemUI: Fix UDFPS dim layer opacity and animation cleanup (Bruno Martins)
- graphics: handle hardware bitmaps in createScaledAshmemBitmap (Quince)
- wm: ActivityTaskSupervisor: don't start a detached activity in realStart (Joey)
- SystemUI: fix an upstream use-after-free bug in PipTouchHandler (Dmitry Muhomor)
- BubbleTransitions: Fix NPE (inferno0230)
- SystemUI: Keep the display on when a biometric unlock ends a pulse (Fakhri Adi Saputra)
- Fix ConcurrentModificationException in FreeformTaskTransitionHandler (Pioush Garg)
- Fix NumberPicker onValueChanged triggered multiple times. (shunkawakami)
- display: Don't update flicker refresh rate votes while display is off (Pranav Vashi)
- Abandon STOPPING process for starting user (Jacob Keeler)
- add workaround for BiometricService.SettingObserver system_server crash (Dmitry Muhomor)
- fix rate limiting for non-app tombstones (Dmitry Muhomor)
- DropBoxManager: fix TreeSet API contract violations (Dmitry Muhomor)
- fix upstream RecoverySystem.verifyPackage vulnerability (Daniel Micay)
- add workaround for UsageStatsDatabase OOM system_server crash (Dmitry Muhomor)
- add workaround for WindowContext.finalize() system_server crash (Dmitry Muhomor)
- add workaround for system_server startUserInBackgroundTemporarily crash (Dmitry Muhomor)
- SystemUI: Fix NotificationMenuRow crash on theme switch (Dmitrii)
- SystemUI: QSTileImpl: guard against null long click Intent (Arman-ATI)
- SystemUI: fix NPE in RemoteSelectionToolbar on cached reshow (Arman-ATI)
- SystemUI: Skip stale showKeyguard requests from GONE (Quince)
- SettingsProvider: Check JobScheduler availability before fetching its wrapper (Quince)
- fix restored file mtime being set in seconds instead of milliseconds (Artem Smirnov)
- am: Skip zram writeback for processes gone since their compaction (Quince)
- MountService: ensure VolumeRecord with UUID exists before modifying (Scott Mertz)
- hwui: Preserve in-memory shader cache on reload to prevent cache loss (Minkyoung Kim)
- End sessions when a display is removed (Hyeongseop Shim)
- KeyguardViewMediator: Skip animation frames on a released leash (祖金伟)
- SystemUI: shade perf improvements (Dmitrii)
- fix ApplicationInfo flag initialization being skipped in some cases (Dmitry Muhomor)
- UsbOperationInternal: add missing mOperationComplete check (Dmitry Muhomor)
- never remove location providers at runtime (Dmitry Muhomor)
- don't auto-remove always-on VPN when its service becomes unresolvable (Dmitry Muhomor)
- fix ANR details link not working in profiles and in secondary users (Dmitry Muhomor)
- SystemUI: run scroll capture tile handling on main thread (inthewaves)
- ContentService: Don't delay settings observers of system apps (Dmitry Muhomor)
- SystemUI: Open the calendar when tapping the shade header date (Pranav Vashi)
- SystemUI: Survive tile components that no longer resolve (Akash Srivastava)
- services: Remove overlays whose files are gone (Pranav Vashi)
- SystemUI: Ignore late AOD long-press on UDFPS after unlock (IRedDragonICY)
- wm: Apply display properties skipped during a transition (IRedDragonICY)
- core: Cache Looper thread interrupt compat change (IRedDragonICY)
- SystemUI: Keep screen capture inputs draining during mixed recording (Quince)
- Fix selection handle edge detection in offset TextViews (sc.chang)
- SystemUI: Skip redundant blur updates (rmp22)
- SystemUI: Retry flashlight discovery after boot (rbnj)
- hwui: Skip the frame when the GL surface can't be created (Joey)
- Query highest refresh rate early in SettingsProvider to prevent deadlock (bkchoi)
- Fix weird blur drawable blending issue when pulling up bouncer (Tracy Zhou)
- fix upstream system_server crash loop in VoiceInteractionManagerService (Dmitry Muhomor)
- fix system_server crash in NotificationRuleManager deserialization path (Dmitry Muhomor)
- fix Bitmap.createBitmap() for unknown source color spaces (Daniel Micay)
- fix rotate and crop query for camera clients in profiles (Dmitry Muhomor)
- SystemUI: fix mobile data QS tile removal at boot (Dmitry Muhomor)
- WallpaperManagerService: Guard against an NPE in setWallpaperDimAmountForUid (Ido Ben-Hur)
- hwui: Stop retrying to store an oversized Vulkan pipeline cache (Joey)
- SystemUI: Skip theme overlays missing in a profile (Pranav Vashi)
- SystemUI: Don't crash on backspace with an empty PIN (Akash Srivastava)
- SystemUI: Don't crash when swiping to expand a non-expandable notification (Akash Srivastava)
- SystemUI: commit the shade-expanded sysui state flag (Akash Srivastava)
- SystemUI: Fix lock after sleep on screen timeout for untracked sleep reasons (HELLBOY017)
- Fix lockscreen clock showing UTC time due to missing timezone sync (zheya)
- BluetoothControllerImpl: Add null exception for getBatteryLevel() (Mohammad Hasan Keramat J)
- SystemUI: Never collapse the status bar icons into a lone overflow dot (rbnj)
- SystemUI: fix lockscreen clock flicker on wake (Akash Srivastava)
- SystemUI: fix lockscreen clock transition animation (Akash Srivastava)
- SystemUI: Don't snap seeked shared elements in transitions without user input (Akash Srivastava)
- SystemUI: Don't flash the PIN confirm button when auto-confirm is on (Akash Srivastava)
- SystemUI: Fix QS media expansion lag with Compose media (HELLBOY017)
- TelephonyRegistry: fix array copy and ignore invalid phoneId callbacks (Qiang Chen)
- Fix notifications hidden after unlock during screen off animation (Ibrahim Yilmaz)
- Fix user ID iteration in PackageSetting (Keith Mok)
- Fix SIM bouncer message getting reset whenever there are 2 sims and the user is in PUK flow (Chandru S)
- services: Throttling user activity binder calls (rmp22)
- SystemUI: Fix volume panel dismissing when a Bluetooth device connects (Quince)
- BackgroundBlurDrawable: Skip the resend before the first blur frame (Saikiran)
- Use the single shade by default (fuzailmansuri)
- SystemUI: Polish the single shade's header and opening (fuzailmansuri)
- Notification: Let the user choose which side Answer is on in call notifications (fuzailmansuri)
- SystemUI: Don't crash when no app can edit a screenshot or the clipboard (fuzailmansuri)
- SettingsLib: Give Wi-Fi level 3 an icon name of its own (fuzailmansuri)
- SystemUI: Refresh the status bar icons when the theme changes (fuzailmansuri)
- Let the launcher read app usage (fuzailmansuri)
- hwui: Raise the shader cache limit to 8 MB (fuzailmansuri)
- DisplayWhiteBalance: Estimate the light's color without a color sensor (fuzailmansuri)
- SystemUI: Add settings for the look of the blur (fuzailmansuri)
- Add the Dynamic Island (Ghosuto)
- SystemUI: Add the Android 13 Quick Settings (fuzailmansuri)
- SystemUI: Add a player at the bottom of the lock screen (fuzailmansuri)
- SystemUI: Add At a Glance to the lock screen (fuzailmansuri)
- Let the user choose the system emoji (306bobby-android)
- Add device spoofing for chosen apps (Ashwin Devi Srinivasan)
- Let the user keep chosen apps from using Play Integrity (fuzailmansuri)
- Notice ROM updates by the build date (fuzailmansuri)

## frameworks/native

- keeping expensive rendering across blur cache hits (rmp22)
- renderengine: Fix the sample directions of the blur upscale passes (fuzailmansuri)

## frameworks/opt/telephony

- ProxyController: Don't retry a failed radio capability revert (chandu078)
- SST: Don't reset shutdown state on radio unavailable during device shutdown (Christian Hoffmann)

## packages/apps/Contacts

- Add a new app icon (fuzailmansuri)

## packages/apps/DeskClock

- Add a new app icon (fuzailmansuri)

## packages/apps/Dialer

- Add a new app icon (fuzailmansuri)
- Record calls automatically (fuzailmansuri)
- Add an answering machine (fuzailmansuri)
- Add new calling screens in the style of Google's Phone app (fuzailmansuri)
- Show up to 5000 calls in the history (fuzailmansuri)
- Add an option to look busy for one person (fuzailmansuri)

## packages/apps/Etar

- Add a new app icon (fuzailmansuri)

## packages/apps/ExactCalculator

- Add a new app icon (fuzailmansuri)

## packages/apps/Glimpse

- Add a new app icon (fuzailmansuri)

## packages/apps/Jelly

- Add a new app icon (fuzailmansuri)

## packages/apps/Launcher3

- Show the Google search bar on the home screen by default (fuzailmansuri)
- QuickstepBackgroundBlur: fix and protect against RenderThread crash (John Galt)
- Launcher3: Fix potential ConcurrentModificationException (Shen Lin)
- Launcher3: Fix crash in SurfaceTransactionApplier (Shen Lin)
- QuickstepAtomicAnimationFactory: Add some null checks to prevent NPEs (Ido Ben-Hur)
- Launcher3: Prevent system not responding when launcher fails to set scaling (rmp22)
- Launcher3: Return if launcher is null in notifyRecentsOfOrientation (Pranav Santhosh)
- [MemoryLeak] Deduplicate rebindCallbacks requests in LauncherModel (Fengjiang Li)
- Fix Float.NaN in FolderAnimationData when scale is zero (Wen-Chien Wang)
- Make FocusState listeners thread safe to prevent NPE (Brandon Dayauon)
- [MemoryLeak] Avoid capturing owner in completeRunnableListCallback (Fengjiang Li)
- [MemoryLeak] Fix leak of ActivityContext from stats log tasks (Fengjiang Li)
- Launcher3: Fixing stack trace cpu drain (rmp22)
- add a workaround for QuickstepModelDelegate.getContainer() crash (Dmitry Muhomor)
- Launcher3: Add blur for homescreen popup menu (Pranav Vashi)
- Fix IndexOutOfBoundsException when initiating split from items without ComponentKey (William Leshner)
- Fix ConcurrentModificationException in PopupDataProvider and DotInfo (Corp Agent sandland)
- Launcher3: Use Math.exp in SpringAnimationBuilder (John Galt)
- Launcher3: Introduce overview scrolling scale animation (LibXZR)
- Launcher3: Skip overview scale animation on tablet (PugzAreCute)
- Launcher3: fix overview scrolling scale animation (nift4)
- Launcher3: Guard overview scroll scale against null page scrolls (Akash Srivastava)
- Launcher3: Skip non-running tasks in scroll scale loops (Khargosxh18)
- Launcher3: Stop overview scroll scale from disabling TaskView scaling (Akash Srivastava)
- Launcher3: Scale overview settle duration to the remaining scroll (Akash Srivastava)
- Launcher3: Add a Clear all button and the memory in use to recents (jhonboy121)
- Launcher3: Let the user choose whether recents cards scale while scrolling (fuzailmansuri)
- Launcher3: Suggest apps without a system prediction service (fuzailmansuri)
- Launcher3: Follow the blur settings (fuzailmansuri)
- Launcher3: Add At a Glance to the home screen (fuzailmansuri)

## packages/apps/Recorder

- Add a new app icon (fuzailmansuri)

## packages/apps/Settings

- [Settings] Fix memory leak in WepNetworksPreferenceController (Weng Su)
- Fix sample sound playing issue when scrolling sound screen (Mill Chen)
- Fix preferred network type list not refreshing on 2G toggle change (naznia)
- Add the Dynamic Island settings (Saikiran)
- Add settings for device spoofing and for apps that may not use Play Integrity (Ashwin Devi Srinivasan)
- Add the Android 13 Quick Settings page (fuzailmansuri)
- Add a page for the look of the blur (fuzailmansuri)
- Add the theme color page and the adaptive colors switch (fuzailmansuri)
- Add the system emoji picker (fuzailmansuri)
- Put our additions on one Pokedex page (fuzailmansuri)
- Notice ROM updates by the build date (fuzailmansuri)

## packages/apps/Twelve

- Add a new app icon (fuzailmansuri)

## packages/services/OmniJaws

- 09xx patches: changes made directly in the tree, one per feature

## packages/services/Telecomm

- Let the Phone app answer calls with a message (fuzailmansuri)

## packages/services/Telephony

- Notice ROM updates by the build date (fuzailmansuri)

## vendor/lineage

- release: Enable the SystemUI scene_container flag in cp2a (fuzailmansuri)
- release: Enable blur on more surfaces and lockscreen blur flags in cp2a (fuzailmansuri)
- Add the weather service for At a Glance (fuzailmansuri)
- overlay: Keep 2000 calls per SIM in the call history (fuzailmansuri)
- init: Create the folder of the custom emoji font (fuzailmansuri)
- config: Start with the Standard display colors (fuzailmansuri)
- Add the lock screen clocks of the Pixel (fuzailmansuri)

## vendor/pixel/gms

- Choose the default apps, wallpaper and memory tuning (fuzailmansuri)
- Turn off Google AI services, the default assistant and usage extras (fuzailmansuri)
