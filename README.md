# Pokémon Battle (JavaFX)

POS project at HTL Spengergasse: a small Pokémon game as a JavaFX desktop app. You build a team from the 151 Gen 1 Pokémon and then fight random wild Pokémon one after another. Names, sprites and moves come live from the [PokéAPI](https://pokeapi.co).

> **Note:** This is an early school project from my 2nd year at HTL Spengergasse (2024/25), when we were just learning Java and JavaFX. It's left as it was handed in, so the code and design are still beginner-level.

| Team builder | Battle |
|---|---|
| ![Team builder with six Pokémon picked](docs/screenshots/team-builder.png) | ![Battle against a wild Lapras with the move buttons open](docs/screenshots/battle.png) |

## How it works

1. **Team builder** (`player/creating_player.java`): pick 6 Pokémon from the list, with a sprite preview, or load a team you saved before from a CSV file. The battle starts once the team is full.
2. **Battle** (`battle/BattleWindow.java`): fight a random enemy with your Pokémon's real moves from the API. Damage depends on the move's power plus a bit of luck. Both sides have a health bar, and you can switch Pokémon during the fight. When a Pokémon faints you pick another one from your team. Every defeated enemy heals you by 20 HP and the next one appears; a counter shows how many you've beaten.
3. **Game over** (`battle/gameOverStage.java`): when your whole team is down, you can save the team to a CSV file and try again.

An example team is in `src/ressources/saved teams/my_team.csv`.

## Run it

Needs Java 21 and the [JavaFX SDK](https://openjfx.io).

1. Open the folder in IntelliJ IDEA.
2. Add the JavaFX SDK's `lib` folder as a library (File > Project Structure > Libraries).
3. Run `player.creating_player`. If JavaFX doesn't start, add these VM options: `--module-path <path-to-javafx>/lib --add-modules javafx.controls`

You need internet, because all Pokémon data is loaded from the PokéAPI.

---

Pokémon is a trademark of Nintendo, Creatures and Game Freak. This is a school project and not affiliated with them.
