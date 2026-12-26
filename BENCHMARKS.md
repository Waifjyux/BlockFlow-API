# Benchmarks

I wanted to know how many animations a server can handle, so I let BlockFlow play more and more of them and measured what happened. The players
were simulated: a program that joins the server like a real player, but draws nothing.

This page is about speed, memory and network traffic. If you want to know how I look for bugs, and what I do **not** test, see [TESTING.md](TESTING.md).

A Minecraft server does its work in ticks, 20 per second. Each tick can take up to 50 milliseconds (ms). If it takes longer, the game lags.
So what matters is how much of these 50 ms the animations use.

## In short

| Test | Result | What that means |
|---|---|---|
| 100 animated loot crates at once (16,382 blocks) | **0.4 ms** more per tick | **Less than 1 %** of the time a tick has |
| 12,000 blocks that all move at once | **0.9 ms** per tick | **About 2 %** |
| 2,000 animated loot crates at once (327,632 blocks) | **8.8 ms** per tick | Less than a fifth. The server **still ran at 20 ticks per second** |
| 20 projects loaded | **67 MB** of memory | Of that, 16 MB are the plugins themselves |
| An angel of 385 blocks that floats calmly | **32 updates** per second for each player | Updating everything that moves in every tick would take **5,127** |
| A drone of 103 blocks that flies loops | 1,522 updates per second for each player | Here every tick would take 2,848, so it only saves about half |

The crates play their calm `idle` animation, with two players nearby. Wilder animations take more time: 50 drones need about three times as long as
50 crates.

My PC is fast, so expect higher numbers on a rented server. More about that under [what the numbers do not say](#what-these-numbers-do-not-say).

## Why it works this way

- **The calculating happens first.** When a project is loaded, BlockFlow works out every movement. While an animation plays, it only looks up what
  to send next. That costs some memory instead.
- **The player's game does the moving.** Minecraft can move a block smoothly from one place to another by itself, but only in a straight line.
  So BlockFlow cuts curves into straight pieces and sends one update for each piece.
- **Nothing is sent for blocks that stand still.** The angel sends nothing while it is a statue.
- **The blocks are no entities on the server.** They only exist in the game of the players.

## Server load

This is the time for a whole tick, including everything else the server does. I measured three times and took the average. The three runs were at
most 0.09 ms apart. The crates play `idle`, and two players are nearby.

| Playing | Blocks | Average | 99 % of ticks below | Slowest tick |
|---|---|---|---|---|
| Nothing | 0 | 0.42 ms | 0.9 ms | 1.7 ms |
| 1 loot crate | 163 | 0.39 ms | 0.9 ms | 1.6 ms |
| 10 loot crates | 1,638 | 0.41 ms | 1.1 ms | 1.6 ms |
| 25 loot crates | 4,097 | 0.47 ms | 1.3 ms | 2.0 ms |
| 50 loot crates | 8,192 | 0.59 ms | 1.4 ms | 3.6 ms |
| **100 loot crates** | **16,382** | **0.84 ms** | 2.4 ms | 4.1 ms |
| 100 loot crates, nobody near | 16,382 | 0.76 ms | 1.4 ms | 8.3 ms |

One crate looks faster than no crate at all. That is not real, differences below about 0.1 ms are just noise.

Crates that nobody is near still cost almost as much time. They send nothing, but the server keeps counting along. This could be better.

### More players

The same 600 blocks, always moving, with more and more players around them:

| Players watching | Average | 99 % of ticks below | Network threads, in % of one core |
|---|---|---|---|
| 2 | 0.32 ms | 1.2 ms | 1 % |
| 10 | 0.56 ms | 2.6 ms | 9 % |
| 25 | 0.58 ms | 1.5 ms | 18 % |
| **50** | **0.80 ms** | 1.7 ms | 37 % |
| 50, nothing playing | 0.75 ms | 1.4 ms | 2 % |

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

## How it was measured

| | |
|---|---|
| Processor | Intel Core i9-12900K (16 cores), 32 GB of memory, Windows 11 |
| Server | Paper 26.3, Java 25, flat world without animals, no other plugins except one that starts the tests |
| BlockFlow | 0.1.1-beta, which is not released yet. How animations are sent has not changed since 0.1.0-beta |
| Date | December 26, 2026 |

- **Players:** a program that joins like a real player and counts what arrives. It ran on the same PC as the server.
- **Ticks:** 400 ticks (20 seconds) for each row, after everything had been playing for some seconds. The time is what Paper reports for each tick.
  Server load and limits were measured with a single server and nothing else running.
- **Example projects:** I ran six servers at the same time to save time, so these ticks are less exact.
- **Moving blocks** are towers on a ring that turns while the towers go up and down.
- **Traffic** is counted over whole rounds of an animation, without the compression of Minecraft. It would hardly help with packets this small.
- **Quality:** each animation plays with the quality saved in its file, except in the table that compares them.

## What these numbers do not say

- **Your server is probably slower.** I only measured on my own PC.
- **I did not measure frames per second.** With very many blocks, I expect the player's PC to struggle long before the server does.
- **I did not compare it with other plugins,** only with sending an update every tick.
- **I did not measure Folia.** It has no single tick for the whole server.

If you want to check it on your own server: add the example projects with `/bf setup`, place them, and type `/mspt`. I would like to hear your numbers.
