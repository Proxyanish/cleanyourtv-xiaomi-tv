# Home TV layout for a Xiaomi TV

This repository is [cleanyourtv](https://github.com/Gathin23/cleanyourtv) with one finished Home
screen layout already filled in, so that it can be put on a Xiaomi TV (Mi TV, Xiaomi TV, Redmi TV or
Mi Box) exactly as it runs on the Bell Streamer it was made on. It has not been run on a Xiaomi TV
yet.

**To use it:** clone the repository, open the folder in Claude Code and paste the prompt in
[PROMPT.md](PROMPT.md). Claude asks for the TV's IP address and does the rest.

## The layout

| Part | What it shows |
|---|---|
| Greeting | "Good morning / afternoon / evening, Anish" above the clock |
| Credit line | "UI designed by Mr. Anish Luitel", top right |
| Weather line | Under the clock, for Toronto (43.65, -79.38) |
| Dates, top right | Large Nepali date; then "Nepal · Mangsir 22, 2083 BS"; then "Canada · Monday, December 7, 2026" |
| Dock | YouTube, Netflix, iMPlayer, CP24, Prime Video |
| App grid | Five columns |
| Hidden tiles | Crave, Spotify, TiviMate, IPTV Player, MaxTV |
| Wallpaper | Hummingbird at fuchsia flowers, dimmed 25%, glass dock |
| Screensaver | Photo screensaver add-on |

The Nepali date follows Nepal time (Asia/Kathmandu) and the English date follows the TV's own time
zone, so the two can be a day apart. Set the TV's time zone to Toronto for the "Canada" line to be
right.

## Add-ons

Nepali Calendar (full screen, same "Nepal" and "Canada" labels), Panchang, World Clock (Local and
Kathmandu), Weather, Photo screensaver, Sleep timer, Bluetooth connect (reconnects to a speaker named
"Room speaker"), Headphones, and the CP24 tile.

The CP24 tile opens the channel inside the Bell Fibe TV app. On a TV without that app the tile is
left out.

## Where the values are

| What | File |
|---|---|
| Greeting, credit line, dock, columns, hidden tiles, date label, weather place | `launcher/app/src/main/res/values/config.xml` |
| Wallpaper and theme | `xiaomi-tv/theme/` |
| "Canada" label in the full-screen calendar | `addons/nepali-calendar/app/src/main/res/values/strings.xml` |
| World Clock's first clocks | `addons/world-clock/.../ClockModel.java` (`DEFAULTS`) |
| Speaker to reconnect | `addons/bluetooth-connect/app/src/main/res/values/strings.xml` |

## What differs from the Bell Streamer

- The debloat list comes from this repository's notes for the exact Xiaomi model
  (`examples/xiaomi-*`, `docs/devices/xiaomi-*`), not from the Bell list.
- On most Xiaomi sets the new Home takes the Home button directly. Some sticks and China-market sets
  need a switch named in their note.
- Everything is switched off, never uninstalled, and `tools\restore.ps1` with the same list undoes it.
