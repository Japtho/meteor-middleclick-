# Meteor Macro

A Meteor Client addon for configurable Minecraft actions, chat commands and messages. Actions can be run in sequence with middle-click or individually with custom keybinds.

## Features

- Configure up to eight action slots.
- Run actions in sequence with middle-click, or bind each slot to its own key.
- Configure a separate delay duration for every Delay slot.
- Use item actions, elytra equipment actions, SwapTo, friend toggling and chat commands.
- Replace supported placeholders such as `%player%`, `%entity%`, `%uuid%`, `%coords%`, `%dimension%` and `%health%`.
- Optional inventory search, swap-back, sneak requirement, Creative restriction, cooldown and notifications.

## Build

Requires JDK 25.

Run:

```powershell
.\gradlew.bat build
```

The addon JAR is written to `build/libs/`.

## Minecraft / Meteor version

Minecraft 26.1.2, Fabric Loader 0.19.2, Meteor Client 26.1.2.
