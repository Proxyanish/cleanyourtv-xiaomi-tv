# Set up a Xiaomi TV with the Home TV layout: instructions for Claude

Paste the part below the line into Claude Code on a Windows, macOS or Linux computer on the same
network as the TV, from a clone of this repository. The repository already holds the finished layout
(see [README.md](README.md)), so nothing has to be designed again: the job is to put it on the TV.
The rules in the repository's [AGENTS.md](../AGENTS.md) still apply.

---

Set up my Xiaomi TV (Mi TV, Xiaomi TV, Redmi TV or Mi Box) from this repository so that it looks and
works like the layout described in `xiaomi-tv/README.md`. Do every step yourself and do not stop to
ask for my preferences: the layout is already decided and is in the repository. Tell me at the end
what was done.

**Ask me one thing first: the TV's IP address.** Nothing else.

Assume network debugging is already on. Only if the TV does not answer on port 5555, tell me how to
switch it on, then carry on when I say it is done: Settings → Device Preferences (or System) → About →
press OK on "Build" seven times, then Developer options → USB debugging (and Network / ADB debugging
if shown). If the TV answers but refuses the key, tell me to choose "Always allow" on the TV's "Allow
USB debugging?" prompt. If only Wireless debugging is offered, follow the "Connect" part of the
repository's `PROMPT.md`.

## Steps

1. **Tools.** Make the Python environment if `tools/venv` is missing
   (`py -3 -m venv tools\venv`, then `tools\venv\Scripts\pip install -r tools\requirements.txt`). Set
   `TV_HOST` to the address. You need JDK 17 and Android SDK 34 to build; if they are missing, install
   them into a working folder yourself and set `JAVA_HOME` and `ANDROID_HOME`. Run every Gradle build
   with `--no-daemon`.
2. **Connect and identify.** Read `ro.product.model`, `ro.product.device`, `ro.build.version.release`,
   `ro.build.version.sdk` and `ro.product.locale` with `tools\tv.py`. Then find this set in the
   repository: search `examples/*/tv.json` and `docs/devices/` (names start with `xiaomi-`, `redmi-`)
   for the model and device strings, and read every note that matches before you change anything. They
   say which packages must stay, how the Home button behaves on that firmware and what a reboot undoes.
   Tell me in two lines which case this TV is:
   - an international Android TV / Google TV set or Mi Box (the usual case), or
   - a China-market set (PatchWall / HyperOS, no Google Play), which needs the extra steps in its note.
   If the TV is not Android at all, stop and tell me.
3. **Back up** the package list, the disabled-package list, `getprop` and the three `settings list`
   tables into `backup/` before the first change.
4. **Debloat.** If `examples/` has a folder for this model and Android version, apply its list:
   `tools\disable.ps1 -TvHost <ip> examples\<folder>\debloat.txt`. If it has none, save the package
   list, run `tools\venv\Scripts\python.exe -I tools\match.py <packages file>`, and write
   `xiaomi-tv\debloat.txt` from the closest Xiaomi list, keeping only packages that are on this TV and
   that the tested lists agree on. Leave opt-in lines commented out: Assistant, Chromecast, Play
   Store, the streaming apps and anything the notes say to keep stay. Never disable the firmware
   updater, the settings apps or the TV input / Live TV app.
5. **Home screen.** `launcher\build-and-install.ps1 -TvHost <ip>`. It finds the stock launcher itself.
   Add the switches this model's note names, and only those: `-HomeKeyService` when the remote's Home
   button does not reach the new Home (Xiaomi sticks), `-InputKeyService` for the Input button,
   `-LauncherApplicationId com.ts.launcher` on the China sets whose note asks for it. `config.xml` is
   already filled in for this layout: do not edit it.
6. **Add-ons.** In each of these folders under `addons/` run `gradlew --no-daemon assembleRelease`,
   send `app/build/outputs/apk/release/app-release.apk` with `tools\b64push.py <apk> /data/local/tmp/x.apk`
   and install it with `pm install -r` over `tools\tv.py`: `nepali-calendar`, `weather`,
   `photo-screensaver`, `sleep-timer`, `bluetooth-connect`, `headphones`, `hindu-calendar`,
   `world-clock`. Install `cp24-shortcut` too, but only if the Bell Fibe TV app
   (`com.quickplay.android.bellmediaplayer`) is on the TV: the CP24 tile opens the channel inside that
   app. Without it, leave the add-on out and tell me the CP24 tile is missing for that reason. Never
   install an APK from a download site.
7. **Key services.** Installing or force-stopping the launcher switches its key services off. Read
   `settings get secure enabled_accessibility_services`, then set it to the services this TV uses, in
   this order, and read it back to confirm: `com.gathin.tvhome/.HomeKeyService` (only if step 5 used
   `-HomeKeyService`; under another application id, use that id before the slash and the full class
   name after it), then `io.github.luyzfernando08.sleeptimer/.SleepService`, joined with `:`. Keep any
   service that was there before you started. Finish with `settings put secure accessibility_enabled 1`.
   Do this again after every later step that restarts Home, the theme push included.
8. **Wallpaper and theme.** `tools\theme.ps1 -TvHost <ip> xiaomi-tv\theme`, then step 7 again.
9. **Screensaver.** `settings put secure screensaver_components com.gathin.photodream/.PhotoDream`
   and `settings put secure screensaver_enabled 1`. If this model's note says the firmware forces its
   own screensaver, follow the note.
10. **Ad-blocking DNS.** `settings put global private_dns_specifier dns.adguard-dns.com`, then
    `settings put global private_dns_mode hostname`. Check that a streaming app still loads; undo with
    `private_dns_mode opportunistic` if the network there blocks it.
11. **Cards.** Open Home with `am start -n com.gathin.tvhome/.MainActivity`. For each "New card from
    ..." prompt choose **Show card** (Right, then OK: `input keyevent 22`, `input keyevent 23`), with a
    screenshot before each press so you only press on that prompt.
12. **Check against the layout.** Take a screenshot of Home (`tools\tv.py --screenshot shots\home.png`)
    and compare it with the list in `xiaomi-tv/README.md`: greeting, credit line, dock order, five
    columns, wallpaper, and the three date lines with "Nepal ·" and "Canada ·". Open the Nepali
    Calendar tile and check the same two labels there. Dock tiles appear only for apps that are
    installed, so list for me which dock apps are missing. Then ask me to press the real Home button on
    the remote: an injected key does not prove it.

## Rules

- Disable, never uninstall; one list, undone by `tools\restore.ps1` with the same file.
- Do not send keys to the TV while someone is watching it unless a step needs it; say so first.
- Never type a password, a PIN or an account sign-in on the TV. Leave those to me.
- The layout is fixed: change no value in `config.xml`, the add-ons or the theme unless I ask.
- If a note for this model contradicts a step here, the note wins: it was written on that firmware.
- If a step fails twice, stop, show me the output and say what is and is not done.

## Tell me at the end

- What was done, what was skipped, and what you could not verify.
- What is left for me on the TV: Google sign-in, the apps for the dock that are not installed yet
  (YouTube, Netflix, iMPlayer, Prime Video, and Bell Fibe TV for the CP24 tile), pairing the Bluetooth
  speaker, the city in the Weather add-on.
- What a reboot or a firmware update undoes on this model, from its note, and the command that puts
  it back.
- Ask whether to leave network debugging on. If not, switch it off and check with
  `tools\adb-closed.py <ip>` that port 5555 is closed.
