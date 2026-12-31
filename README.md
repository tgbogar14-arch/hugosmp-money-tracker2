# HugoSMP Money Tracker — Prototype 0.1.0

Client-side Fabric project for Minecraft 26.3. It listens to visible game-chat messages, parses dated signed money-log rows, stores unique transactions locally, and opens a first dashboard with **O** (the key is registered in Minecraft Controls).

## What this first prototype does

- Reads visible chat messages matching the dated transaction-row shape from the supplied HugoSMP screenshot.
- Uses `+` as income and `-` as expense.
- Stores rows in `config/hugosmp-money-tracker.log` and ignores exact duplicates.
- Shows today's totals and net profit in a basic in-game screen.
- The key mapping can be rebound under Options → Controls.

## Not implemented yet / important limitations

- It does **not** automatically issue `/money log` or `/bal log`, paginate through old history, or claim to scan all 1,138 pages. The server's page-navigation syntax and any command restrictions need to be verified first. This prototype only records log rows that actually arrive in the client chat.
- The sidebar/leaderboard in the supplied second screenshot is a custom HugoSMP HUD. This prototype does not yet extract those HUD values. We need to verify whether the values are exposed as vanilla scoreboard/team data or rendered by a server/resource-pack HUD before implementing a reliable reader.
- The parser is based on the two screenshots and may need a small adjustment if the exact chat text differs from the visible formatting.
- This is a development prototype, not a tested release JAR.

## Build

Minecraft 26.3 uses Java 25. Fabric's 26.3 setup uses the non-remapping Loom plugin. This project pins Fabric Loom 1.18.2, Gradle 9.7.1, Fabric Loader 0.19.5, and Fabric API 0.170.0+26.3.

With JDK 25 and Gradle 9.7.1 installed:

```bash
gradle build
```

The resulting mod JAR will be in `build/libs/`.

Install the JAR in the `mods` folder of the NoRisk Minecraft 26.3 Fabric profile. Fabric API must also be installed.

## Example row shape

`[31.12.26] [13:43] Auktionshaus <player> - +$372.400`

The source name and player field are retained as metadata. Amounts use dots as thousands separators, as in the screenshot.
