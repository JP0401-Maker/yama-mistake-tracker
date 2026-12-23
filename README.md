# Yama Mistake Tracker

A RuneLite plugin that keeps a **post-fight log** of mistakes in the Old School RuneScape Yama fight. A line is added only after the hit, death, or other punish has already happened.

The side panel lists mistakes from the current fight. Chat messages are optional and stay in the past tense. Overhead text is on by default and makes the character say a first-person line after the punish.

## What the first version records

- Deaths during the fight.
- Prayer misses, after a magic, ranged, or melee hit has already landed and the matching protection prayer was not up.
- A fire or shadow special that already dealt damage. If the matching glyph protection can be inferred as missing after the fact, the log says so. If it cannot, the log says only that the special hit.
- A void flare explosion, after that damage has already happened.

Example chat lines, all past tense:

- `The flame cue had already shown, and Protect from Magic was not up.`
- `The shadow cue had already shown, and Protect from Missiles was not up.`
- `A melee hit landed, and Protect from Melee was not up.`
- `The fire special hit, and the Glyph of Fire protection was not up.`
- `The shadow special hit, and the Glyph of Shadow protection was not up.`
- `The special hit.`
- `A death was recorded during the fight.`

Overhead lines the character says after the punish:

- `I should have prayed differently. I saw flames.`
- `I probably should have stepped on a glyph when I saw fire.`
- `I probably should have stepped on a glyph when I saw shadow.`

## What this plugin will not do

This plugin does not coach the live fight. Overhead lines are spoken only after the hit. It does not:

- Tell you when to change prayers, or which prayer to use next.
- Say "pray Magic" or name the prayer to use before the attack.
- Predict the next attack, its timing, or its style.
- Count Yama's attacks.
- Advance a prayer reminder after one click.
- Highlight glyphs, mark safe tiles, or tell you when or where to step before the punish.
- Show a glyph immunity timer, or highlight a player while a glyph buff is active.
- Switch prayers, click tiles, or send any game action.

It also does not repeat existing plugins:

- Yama Utilities: damage contribution, duo joining, scenery and fade hiding.
- Yama Phase Reminder: current phase display.
- Timers CA: Yama kill and phase timers.
- Yama P3 Prayer Reminder: manual phase 3 prayer buttons.

Players who want glyph tiles marked can use the built-in Ground Markers plugin and mark those tiles themselves.

## Detections left unimplemented

These are left out because the matching id or the mapping from id to mechanic could not be confirmed from the current wiki and RuneLite API docs:

- Shadow wave hits and fire streak hits. Cache graphics named shadow wall and fire wall exist, but the wiki does not confirm those graphics are the shadow wave and fire streak hazards.
- Shadow Crash hits. Phase 3 fireball projectile ids were not confirmed.
- Judge of Yama fireball hits.
- Separate fire and shadow void flare NPC ids. Both flares use NPC id 14179, so a flare explosion is logged without naming a glyph.
- Glyph object ids 56335 and 56336 are both named only "Glyph". Which object is the Glyph of Fire and which is the Glyph of Shadow is not confirmed, so glyph objects are not used for detection.

## In-game testing

In-game testing is for the player. This repository's unit tests cover mistake classification and chat wording without the live game. Launch the development client with `./gradlew run` and check that mistakes appear only after the punish, that chat stays in the past tense, and that overhead text speaks only after the hit. Nothing tells you the next prayer or the next glyph.

## Plugin Hub

This repository is public and uses the BSD 2-Clause license. A Plugin Hub submission is a file named `yama-mistake-tracker` in `runelite/plugin-hub`, containing the GitHub repository URL and the full commit hash of the version to review.

## Development

Java 11 and the Gradle wrapper from RuneLite's example-plugin layout.

```
./gradlew test
./gradlew run
```
