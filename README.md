# Cool FM

A small retro-style internet radio app for Android, streaming Coolism Radio from coolism.net. Written in plain Java with no third-party libraries.

![screenshot](screenshot.png)

## Features

- Streams the live Coolism MP3 stream
- Plays in the background using a foreground service with a media notification
- Retro radio face plate UI with STANDBY / TUNING / ON AIR status display
- One big red power button to start and stop
- Supports Android 7.0 (API 24) and newer

## Tech notes

- Playback uses MediaPlayer against an Icecast-style MP3 stream. The semicolon in the stream URL is part of the path, do not remove it.
- Background playback runs as a foreground service with foregroundServiceType mediaPlayback, a notification channel and a STOP action in the notification.
- The UI is pure XML layouts and shape drawables, no external dependencies.

## Getting started

1. Clone the repository
2. Open it in Android Studio
3. Press Run on a device or emulator with Android 7.0 or newer
4. Or build an APK from Build > Build APK(s)

## Project structure

- app/src/main/java/com/example/coolfm/RadioService.java - foreground service, stream playback and notification
- app/src/main/java/com/example/coolfm/MainActivity.java - radio face plate screen
- app/src/main/res/layout/activity_main.xml - main layout
- app/src/main/res/drawable/ - face plate and power button drawables

## Known limitations

- No audio focus handling yet, so it plays alongside other apps
- No lock screen controls, MediaSession is not wired up yet
- No auto-reconnect when the network drops, just press the power button again

## Roadmap

- MediaSession and lock screen controls
- Audio focus handling
- Auto-reconnect
- Animated volume knob

## Credits

Stream source is Coolism Radio at coolism.net. This is a personal, non-commercial learning project and all streamed content belongs to Coolism.

Code is released under the MIT License.
