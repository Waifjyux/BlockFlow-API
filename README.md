![BlockFlow](media/banner.png)

# BlockFlow

Build and animate models made of block displays in your browser, and see every change live in Minecraft.

![The same animation in the editor and in Minecraft](media/editor-and-game.gif)

BlockFlow shows its models with packets only: there are no real entities in your world, and nothing is left behind
when an animation ends. Players need no mod and no resource pack.

> **Beta.** Download the plugin under
> [Releases](https://github.com/Waifjyux/BlockFlow-API/releases).

This repository holds the API for developers.

BlockFlow is one plugin with two modules. Both are on at first, and `/bf module` turns them on and off while the server runs:

| Module | For |
|---|---|
| **Editor** | Building and animating in the browser, `/bf edit` |
| **Player** | Placing finished animations in the world without any code, `/bfp` |

Loading and playing animations, and the API for other plugins, always work.

**Requirements:** Paper or Folia for Minecraft **1.21.5 to 26.4.1**, and the Java version your server needs anyway (21 or newer). Plain Spigot does not work.

## Explore the Hub

**[blockflow-hub.com](https://blockflow-hub.com)** has ready-made models, animations, Build Scripts and fonts. Turn them around in 3D, play the
animations and download them for free. In the editor, the tab **Hub** also shows them in your game and imports a copy, and **My uploads** publishes your own.

[![The BlockFlow Hub](media/hub.png)](https://blockflow-hub.com)

## Players can interact

Clicks, distance, time and more decide what happens next, and you set it up without any code.

![A loot crate and the flow behind it](media/flow-and-game.gif)

![A rune portal made of 415 blocks](media/rune-portal.gif)

![A steam engine made of block displays](media/steam-engine.gif)

## Performance

How many animations can a server handle? I tested it on my PC, with up to 200 simulated players.

A Minecraft server does its work in ticks, 20 per second. Each tick can take up to 50 milliseconds (ms). If it takes longer, the game lags.
So what matters is how much of these 50 ms the animations use.

| Test | Result | What that means |
|---|---|---|
| 100 animated loot crates at once (16,382 blocks) | **0.4 ms** more per tick | **Less than 1 %** of the time a tick has |
| 12,000 blocks that all move at once | **0.9 ms** per tick | **About 2 %** |
| 2,000 animated loot crates at once (327,632 blocks) | **8.8 ms** per tick | Less than a fifth. The server **still ran at 20 ticks per second** |
| 20 projects loaded | **67 MB** of memory | Of that, 16 MB are the plugin itself |
| An angel of 385 blocks that floats calmly | **32 updates** per second for each player | Updating everything that moves in every tick would take **5,127** |
| A drone of 103 blocks that flies loops | 1,522 updates per second for each player | Here every tick would take 2,848, so it only saves about half |

The server only sends an update when a movement changes, and the player's game moves the blocks in between.

The crates play their calm `idle` animation, with two players nearby. Wilder animations take more time: 50 drones need about three times as long as
50 crates.

My PC is fast (Intel Core i9-12900K). On a small rented server with 2 cores, 100 crates take 2.5 ms more per tick instead of 0.4. I did not compare BlockFlow with other plugins.

- [All measurements](BENCHMARKS.md), and how I measured
- [How BlockFlow is tested](TESTING.md), and what is not tested
- [How to write Build Scripts](BUILD_SCRIPTS.md)

Click a point below to open it.

## Getting started

<details>
<summary><b>Install and set up</b></summary>

1. Download `BlockFlow-<version>.jar` under [Releases](https://github.com/Waifjyux/BlockFlow-API/releases), put it into the
   `plugins` folder and start the server.
2. Run `/bf setup` in the game. Every step explains itself, and you can keep the default if you are not sure.
3. Run `/bf edit` and click the link to open the editor.

The setup asks:

| Step | What it is about |
|---|---|
| What do you need? | The editor, the player, or both |
| Who can open the editor? | Only the computer the server runs on (default), or other players too |
| Safe connection | Https: a free official certificate from Let's Encrypt, the plugin's own certificate (browsers warn once), or your own proxy |
| Real block looks | Shows real Minecraft blocks in the editor. The server downloads them once from Mojang (about 30 MB), you accept the Minecraft EULA with it. Without them you see colored boxes |
| Example projects | A stone angel, a loot crate, a drone, a rune portal and a steam engine |
| Who may do what? | All permissions at a glance |

You can run `/bf setup` again at any time to change something.

</details>

<details>
<summary><b>Update from 0.1</b></summary>

Version 0.1 had three plugins, now there is only one, and its folder has a new name.

1. Stop the server.
2. Delete `BlockFlowAPI`, `BlockFlowEditor` and `BlockFlowPlayer` (the jar files) from the `plugins` folder.
3. Rename the folder `plugins/BlockFlowAPI` to `plugins/BlockFlow`. Your projects, placed animations and settings are in there.
4. Put the new `BlockFlow` jar into `plugins` and start the server.

Did you start it before renaming? Stop it, delete the new folder `plugins/BlockFlow`, and go on with step 3.
Your own plugin needs `depend: [BlockFlow]` instead of `BlockFlowAPI`.

</details>

<details>
<summary><b>Your first animation</b></summary>

1. `/bf new my_first` creates a project and gives you a link to it.
2. In the **Build** tab, add blocks with **+ Block** (or `B`). Move them with the colored arrows.
3. Put parts that belong together into a group (`Ctrl+G`), for example everything that is part of a door.
4. Go to the **Animate** tab and create an animation.
5. Click on a time in the timeline, then move, turn or resize a part. BlockFlow remembers it there as a keyframe.
6. Go to a later time and move the part again. Everything in between is calculated.
7. Press `Space` to play it, and save with `Ctrl+S`.

While you are "Live in Minecraft", the game shows what you do in the editor. If you are the first one in a project, that is
turned on by itself, and if you leave, the next one goes on. `/bf origin` brings the model to where you stand.

</details>

<details>
<summary><b>Use your animations on another server</b></summary>

The server you play on does not need the editor. You can turn it off there with `/bf module editor off`.

1. `/bf export <project>` packs the project into `plugins/BlockFlow/export/<project>.zip`.
2. Put the zip into `plugins/BlockFlow/projects/` on the other server.
3. Restart it, or run `/bfp reload`. The zip is unpacked by itself.

The export contains what you saved last. Backups and history stay on your server.

</details>

## The editor

<details>
<summary><b>Build: models out of blocks</b></summary>

![Stacking a wall in the editor](media/stack.png)

A model is a tree of parts: blocks, groups, shapes, and other models of the same project. Build a wagon once, for example, and use
it five times in a train.

| Tool | Key | What it does |
|---|---|---|
| Move | `V` | Drag the colored arrows |
| Snap | `N` | Put a corner exactly onto a corner of another part |
| Rotate | `R` | Turn a part around its pivot |
| Scale | `S` | Make it bigger or smaller, or stretch it up to a point of another part |
| Pivot | `P` | Move the point a part turns around, like the hinge of a door |
| Stack | `X` | Copy parts in a row, as a wall or as a cube |
| Shape | `H` | Rings, circles and polygons with 3 to 32 corners |

- **Fine steps:** hold `Shift`, `Ctrl` or both while dragging.
- **Mirror** makes a copy on the other side, or mirrors the part itself.
- **Every block** can glow in a color, have a fixed brightness and its own view range.
- **The eye** in the list hides a part for you while you work. It is not saved.
- Press a tool's key again to switch between its variants.

</details>

<details>
<summary><b>Animate: make it move</b></summary>

![The loot crate in the Animate tab](media/animate.png)

- **Keyframes** say where a part is, how it is turned, how big it is and whether it is visible at a certain time.
- **Transitions** between them: even, slow start, slow end, both, a jump, or your own Bézier curve.
- **Attached:** a part can let go of its group and be picked up again, like a crate a drone puts down.
- **Roll like a wheel** calculates the turning of a wheel from the distance it drives.
- **Loop range:** repeat only one section while you work on it.
- **Second screen:** the timeline can open in its own browser tab. Both always show the same moment.

20 ticks are one second. All length fields show both.

</details>

<details>
<summary><b>Paths: drive along a track</b></summary>

![A path in the shape of an 8](media/path.png)

Draw a path on the ground or start with a line, a circle, an oval or a figure 8. Several parts can drive on the same path, one
behind the other, like the wagons of a train.

- Drag points and handles, click the line for a new point, double-click a point to make it a corner or smooth.
- Parts can turn with the path, or keep their direction.
- Let them start and brake gently, or set the speed along the track yourself.
- On closed tracks you choose the number of rounds. There is no jump where the end meets the start.
- If you change the track, the arrival time stays the same.

</details>

<details>
<summary><b>Particles and sounds</b></summary>

Add them at any time in the timeline. They can be attached to a part and then move with it, and they can repeat.

**Test in Minecraft** plays one effect only for you, right where the animation plays it. It also tells you if you are too far away to
notice it.

The volume of a sound decides how far it is heard: 1 is 16 blocks, 2 is 32 blocks. Above 1 it does not get louder.

</details>

<details>
<summary><b>Flow: let players do something</b></summary>

A flow turns animations into something players can use, without any code. It has **steps** (what players see) and **arrows** (when it
goes on, and what happens then).

Example: a chest stands still → a player comes near, it wobbles → right click, it opens and gives a diamond → it closes again.

**When it goes on:**

| Trigger | What you can choose |
|---|---|
| Clicks | right click, left click |
| Place | a player comes near, nobody is near anymore, someone enters or leaves an area |
| Player | holds an item (it can be taken away, like paying), sneaks, has a permission |
| Time | the animation is over, some seconds have passed, time of day in the game |
| Limits | at most X times per player, a chance in percent |
| From outside | a block has redstone power, a signal from a command or another plugin |

You can combine them with "all of these", "one of these" and "not".

**What can happen:** give an item, message, text above the hotbar, title, sound, particles, experience, teleport, or a command. Commands run as the
console, so putting them into flows needs its own permission.

**For everyone or for each player:** either all players share it, or everyone has their own and sees only that.

**Try it in Minecraft** runs the flow right away where your project stands. Rewards and commands really happen.

</details>

<details>
<summary><b>Work together</b></summary>

- Several players can edit the same project at the same time. Changes show up for everyone right away.
- **Undo** only takes back your own changes. If someone else has changed the same thing since, it is left alone.
- **Live in Minecraft** decides whose view the game shows. Anyone in the project can take over.
- `/bf show <player>` lets somebody watch in Minecraft who is not editing.

</details>

<details>
<summary><b>Backups and history</b></summary>

![Backups and history of a project](media/backups.png)

Every time you save, BlockFlow makes a backup. The clock button at the top shows all of them, and you can go back to any. Going back
is a normal change, so you can undo it too.

- The last 30 backups are kept. Give one a name and it is never deleted by itself.
- The history shows who changed what and when.
- If everybody has left a project, it is saved by itself.
- If the server crashes before that, the editor offers a copy of your changes the next time you open the project. It is at most about 30 seconds old.
- Deleted projects stay in `projects/.trash` for 30 days.

All of these numbers can be changed.

</details>

<details>
<summary><b>Keyboard shortcuts</b></summary>

| Key | Action |
|---|---|
| `1` `2` `3` | Build, Animate, Flow |
| `V` `N` `R` `S` `P` `X` `H` | Tools, see "Build" |
| `L` | Arrows turn with the part: on or off |
| `B` | Add a block |
| `Ctrl+G` / `Ctrl+D` / `Del` | Group, duplicate, delete |
| `F` | Move the camera to the selection |
| `Ctrl+Z` / `Ctrl+Y` | Undo, redo |
| `Ctrl+S` | Save |
| `Space` | Play or pause |
| `K` | Set a keyframe |
| `Ctrl+C` / `Ctrl+V` | Copy keyframes, paste them at the current time |
| `←` `→` | One tick back or forward, with `Shift` ten |
| `Home` / `End` | Start or end of the animation |
| `I` / `O` | Start or end of the loop range |

**Mouse, 3D view:** left button turns, right or middle button moves sideways, wheel zooms.<br>
**Mouse, timeline:** wheel scrolls, `Shift` + wheel goes left and right, `Ctrl` + wheel zooms.

You can change all keys in the menu. They are saved for your Minecraft account.

</details>

<details>
<summary><b>Light and the main model</b></summary>

**+ Light** adds an invisible light to your model. In Minecraft it really lights up the ground and the walls around it.
Choose a strength from 1 to 15, animations can change it. Nothing is placed in the world.

If a project has several models, click the star next to one of them. It opens first and is the picture on the project page.

</details>

<details>
<summary><b>Build Scripts: fill in a form, get a finished build</b></summary>

Open the tab **Scripts**, click on a script and fill in a few values, for example your server name. Choose the blocks and the animations, look at the preview and press **Build**.
You get a normal project that you can change like any other. Connect its animations in a flow the way you like.

With the examples in `/bf setup` you also get two signs, neon and frost. Every script with a text lets you choose the font, two are built in. You can write your own scripts in the editor, each one is a small JavaScript file:
**[How to write Build Scripts](BUILD_SCRIPTS.md)**

Scripts run sealed off in your browser, never on the server.

</details>

<details>
<summary><b>Hub: share creations and get those of others</b></summary>

The Hub is at [blockflow-hub.com](https://blockflow-hub.com) and in the editor under **Projects**, in two tabs:

- **Hub** shows projects, Build Scripts and fonts of others. Look at them in 3D, see them in the game (only you see that), rate them, or take a copy with **Import copy**.
- **My uploads** publishes what you saved, changes it or takes it back.

On the website you can look at everything and download it, without an account. To use a download:

- **Project (ZIP):** put it into `plugins/BlockFlow/projects/` and run `/bfp reload`. The ZIP is the original with all actions, so check its flows before you place them.
- **Build Script or font (`.js`):** import the file in the tab **Scripts**.

A project taken with **Import copy** comes without the actions in its flows (items, commands, teleports), so nothing runs that you did not add yourself.

The plugin only contacts the Hub when somebody opens one of these tabs. What you publish, rate or report is sent with your Minecraft name and your UUID, and what you publish and rate is public.
If the Hub cannot be reached, both tabs show "Hub unavailable" and everything else works as usual.

Names are not checked, so a creation can carry the name of somebody else. The keys to change your uploads are in `plugins/BlockFlow/hub-keys`. Keep that folder private and make a copy of it.

</details>

## In Minecraft

<details>
<summary><b>The build tool</b></summary>

`/bf tool` gives you a tool for building right at the model in the game. The project has to be open in your browser.

**With the tool in your hand:**

| Input | Action |
|---|---|
| Left click | Select a part, with sneaking add or remove one |
| `F` | Next mode: Select, Move, Rotate, Scale, Stack |
| Hold right click on an arrow | Drag it |
| Right click on an arrow | One grid step, with sneaking one step back |
| Sneak + mouse wheel | Grid size |
| `Q` | Undo, with sneaking redo |

**With a block in your hand:**

| Input | Action |
|---|---|
| Right click on a part | Place the block there, with sneaking between the grid points |
| Left click on a part | Remove the part |
| `F` on a part | Take its block (Creative) |
| `Q` with parts selected | Change them to this block |

</details>

<details>
<summary><b>Place something in the world with /bfp</b></summary>

This needs the player module and a project. You can place a flow, which reacts to players, but also a single model or animation.

1. Go to the place and look where it should stand.
2. Run `/bfp`, click **Open** next to a project and then **Place**. Typing works too, for example `/bfp place <project> <flow> [name]`.
3. Move and turn it with the buttons in the chat (`/bfp edit <name>`).

A placed animation plays over and over. With `/bfp edit <name>` you can also let it stand still at its start or end.

Everything you place is saved and comes back after a restart. BlockFlow also remembers how often each player got a reward from a flow.
With `/bfp trigger <name> <signal> [player]` you start something from the console or a command block.

</details>

<details>
<summary><b>All commands</b></summary>

**Editor** (`/bf` or `/blockflow`)

| Command | What it does |
|---|---|
| `/bf edit [project]` | Open the editor in your browser |
| `/bf new <project>` | Create a project |
| `/bf origin` | Show the project where you stand |
| `/bf show <player>` | Let a player watch the preview, again = stop |
| `/bf save` | Save the project you are editing |
| `/bf tool` | Get the build tool |
| `/bf undo`, `/bf redo` | Undo or redo your last change |
| `/bf close` | Close your project in the browser |
| `/bf export <project>` | Zip a project for another server |
| `/bf mcp` | Let an AI build in your projects |
| `/bf logout` | Log out all your browsers |

**Admins**

| Command | What it does |
|---|---|
| `/bf setup` | Setup and overview |
| `/bf module <editor\|player> <on\|off>` | Turn a module on or off. The editor stays on while somebody is working in it |
| `/bf reload [project]` | Read projects and settings again, restart the web server |
| `/bf link <player> [project]` | Login link for another player |
| `/bf logout <player>` | Log out another player |
| `/bf agent stop <project>` | Unlock a project if an AI got stuck |

**Player** (`/bfp` or `/blockflowplayer`)

| Command | What it does |
|---|---|
| `/bfp` | What can be placed |
| `/bfp project <project>` | Everything in a project that can be placed |
| `/bfp place <project> <flow> [name]` | Place a flow |
| `/bfp place <project> model <model> [name]` | Place a single model, it stands still |
| `/bfp place <project> animation <animation> [name]` | Place a single animation, it plays over and over |
| `/bfp list` | Everything that is placed |
| `/bfp edit <name>` | Move and turn it with buttons |
| `/bfp move <name>` | Bring it to you |
| `/bfp tp <name>` | Go to it |
| `/bfp remove <name>` | Remove it for good |
| `/bfp reset <name> [player]` | Start from the beginning, also forgets who got a reward |
| `/bfp trigger <name> <signal> [player]` | Send a signal |
| `/bfp reload [project]` | Read the files again, for example after copying a project |

</details>

## Server and safety

<details>
<summary><b>Permissions</b></summary>

At first only operators may use these. Everybody can use what is placed in the world.

| Permission | Allows |
|---|---|
| `blockflow.editor` | Edit projects. Includes creating and exporting (`.create`, `.export`) |
| `blockflow.editor.delete` | Delete projects |
| `blockflow.editor.settings` | Change all settings in the editor |
| `blockflow.editor.mcp` | Let an AI build |
| `blockflow.player` | Place, move and remove flows |
| `blockflow.player.commands` | Put commands into flows and change when they run, also texts that run a command on a click, written books and command blocks. **Commands run as the console, so only give this to people you trust** |
| `blockflow.admin` | Setup, modules, reload, log out others, all settings, change Build Scripts of others |

Be careful with `blockflow.editor.*`: it includes deleting and the settings.

Give `blockflow.editor` only to builders you trust. Following the camera lets them teleport within the project world and fly even in Survival. Flight stays enabled afterwards. Builders can also add items, XP and teleports to flows, including flows already in use.

We recommend keeping the editor on a separate build server. Turn it off in your lobby with `/bf module editor off`. Before you copy an exported project to the lobby, check what each flow gives players and where it sends them.

</details>

<details>
<summary><b>Who can get into the editor?</b></summary>

- By default only the computer the server runs on.
- Everybody needs a login link from the game. It works once and only for 5 minutes.
- You have to be on the server while you edit. If you are kicked or lose the permission, the editor closes too.
- If a login comes from another network than your game, you are asked in the chat first.
- For other players, the editor encrypts the connection (https). The port has to be open, 443 by default.

</details>

<details>
<summary><b>Settings</b></summary>

All settings are explained in the editor under **Settings**, and in `plugins/BlockFlow/config.yml`. After changing the file, run
`/bf reload`. Some examples:

| Setting | Default | Meaning |
|---|---|---|
| `modules.editor`, `modules.player` | true | Which modules are on |
| `limits.max-blocks` | 2000 | Most blocks per model |
| `limits.max-length-ticks` | 72000 | Longest animation (one hour) |
| `precompute.tolerance` | 1/32 block | How exact curves are |
| `editor.keep-automatic-versions` | 30 | Backups per project |
| `editor.operators-allowed` | true | Off: operators need the permissions too |
| `web.host`, `web.port` | 127.0.0.1, 443 | Where the editor can be reached |

</details>

<details>
<summary><b>Quality and network traffic</b></summary>

Minecraft moves block displays smoothly by itself, but only in straight lines. BlockFlow uses that: a straight movement is sent once and
not every tick, and curves are split into as few straight pieces as possible.

Every animation has a quality: Low, Medium, Standard, High or Perfect. Higher means smoother curves and more traffic. The editor
shows how much more or less an animation needs compared to Standard. Perfect sends an update every tick for everything that moves.

Only players in range get anything.

How much each example needs in every quality is in the [benchmarks](BENCHMARKS.md#network-traffic-for-each-quality).

</details>

<details>
<summary><b>Let an AI build for you</b></summary>

`/bf mcp` gives you a personal link. Add it to an AI app that supports MCP connectors, for example Claude, and tell it what to build.

- Every new chat has to ask you in the game first. It has to ask again after 15 minutes without doing anything.
- It can build models, animations and flows, and tries every flow before it saves: too early, twice, walking away.
- It may only put commands into a flow, or change when they run, if you have `blockflow.player.commands`.
- While the AI works on a project, it is locked for everyone else. Unsaved work is saved before.
- The AI can neither delete projects nor change settings, and a backup is made before it saves.
- The Claude app only connects to a public https address on port 443. AI programs on the same computer work without that.

</details>

<details>
<summary><b>Good to know</b></summary>

- You can walk through the models. Block displays have no collision. If you need it, put barriers there.
- Clicks work on the shape of the model as it was built. The clickable area does not move with the animation.
- Some blocks, such as chests, banners and heads, are colored boxes in the browser. In Minecraft they look normal.

</details>

## For developers

<details>
<summary><b>Add the API to your project</b></summary>

There are two ways to get it.

**Build it yourself**, no account needed. You need JDK 25 and Maven:

```
git clone --depth 1 --branch v0.2.2-beta https://github.com/Waifjyux/BlockFlow-API.git
cd BlockFlow-API
mvn install
```

**Or use the [package](https://github.com/Waifjyux/BlockFlow-API/packages).** GitHub asks for a login even for public packages: create a
[classic token](https://github.com/settings/tokens) with `read:packages` and put it into your `~/.m2/settings.xml` as the server
`github`. Never put it into your project. Then add the repository to your `pom.xml`:

```xml
<repository>
    <id>github</id>
    <url>https://maven.pkg.github.com/Waifjyux/BlockFlow-API</url>
</repository>
```

For both, add the dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>de.waifjyux</groupId>
    <artifactId>blockflow-api</artifactId>
    <version>0.2.2-beta</version>
    <scope>provided</scope>
</dependency>
```

Keep the scope `provided`: the classes come from the BlockFlow plugin on the server and must not be packed into
your own jar. This jar is only for compiling, it is not a plugin.

Add BlockFlow to your `plugin.yml`:

```yaml
depend: [BlockFlow]
```

</details>

<details>
<summary><b>Play an animation</b></summary>

Once, with the default options. The blocks disappear at the end:

```java
BlockFlowProject project = BlockFlow.get().getProject("rune_portal");
project.getAnimation("open").play(player.getLocation());
```

With options, and control while it runs:

```java
RunningAnimation portal = project.getAnimation("opened").play(location,
        PlayOptions.builder()
                .loop(true)
                .speed(1.5)
                .onlyVisibleTo(player)
                .build());

portal.pause();
portal.resume();
portal.setAnimationTick(40); // jump to tick 40
portal.stop();
```

| Option | Default | Meaning |
|---|---|---|
| `loop` | false | Start over at the end |
| `speed` | 1 | 2 = twice as fast |
| `startAtTick` | 0 | Where it starts |
| `rotateWithLocation` | true | The yaw of the location turns everything |
| `quality` | from the file | Smoother curves or less traffic |
| `onlyVisibleTo` | everyone | Only these players see it |

`getProject` and `getAnimation` return `null` if there is nothing with that name. All methods may be called from any thread.

</details>

<details>
<summary><b>Loading</b></summary>

Projects load in the background. You do not have to wait: `play` starts as soon as the animation is ready.

If you want to know when that is, or whether something went wrong:

```java
project.getAnimation("open").whenReady()
        .thenAccept(animation -> animation.play(location))
        .exceptionally(error -> {
            getLogger().warning("Could not load: " + error.getMessage());
            return null;
        });
```

The callbacks run on the main thread (on Folia: the global one, see below). The project, model and animation objects stay the same after a reload, so you can keep them.

</details>

<details>
<summary><b>Show a model without an animation</b></summary>

```java
ShownModel statue = project.getModel("main").show(location);
statue.remove();
```

`show(location, players)` shows it only to these players.

</details>

<details>
<summary><b>Who sees it</b></summary>

`setVisibleTo(players)` and `setVisibleToEveryone()` work on running animations, shown models and stages, at any time.
To start an animation for some players only, use `PlayOptions.builder().onlyVisibleTo(players)`.

</details>

<details>
<summary><b>Stages: several animations in one place</b></summary>

With `play` on an animation, the blocks disappear at the end. A `Stage` is a fixed place in the world that shows one animation
after the other without a gap. At the end of an animation the blocks stay where they are.

| Method | What it does |
|---|---|
| `play(animation[, options])` | Play it right away |
| `playWhenFinished(animation, options)` | Play it when the current one is over |
| `show(model)`, `hide()` | Show a standing model, show nothing |
| `setGlideTicks(ticks)` | How long blocks take to move over if the next animation starts somewhere else |
| `setClickable(true)` | Players can click it, see `StageClickEvent` |
| `setVisibleTo(players)` | Only these players see it |
| `moveTo(location)` | Put it somewhere else, what it shows goes on |
| `remove()` | Remove it for good |

Changes are applied in the next tick. A stage is not saved: create it again after a restart.

</details>

<details>
<summary><b>Example: a loot crate</b></summary>

This crate waits for a click, opens once and gives a diamond. It uses the example project `loot_crate` from `/bf setup`.
Create it with `new LootCrate(plugin, location)`.

**On Folia**, events and callbacks of BlockFlow arrive on the global thread. All methods of BlockFlow can be called from any thread, but
to change a player or a block, use its scheduler:
`player.getScheduler().run(plugin, task -> player.give(item), null)`. This works on Paper too.

```java
public final class LootCrate implements Listener {

    private static final PlayOptions LOOP = PlayOptions.builder().loop(true).build();

    private final Stage stage;
    private final Animation open;
    private final Animation opened;
    private boolean used;

    public LootCrate(JavaPlugin plugin, Location location) {
        BlockFlowProject project = BlockFlow.get().getProject("loot_crate");
        open = project.getAnimation("open");
        opened = project.getAnimation("opened");

        stage = BlockFlow.get().createStage(location);
        stage.setClickable(true);
        stage.play(project.getAnimation("idle"), LOOP);

        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onClick(StageClickEvent event) {
        if (event.getStage() == stage && !used) {
            used = true;
            stage.play(open);
            event.getPlayer().give(ItemStack.of(Material.DIAMOND));
        }
    }

    @EventHandler
    public void onFinished(StageFinishedEvent event) {
        if (event.getStage() == stage && event.getAnimation() == open) {
            stage.play(opened, LOOP);
        }
    }

    public void remove() {
        HandlerList.unregisterAll(this);
        stage.remove();
    }
}
```

`used` makes sure that there is only one diamond, even if two players click in the same tick.

</details>

<details>
<summary><b>Flows in code</b></summary>

Flows made in the editor can be placed and controlled by your plugin too:

```java
PlacedFlow chest = project.getFlow("chest").place(location,
        FlowOptions.builder()
                .name("spawn_chest")   // remembers "at most X times per player" after a restart
                .forEachPlayer(true)   // everyone has their own
                .build());

chest.sendSignal("open", player); // triggers arrows that wait for the signal "open"
chest.reset(player);              // this player starts from the beginning
chest.remove();
```

A flow placed by code is not saved: place it again after a restart, with the same name.

</details>

<details>
<summary><b>Events</b></summary>

| Event | When |
|---|---|
| `AnimationStartEvent` | An animation becomes visible. Can be cancelled |
| `AnimationLoopEvent` | A looping animation starts over |
| `AnimationEndEvent` | An animation has ended, `getReason()` says why |
| `StageClickEvent` | A player clicked a stage |
| `StageFinishedEvent` | An animation on a stage is over (not for looping ones) |
| `FlowStateChangeEvent` | A placed flow went on to another step |
| `ProjectUpdatedEvent` | A project was saved in the editor or reloaded |

The animation events belong to `Animation.play`. Stages have their own.

</details>

<details>
<summary><b>New versions</b></summary>

From 1.0 on, new versions only add to the API. A plugin made for 1.0 runs with every 1.x without building it again.
For this to work, please do not implement the interfaces or create the events yourself, and give a `switch` over one of
the enums a `default`: they may get more values.

</details>

## Planned

There are no dates yet, and details can change.

- **Flow connectors for other plugins:** your plugin adds its own conditions and actions to the flow editor. A quest
  plugin could offer "quest is done" as a condition and "start quest" as an action.

Do you miss something? [Tell us your idea](https://github.com/Waifjyux/BlockFlow-API/issues/new/choose).

## Something does not work?

[Open an issue](https://github.com/Waifjyux/BlockFlow-API/issues/new/choose), the form asks for everything that is needed.

It helps the most if you attach your project:

1. Save it in the editor and run `/bf export <project>`.
2. Drag `plugins/BlockFlow/export/<project>.zip` into the form.

The zip holds only your models, animations and flows. Issues are public, so attach only what everyone may see.

## AI

BlockFlow is my own idea and design, tested in the game over many rounds. An AI assistant (Claude) wrote most of the code
and helped with the example models and the texts. No image generator was used: the pictures show the real game and editor.

## Credits

The world in some of the pictures is
[Old Rundown Train Service Station](https://www.planetminecraft.com/project/old-rundown-train-service-station-5612892/)
from Planet Minecraft. The shader is [Complementary Reimagined](https://modrinth.com/shader/complementary-reimagined).

## License

The code in this repository, the API, is under the [MIT license](LICENSE).

The plugin itself (the jar under Releases) is not open source: all rights reserved. It is free. Use it on any server,
also on one that earns money. Please do not sell it and do not upload it anywhere else, link to this page instead. It
comes without any warranty.
