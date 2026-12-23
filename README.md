# Custos
> Tulit ergo Dominus Deus hominem et posuit eum in paradiso voluptatis ut operaretur et custodiret illum

Custos is a manager for Minecraft modpacks, with patches. Because sometimes you want to play GregTech, but not like that.

## Lifecycle
1. Configure.

Custos reads in the name of the server.
If it lacks a directory, one is made.
```
.
├── custos.properties
└── scientia
    ├── forge.jar
    ├── mods
    └── you get the idea
```
```properties
serverName=O.H.I.O. Restricted Access Zone
serverLocation=scientia
```

2. Verify server files.

Custos stores all relevant files in `.custos/`.
- Download a base archive. This archive is in `.minecraft` form; others may be added later.
```properties
basePackage=https://github.com/GTNewHorizons/GTNH-Daily-Builds/releases/download/daily-2026-12-23%2B914/GTNH-daily-2026-12-23+914-server-java17-26.zip
basePackage.format=.minecraft
```