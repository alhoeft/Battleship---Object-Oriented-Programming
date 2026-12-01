# Final presentation: demo script (about 3 minutes)

**Before you present:** run `./gradlew bootRun`, open http://localhost:8080, and click **New Game** so the board is empty. Keep the terminal visible next to the browser if you can, so the class can see `ConsoleGameLogger` printing each event.

## 1. Intro (15 s)
> "This is our Battleship game. It runs as a Spring Boot app, and the page in the browser is plain HTML and JavaScript that talks to four REST endpoints."

## 2. Place ships (45 s)
1. Point at the status line: "It tells me which ship is next. Ships go largest first."
2. Click **A1** on *Your fleet*. The Carrier appears across A1 to A5.
3. **Show an error:** click **A8**. A 4-long Battleship won't fit, so the error message appears and nothing changes.
   > "Bad moves come back as normal state with an error message, so the page never crashes."
4. Click **C1** for the Battleship.
5. Press **R** (or click the button) to switch to **Vertical**. Click **E1** for the Cruiser and **E4** for the Submarine.
6. Switch back to **Horizontal** and click **J6** for the Destroyer.
   > "Once the fifth ship is placed, the game moves from PLACING to IN_PROGRESS."

## 3. Trade shots (60 s)
1. Click a few cells in *Enemy waters*. After each one, point out:
    - Red ✕ is a hit, a white dot is a miss.
    - The bot fires back in the same request, and its shot shows up on *Your fleet*.
    - The battle log updates. Those messages come from `MessageLog`, one of our Observer listeners.
2. Try clicking a cell you already fired at. Nothing happens, because that cell is disabled.
   > "The bot never repeats a shot either. Its targeting strategy remembers where it fired."
3. Point out the two boards:
   > "Your board shows your ships, but enemy waters never shows the bot's. They use two different enums, `OwnCellView` and `CellView`, so the enemy view has no way to show a ship at all."

## 4. Sink a ship (30 s)
Once you get a hit, fire at the neighboring cells until the ship sinks. Point at the highlighted log line ("Bot's Destroyer was sunk!").
> "Game fires an onShipSunk event, and every listener reacts on its own: MessageLog writes this line, and ConsoleGameLogger prints to the terminal."

*Tip: if hits are slow to come, mention the sink when it happens later in the game, or rehearse and note where a ship is the first time.*

## 5. Game over (20 s)
Keep firing until one fleet is gone. The banner shows **You win!** or **You lose.**
> "onGameOver ends the game, and the enemy grid locks."

Click **New Game** to show the boards reset without reloading the page.

## 6. Wrap-up: where the patterns are (20 s)
- **Strategy:** placement and targeting strategies (random for the bot, click-based for the human).
- **Factory:** `PlayerFactory` builds both players, `FleetFactory` builds the standard 5-ship fleet.
- **Observer:** `Game` notifies every `GameEventListener` (`MessageLog`, `ConsoleGameLogger`).
- **Spring DI:** `GameController` gets `GameService` through its constructor, and `GameConfig` provides the beans.