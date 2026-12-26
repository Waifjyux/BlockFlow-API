# Testing

BlockFlow is a beta, and there will be bugs I have not found yet. This page shows what I test, how it went, and what I do **not** test. If you are
looking for speed and memory, see [BENCHMARKS.md](BENCHMARKS.md).

| | |
|---|---|
| Tests without a server | **269**, all passed |
| Tests on real servers | **112 checks on each of 13 Paper servers, 111 on each of 7 Folia servers**, all passed |
| Minecraft versions | **1.21.5 to 26.4.1** (13 versions) |
| Server software | Paper (13 versions) and Folia (7 versions) |
| Played by hand in the game | Paper 1.21.5, Folia 1.21.5, Paper 1.21.11, Folia 26.3 |

State: December 26, 2026, version 0.1.1-beta.

## Tests without a server

These run every time I build the plugins. If one fails, there is no build.

| Part | Tests | What they check, for example |
|---|---|---|
| Core | 195 | Loading and saving files, movement, stages, flows, undo, login, https |
| Placing flows and editor plugin | 14 | Saved places, setup pages |
| Editor in the browser | 60 | The same movement as in the plugin, paths, shapes, tools |

- Four more tests of the core are skipped in a normal build. They need the internet or extra files.
- The core tests run twice, with the oldest and the newest version of the math library that supported servers bring along.
  Older versions contain a bug that twisted blocks.
- Some tests act like the player's game and move the blocks frame by frame. They fail if a block ends up too far from where it should be.

## Tests on real servers

A program starts a server and lets two simulated players join. They walk around, click things, pay, die and use the editor. Meanwhile the program
checks what the server sends them about the blocks.

| Server | Versions | Result |
|---|---|---|
| Paper | 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 | 112 of 112 on each |
| Folia | 1.21.5, 1.21.6, 1.21.8, 1.21.11, 26.1.2, 26.2, 26.3 | 111 of 111 on each |

The server logs had no errors either.

To be exact: Paper 1.21.9, 1.21.10 and 26.1.1 failed 2 to 4 checks in the first run, with four servers at once on my PC. I repeated these three one at a
time, and they passed. Most likely the PC could not keep up, but I did not prove it.

On Folia, one check is left out because it is not possible there. I also ran six of the versions on two Linux servers, without errors.

**What is checked:**

| Area | Examples |
|---|---|
| Coming and going | Far away and back, the Nether and back, dying, leaving the server and joining again: everything is visible again, nothing is there twice, nothing is left behind |
| Animations | They appear for everyone, move, play their sounds and particles, and disappear when they are stopped |
| Switching animations | Every block of a model with 343 blocks is where it belongs, on a smooth connection and on one that stutters |
| Flows | Clicks, paying, rewards, redstone, signals, teleporting, commands, an own flow for each player |
| Editor | Login, changing blocks, undo, live preview, build tool, saving, export. Leaving the game closes the editor at once |
| Reloading | `/bf reload` and `/bfp reload` while players are online |
| Many blocks | 600 moving blocks with two players. The [benchmarks](BENCHMARKS.md) go up to 327,632 blocks and 200 players |
| Packets | No update for a block that is already gone, no block added twice |

## Tests in the real game

Since 0.1.1-beta, the game does not draw blocks that stand still behind the player. For that, it has to know how big they are. If that were wrong,
blocks would vanish at the edge of the screen. So a small mod in the real game compared the size with the real place of every block, in every frame,
while the animations of the example projects played: without performance mods, with Sodium and with shaders. No block stuck out.

## Played by hand

A program cannot tell whether something looks smooth or sounds right, so I also play it myself: the example projects, flying far away and back, the
Nether, the editor and 600 moving blocks.

That was necessary. I found several glitches that no test had noticed, for example feathers of the angel that were turned the wrong way. I fixed them
and added tests, so they do not come back unnoticed.

## Not tested

- **Many real players.** The benchmarks only use simulated ones, up to 200.
- **Weeks of running** on a real server.
- **Frames per second** on different PCs. I [measured them](BENCHMARKS.md#frames-per-second) on mine only.
- **Every version by hand.** Only the four servers named above.
- **Spigot, Purpur** and others. Only Paper and Folia are supported.

Found something? [Open an issue](https://github.com/Waifjyux/BlockFlow-API/issues/new/choose).
