# Benchmarks

I wanted to know how many animations a server can handle, so I let BlockFlow play more and more of them and measured what happened. The players
were simulated: a program that joins the server like a real player, but draws nothing. Only the [frames per second](#frames-per-second) come from
the real game.

This page is about speed, memory and network traffic. If you want to know how I look for bugs, and what I do **not** test, see [TESTING.md](TESTING.md).

A Minecraft server does its work in ticks, 20 per second. Each tick can take up to 50 milliseconds (ms). If it takes longer, the game lags.
So what matters is how much of these 50 ms the animations use.

## In short

| Test | Result | What that means |
|---|---|---|
| 100 animated loot crates at once (16,382 blocks) | **0.4 ms** more per tick | **Less than 1 %** of the time a tick has |
| 12,000 blocks that all move at once | **0.9 ms** per tick | **About 2 %** |
| 2,000 animated loot crates at once (327,632 blocks) | **8.8 ms** per tick | Less than a fifth. The server **still ran at 20 ticks per second** |
| All 5 example projects on screen, 1080p | **about 300 FPS**, 136 with shaders | One or a few animations hardly matter for the players |
| 100 animated loot crates on screen, 1080p | **31 FPS**, 12 with shaders | The server can take far more than the game of the players |
| 20 projects loaded | **67 MB** of memory | Of that, 16 MB are the plugins themselves |
| An angel of 385 blocks that floats calmly | **32 updates** per second for each player | Updating everything that moves in every tick would take **5,127** |
| A drone of 103 blocks that flies loops | 1,522 updates per second for each player | Here every tick would take 2,848, so it only saves about half |

The crates play their calm `idle` animation, with two players nearby. Wilder animations take more time: 50 drones need about three times as long as
50 crates.

These are the numbers of my PC, which is fast. On a small rented server with 2 cores, 100 crates take **2.5 ms** more per tick instead of 0.4.
More about that under [on other servers](#on-other-servers).

## Why it works this way

- **The calculating happens first.** When a project is loaded, BlockFlow works out every movement. While an animation plays, it only looks up what
  to send next. That costs some memory instead.
- **The player's game does the moving.** Minecraft can move a block smoothly from one place to another by itself, but only in a straight line.
  So BlockFlow cuts curves into straight pieces and sends one update for each piece.
- **Nothing is sent for blocks that stand still.** The angel sends nothing while it is a statue.
- **The blocks are no entities on the server.** They only exist in the game of the players.

## Server load

This is the time for a whole tick, including everything else the server does. I measured three times and took the average. The three runs were at
most 0.07 ms apart. The crates play `idle`, and two players are nearby.

| Playing | Blocks | Average | 99 % of ticks below | Slowest tick |
|---|---|---|---|---|
| Nothing | 0 | 0.41 ms | 0.9 ms | 1.4 ms |
| 1 loot crate | 163 | 0.37 ms | 0.9 ms | 1.3 ms |
| 10 loot crates | 1,638 | 0.39 ms | 0.9 ms | 1.4 ms |
| 25 loot crates | 4,095 | 0.45 ms | 1.1 ms | 9.0 ms |
| 50 loot crates | 8,190 | 0.55 ms | 1.1 ms | 2.1 ms |
| **100 loot crates** | **16,382** | **0.81 ms** | 1.6 ms | 4.4 ms |
| 100 loot crates, nobody near | 16,382 | 0.29 ms | 0.5 ms | 0.7 ms |

One crate looks faster than no crate at all. The same goes for the crates that nobody is near. That is not real,
differences of about 0.1 ms are just noise.

So crates that nobody is near cost practically nothing. The server only remembers how far they are and works out the rest when somebody comes back.
Before 0.1.1-beta they took almost as much time as crates that somebody watches.

### More players

The same 600 blocks, always moving, with more and more players around them:

| Players watching | Average | 99 % of ticks below | Network threads, in % of one core |
|---|---|---|---|
| 2 | 0.32 ms | 1.1 ms | 1 % |
| 10 | 0.51 ms | 1.6 ms | 8 % |
| 25 | 0.57 ms | 1.2 ms | 18 % |
| **50** | **0.81 ms** | 1.6 ms | 39 % |
| 50, nothing playing | 0.75 ms | 1.2 ms | 3 % |

The time per tick grows mostly because of the players themselves: 50 players without any animation take about as long. Sending the updates happens on
other threads, and there you can see the difference.

### Far too much

Here I tried amounts nobody would build. I measured each of them once, with two players unless the row says otherwise.

| Playing | Blocks | Average | 99 % of ticks below | Slowest tick |
|---|---|---|---|---|
| 250 loot crates | 40,952 | 1.5 ms | 2.4 ms | 7.1 ms |
| 500 loot crates | 81,908 | 2.5 ms | 4.1 ms | 6.6 ms |
| 1,000 loot crates | 163,808 | 4.5 ms | 7.3 ms | 8.2 ms |
| **2,000 loot crates** | **327,632** | **8.8 ms** | 13.5 ms | 20.1 ms |
| 100 steam engines | 50,100 | 2.8 ms | 4.3 ms | 8.8 ms |
| 3,000 moving blocks | 3,000 | 0.5 ms | 2.4 ms | 8.7 ms |
| 6,000 moving blocks | 6,000 | 0.6 ms | 4.7 ms | 11.4 ms |
| **12,000 moving blocks** | **12,000** | **0.9 ms** | 4.0 ms | 23.1 ms |
| 600 moving blocks, 100 players | 600 | 1.5 ms | 3.0 ms | 9.3 ms |
| 600 moving blocks, 200 players | 600 | 3.2 ms | 6.1 ms | 9.3 ms |
| Nothing, 200 players | 0 | 3.0 ms | 4.7 ms | 5.5 ms |

The server coped with all of it, but **your players would not.** With 2,000 crates, each of them has to download 17 MB per second (about 137 Mbit/s),
and their game has to draw more than 300,000 blocks. It would most likely stutter badly.

### On other servers

My PC is fast, so I ran the same on two more machines: a virtual server with 8 cores of an Intel Core i5-13600K and 31 GB of memory, and a small
rented server with 2 cores of an AMD EPYC (Rome) and 4 GB of memory. Average time per tick, in brackets the time that 99 % of the ticks stay below:

| Playing | My PC | Virtual server, 8 cores | Small rented server, 2 cores |
|---|---|---|---|
| Nothing | 0.41 ms (0.9) | 0.23 ms (0.6) | 1.03 ms (2.8) |
| 10 loot crates | 0.39 ms (0.9) | 0.24 ms (0.8) | 1.24 ms (4.8) |
| 50 loot crates | 0.55 ms (1.1) | 0.39 ms (1.1) | 2.06 ms (7.2) |
| **100 loot crates** | **0.81 ms** (1.6) | **0.62 ms** (1.4) | **3.48 ms** (11.7) |
| 100 loot crates, nobody near | 0.29 ms (0.5) | 0.15 ms (0.4) | 0.85 ms (2.9) |
| Nothing, 50 players | 0.75 ms (1.2) | 0.48 ms (1.0) | 2.32 ms (5.2) |
| 600 moving blocks, 50 players | 0.81 ms (1.6) | 0.61 ms (1.3) | 3.30 ms (15.7) |
| 6,000 moving blocks | 0.62 ms (4.7) | 0.45 ms (3.0) | 2.66 ms (15.2) |
| 500 loot crates | 2.53 ms (4.1) | 2.25 ms (4.9) | 12.44 ms (26.1) |
| 100 steam engines | 2.76 ms (4.3) | 2.43 ms (4.1) | 16.55 ms (46.8) |

- **On the small server, 100 crates take about 2.5 ms more per tick.** That is 5 % of the time a tick has, on my PC it is 1 %.
- **Crates that nobody is near cost practically nothing there either.** Before that change, such a tick took 2.85 ms instead of 0.85.
- **It has a limit.** With 100 steam engines, single ticks took up to 88 ms, so the game stutters now and then. In the last
  three rows, it ran at about 19.8 ticks per second instead of 20.
- All servers ran nothing else. With other plugins and a real world, there is less time left for the animations.

## Frames per second

Everything above is about the server. This is about the game of the player, measured in the real game on my PC with an **RTX 3080**. The numbers are
the average frames per second. In brackets is the "1 % low": 99 % of all frames were at least that fast, so it shows how smooth it feels.

| On screen | Blocks | No performance mods, 1080p | 4K | Sodium, 1080p | 4K | Sodium + shaders, 1080p | 4K |
|---|---|---|---|---|---|---|---|
| Nothing | 0 | 2,772 (1,280) | 2,305 (979) | 2,857 (1,379) | 2,324 (1,195) | 512 (372) | 182 (158) |
| 1 angel | 385 | 927 (517) | 906 (524) | 920 (560) | 921 (591) | 441 (300) | 175 (151) |
| **All 5 example projects** | 1,567 | 304 (206) | 297 (186) | 286 (202) | 293 (209) | 136 (109) | 137 (110) |
| 10 loot crates | 1,638 | 287 (199) | 287 (206) | 260 (194) | 274 (210) | 115 (93) | 117 (97) |
| 50 loot crates | 8,190 | 62 (53) | 62 (51) | 56 (49) | 59 (49) | 26 (22) | 26 (21) |
| 100 loot crates | 16,382 | 31 (24) | 31 (24) | 28 (22) | 29 (23) | 12 (11) | 12 (11) |
| 40 rune portals | 16,600 | 31 (25) | 32 (26) | 29 (25) | 31 (26) | 15 (12) | 15 (11) |
| 600 moving blocks | 600 | 712 (429) | 709 (434) | 703 (472) | 687 (449) | 249 (187) | 168 (142) |
| 3,000 moving blocks | 3,000 | 166 (119) | 163 (120) | 155 (110) | 164 (118) | 63 (53) | 62 (53) |
| 12,000 moving blocks | 12,000 | 39 (27) | 39 (29) | 37 (27) | 39 (28) | 15 (12) | 15 (12) |

- **One or a few animations are no problem,** even with shaders in 4K.
- **To stay at 60 FPS,** about 8,000 blocks on screen are possible without shaders, and about 3,000 with them.
- **With many blocks, a better graphics card hardly helps.** 100 crates run as slowly in 1080p as in 4K, and the RTX 3080 was only about a third busy.
  The game itself takes too long to prepare that many blocks, and that is work for the processor.
- **Sodium does not help here.** It makes the world faster, not these blocks. In this test it was even about 10 % slower.
- **Shaders take more than twice as long** for each block.
- An empty flat world runs at far more FPS than a real one. So look at the rows with many blocks, not at how much is lost compared to nothing.

### Not looking at them

The same models, but the player turns around or stands in front of a closed house with the crates inside:

| Not on screen | Blocks | No performance mods, 1080p | 4K | Sodium, 1080p | 4K | Sodium + shaders, 1080p | 4K |
|---|---|---|---|---|---|---|---|
| 100 loot crates, behind the player | 16,380 | 41 (33) | 40 (32) | 310 (150) | 274 (142) | 27 (22) | 27 (21) |
| 40 rune portals, behind the player | 16,600 | 83 (61) | 83 (62) | 284 (139) | 271 (137) | 51 (36) | 51 (42) |
| 100 loot crates, inside a closed house | 16,380 | 31 (24) | 31 (24) | 28 (23) | 29 (23) | 12 (10) | 12 (10) |

- **Blocks that stand still are skipped when they are behind the player.** That is new in 0.1.1-beta. The portals gain a lot, because most of their
  blocks never move. The crates gain less.
- **Blocks that move are always drawn** without Sodium and with shaders. Minecraft would show them in the wrong place for a moment when the player
  turns back, so I left that as it is.
- **Walls do not help.** Minecraft draws the crates inside the house as if the walls were not there.

## Each example project

You get these projects with `/bf setup`, so you can try them yourself. I let 50 copies of each play at the same time. Without any animation, the
server needed 0.2 to 0.6 ms per tick.

| Project, animation | Blocks | Average tick | 99 % of ticks below | Processor, in % of one core | Memory for all 50 |
|---|---|---|---|---|---|
| `loot_crate`, idle | 8,190 | 0.67 ms | 2.2 ms | 11 % | 19 MB |
| `dark_angel`, awaken | 18,596 | 0.89 ms | 2.4 ms | 8 % | 37 MB |
| `rune_portal`, opened | 20,750 | 1.00 ms | 2.5 ms | 17 % | 47 MB |
| `steam_engine`, running | 25,050 | 1.66 ms | 4.0 ms | 30 % | 159 MB |
| `drone`, delivery_wild | 5,355 | 2.04 ms | 5.5 ms | 50 % | 215 MB |
| 50 × 600 moving blocks | 30,000 | 2.32 ms | 12.1 ms | 96 % | 146 MB |

- The processor column is for the whole server. Without any animation it already needs 5 to 12 %.
- With only one copy, **I could not measure a difference to an empty server**, for any of the 18 animations.
- Loading a project took 0.3 to 1.1 seconds and 2 to 9 MB of memory. The game goes on while it loads.
- After I stopped all copies, **the memory was free again**, except for 1 to 3 MB.

## Memory

How much memory the whole server uses, once Java has thrown away what it does not need any more. Average of three runs, at most 1 MB apart:

| | Memory (heap) | More than without |
|---|---|---|
| Without BlockFlow | 240 MB | |
| BlockFlow, no projects | 257 MB | 16 MB |
| BlockFlow, 20 projects | 308 MB | 67 MB |
| 600 moving blocks on top | 310 MB | 70 MB |

The code of the plugins needs another 7 to 15 MB outside of the heap.

## Network traffic for each quality

Every animation has a quality. Perfect sends an update in every tick for everything that moves. The others send less, but a block may be slightly off
its exact path. With Standard, that is up to 1/32 of a block.

The table shows KB per second for one player. In brackets are the updates per second:

| Project | Animation | Blocks | Low | Medium | Standard | High | Perfect | Standard needs |
|---|---|---|---|---|---|---|---|---|
| `dark_angel` | awakened | 385 | 0.0 (0) | 0.3 (7) | 1.4 (32) | 3.5 (80) | 228.2 (5,127) | 158× fewer |
| | awaken | 343 | 11.7 (189) | 13.5 (225) | 15.7 (271) | 19.6 (349) | 225.2 (4,689) | 17× fewer |
| | petrify | 416 | 17.8 (291) | 20.9 (353) | 25.2 (439) | 32.8 (590) | 222.8 (4,584) | 10× fewer |
| | idle | 341 | 0 | 0 | 0 | 0 | 0 | stands still |
| `loot_crate` | opened | 205 | 0.6 (8) | 2.5 (33) | 3.3 (45) | 5.9 (82) | 168.0 (2,725) | 61× fewer |
| | idle | 165 | 2.1 (39) | 3.1 (59) | 4.5 (89) | 8.4 (163) | 84.1 (1,723) | 19× fewer |
| | open | 165 | 17.2 (254) | 24.0 (360) | 31.4 (469) | 40.8 (608) | 101.4 (1,546) | 3.3× fewer |
| | close | 163 | 17.4 (266) | 25.1 (386) | 33.2 (511) | 42.2 (651) | 87.8 (1,401) | 2.7× fewer |
| `rune_portal` | closed | 272 | 0.2 (1) | 0.2 (1) | 0.3 (3) | 0.3 (4) | 2.3 (81) | 30× fewer |
| | opened | 415 | 15.8 (286) | 18.9 (351) | 17.8 (334) | 23.9 (453) | 129.6 (2,544) | 7.6× fewer |
| | open | 303 | 17.6 (334) | 21.9 (420) | 28.0 (540) | 37.4 (726) | 89.8 (1,856) | 3.4× fewer |
| | close | 309 | 20.9 (387) | 25.3 (469) | 33.7 (633) | 46.9 (893) | 106.8 (2,105) | 3.3× fewer |
| `steam_engine` | idle | 501 | 0.5 (7) | 1.3 (18) | 1.6 (24) | 2.1 (35) | 11.5 (229) | 9.6× fewer |
| | start | 501 | 10.9 (223) | 13.8 (281) | 18.8 (387) | 26.9 (553) | 103.7 (2,426) | 6.3× fewer |
| | stop | 501 | 14.0 (290) | 17.8 (367) | 23.9 (492) | 36.9 (753) | 112.8 (2,608) | 5.3× fewer |
| | running | 501 | 26.6 (548) | 35.0 (710) | 48.0 (972) | 89.0 (1,761) | 141.2 (3,102) | 3.2× fewer |
| `drone` | idle | 103 | 7.5 (174) | 11.9 (274) | 13.6 (313) | 16.1 (371) | 88.9 (2,059) | 6.6× fewer |
| | delivery_wild | 103 | 41.1 (774) | 58.6 (1,106) | 80.6 (1,522) | 100.1 (1,899) | 146.7 (2,848) | 1.9× fewer |
| 600 moving blocks | turning | 600 | 340.4 (6,107) | 275.2 (5,053) | 332.8 (6,119) | 659.0 (12,109) | 1,303.6 (23,943) | 3.9× fewer |
| | driving | 600 | 162.1 (3,594) | 196.4 (4,477) | 320.6 (7,299) | 457.5 (10,576) | 953.2 (21,892) | 3.0× fewer |

- Calm movement saves the most, wild curves the least.
- Low does not always send less than Medium, as you can see with the 600 turning blocks. That is a weak spot I still want to look at.
- Perfect is not the smallest possible way to send every tick: blocks that move far need two updates per tick. Compared to exactly one per block and
  tick, the 600 moving blocks would need about half, not a quarter.
- Particles and sounds are not included. In the examples they add up to 4 KB per second.

## Why the server does not hide more blocks

The server could leave out blocks that a player cannot see, for example behind a wall or on the back of a model. That would help the frames per second.
I decided against it, because it would be visible: **how it looks comes first, and a block is only skipped when nobody can notice.**

| Idea | Why not |
|---|---|
| Leave out blocks that are completely covered by others | Safe, but mostly only 0 to 2.5 % of the blocks in the examples. Not worth it |
| Hide the side of a model that faces away | The server learns about a turn or a step later than the game shows it, so blocks would pop up late. With shaders, the hidden blocks would also be missing in the shadow |
| Hide whole models behind walls | They would appear too late when you walk around a corner. For single blocks, the server would also have to calculate too much |
| Hide small blocks far away | Even at 64 blocks distance, only 0 to 5 % of the blocks are smaller than a pixel in 1080p, and less than 1 % in 4K |

What BlockFlow does instead: it tells the game how big the blocks that stand still are. Then the game itself skips them when they are outside of the view,
in the same frame and without waiting for the server. [Not looking at them](#not-looking-at-them) shows how much that helps.

The price is that models behind a wall cost as many frames as models you can see.

## How it was measured

| | |
|---|---|
| Processor | Intel Core i9-12900K (16 cores), 32 GB of memory, Windows 11 |
| Server | Paper 26.3, Java 25, flat world without animals, no other plugins except one that starts the tests |
| BlockFlow | 0.1.1-beta. Limits, example projects, memory and traffic are from a build a few hours older, before blocks behind the player were skipped |
| Date | December 26, 2026 |

- **Other servers:** both with Debian 13, Java 25 and Paper 26.3, and with the finished build of 0.1.1-beta. The server got 1.5 GB of memory on the
  small one and 3 GB on the other one. The first seven rows are the average of three runs, the last three were measured once.
- **Players:** a program that joins like a real player and counts what arrives. It ran on the same machine as the server, so on the small one both
  had to share the 2 cores.
- **Ticks:** 400 ticks (20 seconds) for each row, after everything had been playing for some seconds. The time is what Paper reports for each tick.
  Server load and limits were measured with a single server and nothing else running.
- **Example projects:** I ran six servers at the same time to save time, so these ticks are less exact.
- **Moving blocks** are towers on a ring that turns while the towers go up and down.
- **Traffic** is counted over whole rounds of an animation, without the compression of Minecraft. It would hardly help with packets this small.
- **Frames per second:** Minecraft 26.3 with Fabric and OpenGL, NVIDIA RTX 3080, view distance 12, no limit and no VSync. Sodium 0.9.2, Iris 1.11.7,
  Complementary Reimagined r5.10.1 with its standard settings. Each number is the average of two starts of the game with 6 seconds each,
  at most 8 % apart. A small mod
  measured every frame. 4K was drawn in full and shown in a smaller window.
- **Quality:** each animation plays with the quality saved in its file, except in the table that compares them.

## What these numbers do not say

- **Your server is probably slower than my PC.** Look at the [small rented server](#on-other-servers) instead. That is also only one of many.
- **The tables for memory, traffic and the example projects** are only from my PC. On the other two servers, 20 projects needed the same 66 to 67 MB.
- **I measured frames per second on a single PC,** in an empty flat world. With a slower processor, expect fewer with many blocks.
- **I did not compare it with other plugins,** only with sending an update every tick.
- **I did not measure Folia.** It has no single tick for the whole server.
