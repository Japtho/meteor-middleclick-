# MiddleClick+

A Meteor Client addon for configurable actions when middle-clicking players.

## Features

- Run an unlimited list of commands or chat messages on a player.
- Replace `%player%` or `%name%` with the clicked player's username.
- Replace `%uuid%` with the clicked player's UUID.
- Copy the clicked player's username.
- Add, remove, or toggle players in Meteor's friend list.
- Configure message presets and cycle through them or choose randomly.
- Ignore existing friends, require sneak, disable in Creative, and configure a cooldown.
- Optional action notifications.

## Build

Requires JDK 25.

Run:

```powershell
.gradlew.bat build
```

The addon JAR is written to `build/libs/`.

## Minecraft / Meteor version

Minecraft 26.1.2, Fabric Loader 0.19.2, Meteor Client 26.1.2.
