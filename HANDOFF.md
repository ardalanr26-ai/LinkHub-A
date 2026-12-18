# LinkHub - project handoff (give this file to a new Claude chat together with the two zips)

## What it is
One product, two parts. The author uses a Windows PC and an old Android 7 tablet (1920x1200). They write Kurdish (Central Kurdish / Sorani) and Arabic.
Claude cannot compile Android or Windows apps in its sandbox, so: the APK is built by GitHub Actions (ubuntu runner) and the PC exe by GitHub Actions (windows runner) or build_exe.bat.
None of the code has been run by Claude; it was only syntax-checked (javalang, py_compile, pyflakes, node --check, a fake-DOM test for the dashboard script).

## PC app: LinkHub-PC (Python 3.12, run.bat creates .venv)
- main.py            starts everything: dashboard server thread, keyboard receiver, USB loop, global hotkey, then the app window (Edge/Chrome --app).
- common.py          config.json (PIN, bt_com, deck), exe()/ips(), usb_loop (adb reverse tcp 8765+8766 for every attached device; paused while OTG mode is active).
- phone_ui.py + phone_ui.html   local UI on 127.0.0.1:8777 (stdlib http.server). Tablet tab (PIN, IPs, status), phone control via scrcpy (Mirror, Apps via --new-display/--start-app, Keyboard & Mouse via --no-video or --otg), switch hotkey (RegisterHotKey, settings.json).
- tablet_server.py + static/index.html   dashboard on port 8765 (aiohttp + websocket): Monitor (steampunk style and cyan HUD, Style button), Remote (trackpad), Display (mss screen stream + touch), Deck. Page is scaled to a fixed 1800x1000 design canvas. Android WebView opens it as http://host:8765/#pin=PIN.
- kd_receiver.py     TCP 8766 (also optional Bluetooth COM port "bt_com"): keyboard by scancode/VK, unicode text, deck commands, virtual Xbox pad (vgamepad + ViGEmBus), mouse.
- build_exe.bat, .github/workflows/build-exe.yml   PyInstaller one-file windowed LinkHub.exe (--collect-all pyautogui, vgamepad).
- Protocol (one line per command, UTF-8): AUTH <pin> -> OK/NO ; K <vk> d|u ; S <scan|0x100 ext> d|u ; T <text> ; X <command> ; G B <A,B,X,Y,LB,RB,START,BACK,LS,RS,UP,DOWN,LEFT,RIGHT,GUIDE> d|u ; G A <lx,ly,rx,ry,lt,rt> <-1000..1000> ; M M dx dy ; M B l|r|m d|u ; P (ping).
- Ports: 8765 dashboard, 8766 keyboard, 8777 local window.

## Android app: LinkHub-Android (Java, no AppCompat, minSdk 24, applicationId com.linkhub.app, package com.keydeck)
Everything is in app/src/main/java/com/keydeck/MainActivity.java:
- Link (TCP / USB via adb reverse / Bluetooth RFCOMM, PIN auth), KbView (UK ISO 84-key layout, FN numpad layer, latching modifiers, Stream Deck bar editable by long-press, volume slider/media keys, 9 themes + accent hue, EN/AR/KU layouts typed as unicode),
  GpView (customizable gamepad: buttons, sticks, D-pad, mouse-look; profiles Xbox/FPS/Racing; edit mode; hide-toolbar button), WebView dashboard (DASH button) with JS bridge "KD".
- .github/workflows/build.yml builds app-debug.apk. app/build.gradle signs with v1+v2 (Android 7 install fix). Uninstall older builds before installing a new one (debug key changes every cloud build).

## Fixed bugs worth remembering
- Duplicate HTML ids between the two dashboard styles broke the steampunk panels (renamed canvas to cgc, datalist to dlist).
- A function named run() clashed between deck actions and the server start (now serve()).
- phone_ui.py needs `import ctypes`.

## Known limits / ideas
No CPU temperature, power, voltage, fan or FPS data (Windows needs extra software such as LibreHardwareMonitor). Two separate decks (native keyboard deck on tablet, dashboard deck stored on PC). Bluetooth supports keyboard only. Gamepad driver ViGEmBus is installed through the vgamepad pip package.


## v2.2 changes (this session)
- Dashboard (PC, static/index.html): two new Monitor skins, 1920x720 design canvas, scaled like the others. Header "Style" button now cycles Kraken -> System Monitor -> Steampunk -> Cyan HUD (saved in localStorage 'lhstyle'). New "Color" button cycles 5 palettes + Auto (rotates every 7 s; saved as 'lhcol'). Palettes are CSS variables --a/--b on #kr / #sm.
  - Kraken (like the UltraKraken art): two round gauges CPU/GPU with needle dial, pill bar, 3 info boxes, 2 tabs; centre RAM, VRAM, CPU-load graph, clock. Colours: Amber, Blue, Red, Green, Purple.
  - System Monitor (like the AIDA64 5-skin art): segmented 270-degree arc gauges, RAM, Storage (2 drives), Disk I/O graph, Network, Date/Time. Colours: Violet, Amber, Green, Blue, White.
  - Animation: values ease toward targets every frame (requestAnimationFrame), needles sweep, segmented bars fill, graphs scroll smoothly, rotating dashed rings, pulsing accent lights. The loop only runs while one of these two skins is visible.
  - Element ids are unique (renamed smio/smclk/smdt to avoid the old dio/clk/sdt).
- tablet_server.py: GPU array now also carries power draw [6] and fan % [7] (None if unavailable). New background thread hw_loop reads CPU temperature [ct] and CPU power [cp] from LibreHardwareMonitor / OpenHardwareMonitor WMI if one of them is running; otherwise ct/cp are None and the skins show CPU load instead. No FPS data exists, so the FPS panels of the art were replaced by Disk I/O (System Monitor) and CPU-load graph (Kraken).
- Android (MainActivity.java): new glass HomeView is the first screen (animated colour blobs from the current theme/accent, frosted tiles Keyboard / Gamepad / Dashboard / Connect / Themes, live connection pill, clock). Back button returns to Home from any screen; keyboard top bar has a HOME key (status chip made narrower); dashboard has a Home button (JS bridge KD.home()). Helper only(View) controls which of kv/gv/wv/hv is visible. versionName 2.2.
- Untested on a real device: Java was only parse-checked with javac (symbol errors from missing android.jar are expected); the dashboard was rendered in headless Chromium with fake stats (screenshots looked right, no JS errors).


## v2.3 changes (this session)
- Dashboard skins (PC static/index.html) are now a registry (`reg(key,name,W,H,bg,palettes,build,update)`): Kraken, System Monitor, Hex HUD, Auto Dash, Cyber, Cards, Gaming Fans, Twin Rings, Neon LCD (+ old Steampunk, Cyan HUD). Each skin is built lazily into its own `#sk-<key>` div; element ids MUST be unique across all skins and the old styles (they all stay in the DOM). Palettes are `[name,a,b,(c)]` -> CSS vars --a/--b/--c; "Color" button cycles 5 palettes + Auto. Shared data layer `dat()` (tweened values), toolkit: arc/setArc, ticks/paint/paintS, hbar, dot-matrix (dmx/setDM) and seven-segment (seg7/setSeg) digits, gline/bars graphs.
- Fit to any screen: `fit()` scales the skin canvas to the page. Auto mode stretches when the aspect ratio differs by <=30%, otherwise keeps proportions; wide skins are rotated 90 degrees on a phone held upright; bars auto-hide when the page is shorter than 520px. Style picker (Style button) has Fit mode + rotate option; saved in localStorage lhstyle/lhcol/lhfit/lhrot.
- Server (tablet_server.py) also sends per-core CPU usage `pc`.
- Phone/tablet as webcam and microphone for the PC:
  - Android: MediaHub + MediaPanel in MainActivity.java (Home tile "Webcam & Mic"). Camera1 NV21 -> JPEG (480p/720p/1080p, front/back, mirror), AudioRecord 44100 Hz mono PCM16. One TCP connection to PC port 8767 (Wi-Fi host or 127.0.0.1 over USB adb reverse). Streams only while the app is in the foreground (onStop stops everything). Manifest: CAMERA, RECORD_AUDIO.
  - PC: media_server.py (port 8767, started in main.py, port also added to the adb reverse list). Protocol: line `AUTH <pin>` -> OK/NO, then packets [type 1 byte][length 4 bytes big-endian][payload]; `V` payload = [rotation 0-3 x90 clockwise][mirror 0/1][JPEG]; `A` payload = PCM16 mono 44100 Hz. Video goes to OBS Virtual Camera through pyvirtualcam (cover-fit to 640x480 / 1280x720 / 1920x1080); audio goes to a virtual cable device (VB-CABLE "CABLE Input", chosen automatically or in the PC window) so apps use "CABLE Output" as microphone. Local window page "Webcam & Mic" (phone_ui.html) shows status, live preview, mic level and settings; API: GET /api/media, GET /api/media/frame, POST /api/media_cfg.
  - New Python packages: numpy, pyvirtualcam, sounddevice (requirements.txt, build_exe.bat and build-exe.yml updated with --collect-all pyvirtualcam sounddevice _sounddevice_data).
  - Needs on the PC (free, installed once by the user): OBS Studio (provides the virtual camera driver) and VB-CABLE (virtual microphone). Without them LinkHub still runs; the Webcam & Mic page explains what is missing.
- Tested here: dashboard rendered in headless Chromium at tablet/phone sizes with fake stats (no JS errors, no duplicate ids); media server tested with a fake phone client (auth, rotation, mirror, audio buffer, cleanup) using stub pyvirtualcam/sounddevice; Java only parse-checked (javac, missing android.jar). NOT tested on real hardware: the Android camera/mic code, OBS Virtual Camera, VB-CABLE.
- Known limits: no FPS, motherboard temperature or fan RPM data (the skins show other values in those places); CPU temperature/power only with LibreHardwareMonitor or OpenHardwareMonitor running; camera/mic stop when the app goes to the background (would need a foreground service).

## v2.4 fixes (from the first real-device test)
- Dashboard: text that can be long (CPU/GPU/host names, hub values, process names) now shrinks to fit via `data-mw` max widths (table MWS in index.html, applied after a skin is built; `st()` does the measuring with getComputedTextLength). Gaming Fans hub shows cores/threads when the PC has no CPU temperature sensor. Screen-fit setting stored under a new key `lhfit2`; Auto stretches only when the aspect ratio differs by <=20%, otherwise keeps proportions (wide 1920x720 skins are letterboxed on 16:10 tablets; use Style > Stretch if wanted).
- Android webcam froze after the first frame: the dummy SurfaceTexture given to Camera was garbage collected. Now kept in a field and released in stopCam(); a watchdog restarts the camera if no frame arrives for 3.5 s.
- PC -> phone status: media_server sends `INFO <text>` lines every second (missing packages, OBS / VB-CABLE problems); the phone shows them as "PC says: ..." in the Webcam & Mic screen. Audio output opened as stereo (mono duplicated) for better driver compatibility.
