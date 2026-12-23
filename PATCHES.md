# What is in patches/

Written by collect.py. Every commit keeps its author inside its patch file.

## build/soong

- 09xx patches: changes made directly in the tree, one per feature

## device/lineage/sepolicy

- sepolicy: Label Play Integrity staging and DroidGuard overrides [5/7] (Ashwin Devi Srinivasan, Pranav Vashi, sidharthify)
- 09xx patches: changes made directly in the tree, one per feature

## device/nothing/asteroids

- asteroids: Add our boot animation (fuzailmansuri)
- asteroids: Add the Boosted colour mode (fuzailmansuri)
- asteroids: Add our wallpaper (fuzailmansuri)

## external/GrapheneMessaging

- Messaging: Name the module GrapheneMessaging and replace the Lineage app (fuzailmansuri)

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
- DynamicIsland [1/7]: Add Settings.System keys and state repository (Saikiran, Ghosuto)
- DynamicIsland [2/7]: Add StatusBarIsland hooks, IslandChipClaims, and call filter (Saikiran, Ghosuto)
- DynamicIsland [3/7]: Port islandevents data sources (Ghosuto, redducc, Saikiran)
- DynamicIsland [4/7]: Add island drawables, strings, and minimal glass helpers (Ghosuto, grepfox, TwistedVision518, Saikiran)
- DynamicIsland [5/7]: Port quickactions popups, binder, and 6 chip providers (Ghosuto, Saikiran, grepfox, redducc, TwistedVision518)
- DynamicIsland [6/7]: Port media chip, cards, seekbars, and Dagger bindings (Ghosuto, grepfox, Saikiran, redducc, TwistedVision518)
- DynamicIsland: Unify motion with iOS-inspired spring physics (fuzailmansuri)
- DynamicIsland: Polish continuous corners, rubber-band drag, and rolling digits (fuzailmansuri)
- DynamicIsland: Add companion bubble and haptics toggles, enable lockscreen by default (fuzailmansuri)
- QS/LiquidGlass: Port light shaders, ColorOS split tiles, and Lottie assets (redducc, Saikiran, Ghosuto)
- QS: Wire QsPanels hook and styled QS composables into SystemUI (Saikiran, redducc, Ghosuto)
- QS: Port Penguin, Harmony, MyUI, OneUI, and Lunaris QS styles and editors (redducc, Saikiran, Ghosuto)
- QS: Add missing Penguin helpers, glass blur locals, and string resources (Saikiran, redducc)
- QS: Provide LocalQsPanels/LocalQsPanelStyle in QuickSettingsScene and unhide OneUI/Lunaris (fuzailmansuri)
- SystemUI: Wire QuickSettingsShadeOverlay and fix Penguin QS editor bugs (fuzailmansuri)
- Add the Dynamic Island (Ghosuto)
- Add the Liquid Glass and ported Quick Settings styles (Saikiran)
- Quick Settings: Stop the bounce at the end of a pull (fuzailmansuri)
- Quick Settings: Drag sliders the right way in right-to-left languages (fuzailmansuri)
- Add the Chrome Quick Settings style (fuzailmansuri)
- spoof: Port Play Integrity spoofing with appcompat overrides from PixelOS [1/7,4/7] (Ashwin Devi Srinivasan, Pranav Vashi, sidharthify)
- Add Play Integrity settings (fuzailmansuri)
- SystemUI: Backport selected Neoteric-OS UI, color, and media perf fixes (rbnj, HELLBOY017)
- SystemUI: Add more blur support in system (Ghosuto)
- core: AxDialogBlurController: Add toggle for dialog and toast blur (Joey)
- core: Exclude selected apps from automatic dialog and toast blur (Ghosuto)
- core: Dispatch customization updates on view looper from dialog blur (Ghosuto)
- core: Introduce blur tint and rim customization (Ghosuto)
- BackgroundBlurDrawable: Skip the resend before the first blur frame (Saikiran)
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
- 09xx patches: changes made directly in the tree, one per feature

## frameworks/native

- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/Contacts

- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/DeskClock

- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/Dialer

- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/Etar

- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/ExactCalculator

- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/Glimpse

- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/Jelly

- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/Launcher3

- Show the Google search bar on the home screen by default (fuzailmansuri)
- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/Recorder

- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/Settings

- Choose the default apps, wallpaper and memory tuning (fuzailmansuri)
- DynamicIsland [7/7]: Add Dynamic Island settings UI (Saikiran, Ghosuto, grepfox)
- Settings: Add Dynamic Island companion bubble and haptics toggles (fuzailmansuri)
- Settings: Add Liquid Glass and split QS style page (Ghosuto, Saikiran, redducc, Joey)
- Settings: Expose OneUI and Lunaris in QS panel style picker (fuzailmansuri)
- Settings: Port Play Integrity spoofing controls from PixelOS [2/7] (Ashwin Devi Srinivasan, Frost)
- Add the Chrome Quick Settings style (fuzailmansuri)
- Add Play Integrity settings (fuzailmansuri)
- Settings: Put all ROM additions on one Pokedex page (fuzailmansuri)
- 09xx patches: changes made directly in the tree, one per feature

## packages/apps/Twelve

- 09xx patches: changes made directly in the tree, one per feature

## packages/services/OmniJaws

- 09xx patches: changes made directly in the tree, one per feature

## packages/services/Telecomm

- 09xx patches: changes made directly in the tree, one per feature

## vendor/lineage

- release: Enable SystemUI scene_container and dual_shade flags in cp2a (fuzailmansuri)
- release: Enable blur on more surfaces and lockscreen blur flags in cp2a (fuzailmansuri)
- 09xx patches: changes made directly in the tree, one per feature

## vendor/pixel/gms

- Choose the default apps, wallpaper and memory tuning (fuzailmansuri)
- Turn off Google AI services, the default assistant and usage extras (fuzailmansuri)
