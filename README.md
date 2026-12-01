# Battleship---Object-Oriented-Programming
Description -
Our final game will be a single human vs. bot opponent battleship game. The human player will manually place ships, and the bot will randomly place them. Once ships are placed, the human and bot will take turns firing on the enemy grid, once again human choosing manually and bot randomly. Once one has sunk all ships, the game ends with a win/loss message.

![Battleship in the browser](screenshot.png)

## Running
- Start the server: `./gradlew bootRun`   (then visit http://localhost:8080)
- Run tests:        `./gradlew test`
  Or use the Gradle tool window in IntelliJ.

On Windows without WSL, use `gradlew.bat bootRun` and `gradlew.bat test`.

## How to play
1. **Place your fleet.** The status line tells you which ship is next (Carrier, Battleship, Cruiser, Submarine, Destroyer, largest first). Click a cell on Your fleet to place the ship starting there. The ship runs right from that cell when Horizontal is selected, or down when Vertical is selected. Click the button or press R to switch.
2. **Fire.** Once all 5 ships are placed, click any cell in Enemy waters. The bot fires back right away.
3. **Read the board.** Gray = your ship, red ✕ = hit, white dot = miss. The bot's ships stay hidden until you hit them.
4. **Win.** Sink all 5 enemy ships before the bot sinks yours. A banner shows the result. Click New Game to play again.

If a move isn't allowed (a ship that runs off the board or overlaps another one), the page shows an error and nothing changes.

## How it's built
- **Back end:** Spring Boot. `GameController` exposes four endpoints, and every one returns the full game state as JSON.

  | Method | Path | Body |
    |---|---|---|
  | POST | `/api/game/new` | none |
  | POST | `/api/game/place` | `{"ship":"CARRIER","row":0,"col":0,"orientation":"HORIZONTAL"}` |
  | POST | `/api/game/fire` | `{"row":3,"col":7}` |
  | GET | `/api/game/state` | none |

- **Front end:** plain HTML, CSS and JavaScript in `src/main/resources/static/`, served by Spring Boot at `/`. `app.js` has one `render(state)` function that redraws both grids, the battle log and any error after every response.

## Design patterns
- **Strategy:** placement and targeting strategies. The bot uses random ones, and the human uses a click-based targeting strategy.
- **Factory:** `PlayerFactory` builds both players. `FleetFactory` builds the standard 5-ship fleet.
- **Observer:** `Game` notifies every `GameEventListener` (`MessageLog`, `ConsoleGameLogger`) after each shot, sink and game over.
- **MVC (Model-View-Controller):** the **model** is the game logic in `game`, `model` and `players` (`Game`, `Board`, `Ship`, the players and strategies). The **view** is the page in `static/` (`index.html`, `app.js`, `style.css`), which only draws the JSON state it receives. The **controller** is `GameController`, which takes each click from the browser, passes it to `GameService` to update the model, and sends the new state back to the view.

## Dependency injection:
- Spring passes `GameService` into `GameController`, and `GameConfig` provides `Random`, `FleetFactory` and `PlayerFactory` as beans.

Current Assumptions:
- board is fixed at 10x10
- used normal battleship ships
- one game at a time (no logins or game IDs)
