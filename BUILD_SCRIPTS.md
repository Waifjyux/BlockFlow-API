# Build Scripts

A Build Script is one `.js` file with a few fields. Somebody starts it in the editor, fills in the fields and gets a finished build: a model, and if you like an
animation and something that happens on a click.

**Contents:** [The smallest script](#the-smallest-script) · [How a script runs](#how-a-script-runs) · [Fields](#fields) · [Building](#building) · [Movement](#movement) ·
[Several animations](#several-animations) · [kit.project](#the-end-kitproject) · [A bigger example](#a-bigger-example) · [Fonts](#fonts) · [If something goes wrong](#if-something-goes-wrong) · [What a script cannot do](#what-a-script-cannot-do)

In the editor, open the tab **Scripts**. A click on a card starts a script, the small pencil edits it. **+ New script** opens an example that works, with a preview next to it.

More scripts and fonts are on the [Hub](https://blockflow-hub.com). You can publish your own there with **My uploads** in the editor.

## The smallest script

```js
export default {
  format: 1,
  name: 'My text',

  fields: {
    words: { type: 'text', label: 'Your text', default: 'Hello', max: 16 },
    letters: { type: 'block', label: 'Letters', options: ['diamond_block', 'gold_block', 'white_concrete'] },
  },

  build(values, kit) {
    const title = kit.text(values.words, { block: values.letters });
    return kit.project({ model: title, animation: kit.float(title) });
  },
};
```

- `format`: always `1`. Scripts with format 1 are meant to build the same in every BlockFlow 1.x.
- `name`: the name on the card.
- `fields`: what people can choose.
- `build`: makes the build. `values` holds what was chosen, `kit` has everything you can build with. It has to `return` something.

If something is wrong, the editor says in which line and what to try.

## How a script runs

1. BlockFlow reads `name` and `fields` and shows a form.
2. Every time somebody changes a value, `build(values, kit)` runs again and the preview shows the result.
3. **Build** makes a normal project out of exactly what the preview shows. You find it under Models and can change everything.

It is normal JavaScript, so `const`, `if`, `for`, lists and calculations all work. What helps most:

```js
const width = title.width + 2;                      // remember something
if (values.big) parts.push(kit.block('stone'));     // only if a yes/no field is on
for (let i = 0; i < 5; i++) {                       // five blocks next to each other
  parts.push(kit.block('stone', { at: [i, 0, 0] }));
}
const height = { Small: 1, Large: 3 }[values.size]; // a number for each option of a choice
```

## Fields

| Type | Settings | You get |
|---|---|---|
| `text` | `max` (letters, at most 256) | a text |
| `number` | `min`, `max`, `step` | a number |
| `block` | `options: ['stone', 'gold_block']` (at most 60) | the chosen block, like `'minecraft:stone'` |
| `item` | | a text like `'minecraft:diamond'` |
| `choice` | `options: ['Small', 'Big']` | the chosen option |
| `choices` | `options: ['Float', 'Turn']` | a list of all chosen options, it can be empty |
| `yes/no` | | `true` or `false` |

Every field can have a `label` and a `default`. The default of `choices` is a list: `default: ['Float']`.

`options` of a `block` field are the blocks people can choose from, they cannot take any other. Without `options` they get a list of 48 common blocks. Without `default` the first one is chosen.

## Building

Sizes and places are in blocks and always in the order `[left/right, up/down, front/back]`. The front is the side you look at in the preview.

| Function | What it makes |
|---|---|
| `kit.block('stone', { at, size, turn, bright, name })` | One block. `at` is its lower left back corner, `size` a number or three |
| `kit.text('Hello', { block, size, depth, wrap, at, turn, bright, name })` | Letters made of blocks. `size` is the height of a letter, `wrap` the longest line in letters |
| `kit.group([a, b], { at, turn, middle, name })` | Several parts that belong together. `middle` is the point it turns and grows around, like the hook of a hanging sign. Without it that is its middle |

- `turn` is in degrees, around the middle of the part. `bright: true` makes a part look bright in the dark.
- Every part knows its `width`, `height` and `depth`, for example `title.width`.
- **Who picks the font?** Whoever starts the script. As soon as a script uses `kit.text`, a font menu is on top of the form. Your script cannot turn it off, and does not have to do anything for it.
- Every font has its own sizes. So build around `title.width` and `title.height`, not around a number of letters. `size` is the height of a big letter; letters like g or Ş also reach below the line and count in `title.height`.
- The two fonts that are always there have the letters of the European languages with all their marks, Greek and Cyrillic. A character a font does not have is left out, and the preview says so.

## Movement

| Function | What it does | Settings |
|---|---|---|
| `kit.float(part)` | slowly up and down | `height`, `seconds` |
| `kit.spin(part)` | all the way around | `seconds`, `around` |
| `kit.swing(part)` | a little left and right | `angle`, `seconds`, `around` |
| `kit.pulse(part)` | grows and shrinks | `size`, `seconds` |
| `kit.jump(part)` | one quick jump | `height`, `seconds` |
| `kit.wave(text)` | the letters jump one after the other | `height`, `seconds` |
| `kit.chase([a, b, c])` | the parts grow for a moment one after the other, like lights that run around | `size`, `seconds` |
| `kit.appear(part)` | grows out of nothing. The letters of a text or the parts of a list come one after the other | `seconds`, `wait` |
| `kit.vanish(part)` | shrinks to nothing, the other way around | `seconds`, `wait` |

`around` is `'y'` (like a carousel, the default), `'x'` (forward, like a sign in the wind) or `'z'` (like the hand of a clock). `wait` is the time in seconds before a part starts: first the board, then what is on it.

`kit.appear` and `kit.vanish` play once. All others end the way they began and can play in a loop.

Several at the same time: `animation: [kit.float(a), kit.spin(b)]`. The longest one has to be twice, three times … as long as the others.

## Several animations

`animations` puts as many as you like into the project (at most 20), each with a name:

```js
return kit.project({
  model: sign,
  animations: {
    float: kit.float(sign),
    turn: [kit.spin(sign), kit.chase(lamps, { seconds: 2 })],
    appear: kit.appear(sign),
  },
});
```

The preview has a button for each. The script does not decide when they play: whoever builds it connects them in a flow, for example appear, then float, and turn on a click.

With a `choices` field people pick the ones they want:

```js
const all = { Float: kit.float(sign), Turn: kit.spin(sign) };
const chosen = {};
for (const name of values.animations) chosen[name] = all[name];
return kit.project({ model: sign, animations: chosen });
```

Names become small letters, spaces become `_`. `idle` and `click` are taken by `animation` and `click` below.

## The end: kit.project

```js
return kit.project({
  name: values.words,
  model: [title, ground],
  animation: kit.float(title),
  click: {
    commands: ['say <player> clicked the sign'],
    animation: kit.jump(title),
  },
});
```

`animation` plays in a loop and is saved as `idle`. `animations` are more of them with names, see above. `click` is what happens on a right click, it makes a flow. `<player>` becomes the name of the player.

`ground` is for builds that stand on the ground. It is the part that counts for the middle, for example the foundation: `ground: foundation`. If it is whole blocks big, it stands exactly on those blocks in the world, whatever sticks out above it.

**Commands run as the console of the server.** So everybody who builds your script sees all commands first and has to agree, and needs the permission
`blockflow.player.commands`. Commands with invisible characters are refused.

## A bigger example

A lamp post with a block to choose, a number, a yes/no field and two animations:

```js
export default {
  format: 1,
  name: 'Lamp post',

  fields: {
    post: { type: 'block', label: 'Post', options: ['oak_planks', 'stone_bricks', 'polished_blackstone'] },
    light: { type: 'block', label: 'Light', options: ['sea_lantern', 'glowstone', 'shroomlight'] },
    height: { type: 'number', label: 'Height', default: 3, min: 1, max: 10 },
    roof: { type: 'yes/no', label: 'With a roof', default: true },
  },

  build(values, kit) {
    const post = kit.block(values.post, { size: [0.3, values.height, 0.3], at: [0.35, 0, 0.35] });
    const light = kit.block(values.light, { size: 0.6, at: [0.2, values.height, 0.2], bright: true });
    const parts = [post, light];
    if (values.roof) {
      parts.push(kit.block(values.post, { size: [1, 0.15, 1], at: [0, values.height + 0.6, 0] }));
    }
    const lamp = kit.group(parts);

    return kit.project({
      name: 'Lamp post',
      model: lamp,
      animations: { glow: kit.pulse(light), appear: kit.appear(parts) },
    });
  },
};
```

Two signs belong to the examples in `/bf setup` and are longer: `lobby_sign` and `frost_sign`. Open them with the pencil on the card.

## Fonts

A font is a script too, with `type: 'font'` and drawings instead of `fields` and `build`. **+ New font** in the tab Scripts opens one that works.

```js
export default {
  format: 1,
  type: 'font',
  name: 'My font',

  height: 5, // how many rows a big letter has
  gap: 1,    // space between two letters
  space: 2,  // space between two words

  letters: {
    H: ['#..#', '#..#', '####', '#..#', '#..#'],
    I: ['#', '#', '#', '#', '#'],
    U: ['#..#', '#..#', '#..#', '#..#', '.##.'],
    A: { lines: [[0.5, 0, 2.5, 5, 4.5, 0], [1.4, 1.8, 3.6, 1.8]] },
  },
  marks: {
    dots: ['#..#'],
  },
};
```

- Once it is saved, it is in the font menu of every script with a text. In the list of scripts it has the mark **Font**.
- A click on its card makes a plain text in this font, as a new project.
- Other build scripts cannot be loaded into a script, only fonts.

**A letter out of pixels** is a list of rows, `#` is a pixel and `.` is nothing. If some rows are below the line, like in g, write `{ rows: [...], drop: 2 }`.

**A letter out of strokes** is smooth: `{ lines: [...], curves: [...] }`. Each stroke is a list of points, x and y one after the other, from the lower left corner. The corners of `lines` are sharp, those of `curves` are round. Slanted `lines` are cut level at both ends, so a V is `[[0.5, 7, 2.6, 0, 4.7, 7]]` and stands flat on the ground.
`thick` is how wide a stroke is and `round` how round the corners are, both for the whole font. A single letter can have its own `thick`.

**Marks** are drawn once and put on every letter that needs them, so with `dots` you get Ä, Ö and Ü. There are: `grave`, `acute`, `circumflex`, `tilde`, `line`, `breve`, `dot`, `dots`, `ring`, `double_acute`, `caron`, `dot_below`, `comma_below`, `cedilla` and `ogonek`.
Out of strokes, a mark above a letter begins at 0, and one below it goes down from 0.

If you only draw big letters, small ones become big. Whoever uses a font does not run its script: only the drawings get to the other script, after a check.

## If something goes wrong

| Message | What to do |
|---|---|
| There is no kit.blok | A name is written wrong. The message lists what there is |
| stone is not defined | Quotes are missing: `kit.block('stone')` |
| build has to give back a finished build | The last line of `build` has to be `return kit.project({ ... })` |
| There is no field "txt" | `values.txt` has to be the name of a field |
| These movements do not fit together | Change `seconds`, so that the longest one is twice, three times … as long as the others |
| two movements want to move the same part in the same way | Put the part into a `kit.group` and move the group with the second one |
| moves a part that is not in the model | Give `model` the same part that you gave to the movement |

## What a script cannot do

- It runs in the browser of the person who starts it, sealed off: no internet, no files, no access to the page. Nothing of it runs on the Minecraft server.
- It is stopped after 3 seconds.
- A script is one file with at most 100 KB. It cannot load others.
- A build has at most as many blocks as the server allows (2,000 if nobody changed it) and at most 20 commands.

## Passing scripts on

**Export** saves the script as a file, **Import** opens such a file. It is only on the server after you save it. The files are in `plugins/BlockFlow/scripts`.

Only the player who made a script and players with `blockflow.admin` can change or delete it. Everybody who may create projects can build with it.

A build remembers its script and values. **Change values** on its card builds it again. Changes made by hand get lost then, but the state before stays under Versions.

Read what a script of somebody else does before you agree to its commands.
