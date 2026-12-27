# Custos
> Tulit ergo Dominus Deus hominem et posuit eum in paradiso voluptatis ut operaretur et custodiret illum

Custos is a manager for Minecraft modpacks, with patches. 
Because sometimes you want to play GregTech, but not like that.

### License
GPL but I can't be bothered to stick the actual notice in here rn

# Lifecycle
## 1. Configure.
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

### 2. Verify server files.
Custos stores all relevant files in `.custos/`.
- Download a base archive. This archive is in `.minecraft` form; others may be added later.
```properties
basePackage=https://github.com/GTNewHorizons/GTNH-Daily-Builds/releases/download/daily-2026-12-23%2B914/GTNH-daily-2026-12-23+914-server-java17-26.zip
basePackage.format=.minecraft
basePackage.hash=sha256:a3e65c190fdad540b21f2955b648f0a3a7ab771675f8b8de57a7f472fc216b53
```
- Verify the hash. Duh. We don't trust the server!

### 3. Install server files.
Custos applies all installations mostly declaratively - the same config should generally produce the same output.
However, some files are reuired for server state, such as whitelists.
Custos maintains these in two ways:
- Declarative copies. 
  For example, you may be able to specify "Notch is whitelisted" declaratively. 
  This is more difficult, and reuires custom support for each type of file specified in this manner.
- Stateful exceptions.
  This is much easier to implement - simply `.custosignore` files you wish to be preserved.
  Note that this does NOT prevent other components from being written over them!
  Custos treats these files as least priority - since they're not actually specified, they're simply left in place to be overwritten or mangled by any other process.
  YMMV, but it *should* work for basic things like rendered Dynmap sections, backups, or the world folder.
  Also note that Custos will not silently replace an ignored directory with a file, or vice-versa.

### 4. Install overlays.
Finally, the *intended* point of Custos.
Custos can apply an overlay to the base package. 
Each overlay is specified with a key like
```properties
overlays.000-omni=omni-nh-1.0.0.zip
overlays.000-omni.format=.minecraft
overlays.000-omni.hash=sha256:532ff10b82e79acc7d92d9c55aaa7c344706283eaf69ce5e90e836f2e1a2d1b7
```
Note that the leading three numbers are optional - overlays are ordered alphabetically, so an easy way to order them is by just prefixing them with numbers.

Overlays are normal archives.
They get unpacked into the directory erasing older files.
They can also *remove* files, by including a .custosremove file.
`.custosremove` is applied *before* files are unpacked; it is an error if it attempts to delete a file that is present or mutated in the archive.
If you want to replace a file, just include it normally; if you want to mutate one, why would you delete it first?
However, removing a file that isn't present is *not* an error, it just doesn't do anything.

Sometimes you want more complex mutations (TODO).
If a file ends in `.custos`, it is interpreted as a mutation of the equivalent base file - i.e. `foo.cfg.custos` is a mutation of `foo.custos`.
If the base file does not exist, it is an error.
If the base file is also included in the archive, it is an error - replace *or* mutate it, not both.
`.custos` files have a custom format, typically similar to the format of the patched file.
Each patched format needs code support; it is not automatic.

# On `.custosignore`
It's not necessarily as comprehensive as the famous `.gitignore`.
Supported rules:
- Blank lines ignored
- \# starts comments. Escape the first one with a backslash if you actually want \# in the file name.
- Trailing spaces are ignored unless escaped.
Note that it does *not* support any-level matching yet. 
That is, `foo` will not match anything but `server root/foo`.

# On `.custosremove`
For simplicity's sake, this is merely a list of files and directories to delete, one per line.
Blank lines are ignored.

# On formats
The only supported format right now is `.minecraft`.
I hope to change this in the future.
Technically, the format doesn't have to be linked to the container... but right now Custos only handles ZIP files.

Custos does not necessarily care about the difference between client and server archives.
Most likely, the final workflow would simply compose of sticking different overlays for a client and server on top of a base package.

### `.minecraft`
This is simply a `.minecraft` folder.
What were you expecting?
```
scientia/
├── config/
├── mods/
├── forge-1.7.10-10.13.4.1614-1.7.10-universal.jar
├── minecraft_server.1.7.10.jar
├── server.properties
└── whitelist.json
```
You get the idea.