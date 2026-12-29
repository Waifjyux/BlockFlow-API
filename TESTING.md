# Testing

BlockFlow is a beta, and there will be bugs I have not found yet. This page shows what I test, how it went, and what I do **not** test. If you are
looking for speed and memory, see [BENCHMARKS.md](BENCHMARKS.md).

| | |
|---|---|
| Tests without a server | **379**, all passed |
| Tests on real servers | **183 checks on each of 13 Paper servers, 182 on each of 7 Folia servers**, all passed in the end, see [below](#tests-on-real-servers) |
| Minecraft versions | **1.21.5 to 26.4.1** (13 versions) |
| Server software | Paper (13 versions) and Folia (7 versions) |
| Played by hand in the game | Paper 26.3. Earlier versions also on Paper 1.21.5, Folia 1.21.5, Paper 1.21.11, Folia 26.3 |

State: December 29, 2026, version 0.2.2-beta.

## Tests without a server

These run every time I build the plugin. If one fails, there is no build.

| Part | Tests | What they check, for example |
|---|---|---|
| Core | 255 | Loading and saving files, projects saved by 0.1.0 and 0.2.1 (every block is where it was), the API still has what 0.2.1 had (except one value that was removed on purpose), projects made by a newer version, moving a stage to another place or world, changing who sees an animation, a copy of files from outside before they are replaced, damaged files, movement, stages, flows, undo, login, https, storing and checking Build Scripts, without the permission nobody can add a command to a flow, change when it runs, bring it back with undo or an old version, or hide it in a text or a book |
| Placing flows, setup and modules | 21 | Saved places, setup pages, turning modules on and off |
| Editor in the browser | 103 | The same movement as in the plugin, paths, shapes, tools, a lost connection, Build Scripts |

- Four more tests of the core are skipped in a normal build. They need the internet or extra files.
- The core tests run twice, with the oldest and the newest version of the math library that supported servers bring along.
  Older versions contain a bug that twisted blocks.
- Some tests act like the player's game and move the blocks frame by frame. They fail if a block ends up too far from where it should be.

## Tests on real servers

A program starts a server and lets two simulated players join. They walk around, click things, pay, die and use the editor. Meanwhile the program
checks what the server sends them about the blocks.

| Server | Versions | Result |
|---|---|---|
| Paper | 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1 | 183 of 183 on each |
| Folia | 1.21.5, 1.21.6, 1.21.8, 1.21.11, 26.1.2, 26.2, 26.3 | 182 of 182 on each |

Four Paper versions had red checks in the first run. 1.21.5, 1.21.9 and 26.3 passed when I repeated them, my PC was too busy the first time.
On 1.21.6 the test itself was wrong: it did not wait until `/bf reload` was done. After that was corrected, 1.21.6 passed, too.

After this run I changed parts of the Hub (filters, camera, preview, import, trying a flow in the game), the example signs of `/bf setup` and the pictures of scripts. The other versions did not run again after that.
The final file ran through all checks on Paper 1.21.5 (184 of 184), and through the checks of the Hub, the Build Scripts and the project page on Paper 26.3.

On Folia, one check is left out because it is not possible there. I ran six of the versions of 0.1.1-beta on two Linux servers, too, without errors. Newer versions only ran on Windows so far.

**What is checked:**

| Area | Examples |
|---|---|
| Coming and going | Far away and back, the Nether and back, dying, leaving the server and joining again: everything is visible again, nothing is there twice, nothing is left behind |
| Animations | They appear for everyone, move, play their sounds and particles, and disappear when they are stopped |
| Changing while it is there | A stage moves up and back with its animation, an animation is hidden and shown again, a model is there for one player only |
| Switching animations | Every block of a model with 343 blocks is where it belongs, on a smooth connection and on one that stutters |
| Flows | Clicks, paying, rewards, redstone, signals, teleporting, commands, an own flow for each player |
| Editor | Login, changing blocks, undo, live preview, build tool, saving, export. Leaving the game closes the editor at once |
| Modules | Editor and player off and on several times. The editor stays on while somebody is working in it |
| Build Scripts | In a real browser: start a script, choose blocks and animations, build, change the values, edit, import, export. Only who made a script and admins can change or delete it. The build stands in the world and its commands run on a click. See also [below](#scripts-that-want-to-do-harm) |
| Permissions | With LuckPerms: a player without permissions gets in nowhere. Taking a permission away, from the player or the group, closes the editor and its preview within seconds. The same for a kick, a ban and a lost operator status. Without the permission for commands nobody can change when a command of a flow runs, hide one in a text or a book, or run it by trying out the flow. 102 checks each on Paper and Folia 26.3 |
| Updates | The example projects of 0.1.0, 0.1.1, 0.2.0 and 0.2.1 load completely in the new version, and placed flows are back. Tried on Paper 26.3 |
| Project of a newer version | It is not saved without a yes, not by the page and not by `/bf save`. After the yes the original is still there as a version |
| Main model | In a real browser: the model called `main` opens first, the star chooses another one, and that is saved and still there after opening the project again |
| Lights | How bright a place really is, see [tests in the real game](#tests-in-the-real-game) |
| Two people | If the one who is live leaves, the other one goes on |
| Reloading | `/bf reload` and `/bfp reload` while players are online |
| Many blocks | 600 moving blocks with two players. The [benchmarks](BENCHMARKS.md) go up to 327,632 blocks and 200 players |
| Packets | No update for a block that is already gone, no block added twice |

## Breaking it on purpose

| What happens | How it is tested | What has to come out |
|---|---|---|
| The server dies while it saves | A player saves a large project again and again, the server is killed in the middle of it and started again, three times on Paper 26.3 | No file is cut off, the project loads completely |
| The server dies before somebody saved | The server is killed with a change that is not saved. After the start, a real browser opens the project | The editor offers a copy, at most about 30 seconds old, and brings the change back |
| The disk is full | Writing a file fails halfway (simulated, not with a disk that is really full) | The old file is still there, nothing is left behind |
| Files are damaged | 400 times in every build, one file of a project is cut off, filled with zeros or gets wrong content. Once 3,000 times | The problem is reported, nothing crashes |
| Half a zip is uploaded | A zip is cut off at every possible place | The project that is already there is not touched |
| The internet connection is gone | Simulated in the editor | The page says that the last change was not made and connects again |
| The Hub is unreachable (0.2.2) | Paper 26.3 starts with the Hub offline. Then Hub responses stall after the first bytes | Local projects can still be edited and saved. The Hub page offers a retry and loads again after the Hub returns |
| A name is taken already when a copy is imported from the Hub (0.2.2) | Import in the browser under a name that exists, then under a free one, Paper 26.3 | The dialog stays open with the text, nothing is overwritten. The second name works |
| A flow of a stranger is tried in the game (0.2.2) | Start a flow from the Hub with "Preview in game" and click it, Paper 26.3. A flow with a command, experience and a condition that takes diamonds is checked on its own | The flow runs in front of the player. Commands, items, experience, teleports and messages are blocked, a message says how many, and no item is taken away |
| The example signs without their textures (0.2.2) | Create the examples and open the list of scripts, Paper 26.3 | Both cards are drawn with the textures of the server |
| Filters of the Hub (0.2.2) | Choose loot crates and every size, then leave one size out | Within a row one match is enough, and every row that is used has to match. All sizes together hide no project |
| Pictures while publishing to the Hub (0.2.2) | The page is loaded without a cache and the list is opened at once, Paper 26.3 | Every picture has its real textures the first time |
| An older Hub version left its examples behind (0.2.2) | Start with a database that holds an example, a featured entry and an upload of a player | Only the example is removed |
| A broken Hub update arrives (0.2.2) | Put a damaged package and one that does not start into the update folder | The installed version stays, the package is set aside |
| The same publication arrives twice (0.2.2) | Publish again with an ID that is already taken | The Hub refuses it, the first one stays |
| The Hub loses its data (0.2.2) | A daily backup is opened again and its database is read | Every publication is in it. Backups older than 21 days are gone, other files stay |
| A Hub publication has no ownership proof (0.2.2) | Submit a removal without the private key for a test publication | The Hub rejects removal and the publication stays available |

## Scripts that want to do harm

A Build Script can come from somebody you do not know. So a test writes such scripts and runs them in a real browser (Edge) on a real server, Paper 1.21.5, 26.3 and 26.4.1 and Folia 26.3.
A second server listens for anything that gets out. The main ways out first run in a normal page, where they have to work (eight ways and `eval`). Otherwise the test would prove nothing.

| What the script tries | What has to come out |
|---|---|
| Sending something out: 13 ways, from `fetch` and WebSocket to fonts and imports | Nothing arrives |
| Reading the page, the login, cookies or storage, opening windows, `eval` | Not possible |
| Never finishing: five kinds of endless loops, 400 MB of memory, more workers | Stopped after 3 seconds, the page still works |
| Sending forged, broken, huge or late answers, also from other windows | Refused with a message |
| HTML in the name, the labels, the options, the commands and the errors | Shown as normal text |
| Hiding what a command does: invisible characters, letters that only look alike, another command every time | Refused or marked. What was shown is exactly what is built |
| Going around the page and talking to the server directly: wrong names, unknown blocks, commands or scripts without the permission | Refused, no file is written |
| Changing a script while somebody else looks at it | The build is refused, and saving asks first |

Not tested: Firefox and Safari. How much memory a script takes within its 3 seconds cannot be limited.

A font from somebody else is only drawings: the test sends wrong letters, HTML and wrong names, which are refused, and a broken font does not break the page.

Every build also checks the letters of both fonts for 21 languages, the signs in all sizes and with all their animations, that signs on the ground stand exactly on whole blocks, that slanted letters like A and V end exactly on the line, that a project keeps the flow somebody made when it is built again, that people can only choose what a script offers, the messages for mistakes, and that scripts from 0.2.2 still build exactly the same.

## Tests in the real game

Since 0.1.1-beta, the game does not draw blocks that stand still behind the player. For that, it has to know how big they are. If that were wrong,
blocks would vanish at the edge of the screen. So a small mod in the real game compared the size with the real place of every block, in every frame,
while the animations of the example projects played: without performance mods, with Sodium and with shaders. No block stuck out.

Lights are checked in the real game, too (26.3 with Sodium). The mod reads how bright the game shows a place: a light shines, moves along, gets weaker, goes out and
leaves nothing behind. It also works under water. If somebody places a real block where the light is, the block stays visible.

## Played by hand

A program cannot tell whether something looks smooth or sounds right, so I also play it myself: the example projects, flying far away and back, the
Nether, the editor and 600 moving blocks.

That was necessary. I found several glitches that no test had noticed, for example feathers of the angel that were turned the wrong way. I fixed them
and added tests, so they do not come back unnoticed.

## Not tested

- **Many real players.** The benchmarks only use simulated ones, up to 200.
- **A real power cut** and a disk that is really full.
- **Weeks of running** on a real server.
- **Frames per second** on different PCs. I [measured them](BENCHMARKS.md#frames-per-second) on mine only.
- **Every version by hand.** Only the four servers named above.
- **Spigot, Purpur** and others. Only Paper and Folia are supported.

Found something? [Open an issue](https://github.com/Waifjyux/BlockFlow-API/issues/new/choose).
