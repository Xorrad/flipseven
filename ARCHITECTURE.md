# Architecture

Flip Seven is a Compose Desktop app, split into two parts: the game rules (`core`)
and the screens (`views`). The rules never depend on the screens.

## Structure

```
desktopApp/src/main.kt          Opens the window (and the card gallery when FLIPSEVEN_DEV is set)

shared/src/core/                Game rules, no UI code
  Card.kt                       DeckCard = Card (numbers 0-12) | Bonus (+2..+10, ×2) | Action (Freeze, Flip Three, Second Chance)
  Player.kt                     A player's hand, status (active / stayed / busted), points, bust rule
  FlipSeven.kt                  The whole game state and its moves

shared/src/views/               Compose UI
  AppScreen.kt                  App(): holds the game state and picks the screen to show
  SetupScreen.kt                Number of players / rounds
  GameScreen.kt                 The table: deck, Stay button, players around it
  ResultScreen.kt               Victory label, score table (each round + total), confetti
  CardViews.kt                  Card fronts/back and card animations (flip, reveal, fly, break)
  PlayerIconViews.kt            Each player's shape, name and colour
  ConfettiViews.kt              Confetti animation
  CardGalleryScreen.kt          Dev screen showing every card design

shared/test/                    Rule tests (bonus scoring, action cards, Second Chance, rounds)
```

## Game state

`FlipSeven` is an immutable data class. Every move returns a new game instead of
changing the current one:

| Move                   | Effect                                                              |
|------------------------|---------------------------------------------------------------------|
| `hit()`                | Current player draws the top card                                   |
| `stay()`               | Current player stops and keeps their points for the round          |
| `chooseTarget(player)` | Plays the waiting Freeze / Flip Three on a player                   |
| `nextRound()`          | Adds the round's points to the totals and deals a new round        |

Other useful values: `turn` (current player), `pendingAction` (an action card
waiting for a target), `roundOver`, `isOver`.

Because the state is immutable, the UI just keeps one `game` variable in `App()`
and replaces it after each move: `game = game.hit()`. Compose redraws whatever changed.

## Flow

```
SetupScreen ──Start──▶ GameScreen ──last round over + click──▶ ResultScreen
     ▲                                                              │
     └───────────────────────────New game───────────────────────────┘
```

One turn on the GameScreen:

1. The player clicks the deck: the top card flips (`RevealedCard`), flies to their hand
   (`FlyingCard`), then `game.hit()` is applied. Clicking again skips the animation.
2. Depending on the card:
   - **Number**: added to the hand. A duplicate busts the player, unless they hold a
     Second Chance (it breaks and the duplicate is discarded).
   - **Bonus**: added to the hand, never busts.
   - **Second Chance**: kept by the player (one at most).
   - **Freeze / Flip Three**: the player clicks a highlighted player to play it on.
     Flip Three reveals the next 3 cards side by side, flies them to the target, and only
     then checks for a bust.
3. The turn passes to the next active player. Or the player clicks **Stay** instead of drawing.
4. When nobody is active (or the deck is empty), the round is over: hands stay visible
   until a click, then `nextRound()` starts the next one.

## Scoring

Round score = number cards + bonus cards, doubled if the player has ×2.
A busted player scores 0 for the round.

## Animations

All animations live in the UI. The game state changes only once an animation ends
(or is skipped), so the rules stay simple and testable without any UI.

## Build

- `./kotlin run -m desktopApp` runs the game (`FLIPSEVEN_DEV=1` also opens the card gallery)
- `./kotlin test` runs the tests
- `.github/workflows/ci.yml` runs the tests, then builds a jar (Linux, Windows) and a
  Windows `.exe` on each push
