# Battleship class diagram

```mermaid
classDiagram
  %% ---------- Spring layer ----------
  class GameController {
    -GameService gameService
    +GameController(GameService)
    +newGame() GameStateResponse
    +place(PlaceRequest) GameStateResponse
    +fire(FireRequest) GameStateResponse
    +state() GameStateResponse
    +badRequestBody(HttpMessageNotReadableException) GameStateResponse
  }
  class GameService {
    -PlayerFactory playerFactory
    -FleetFactory fleetFactory
    -Game game
    -MessageLog messageLog
    +GameService(PlayerFactory, FleetFactory)
    +newGame() GameStateResponse
    +placeShip(ShipType, int row, int col, Orientation) GameStateResponse
    +fire(int row, int col) GameStateResponse
    +getState() GameStateResponse
  }
  class GameConfig {
    <<configuration>>
    +random() Random
    +fleetFactory() FleetFactory
    +playerFactory(FleetFactory, Random) PlayerFactory
  }
 
  %% ---------- Data sent to and from the browser ----------
  class PlaceRequest {
    <<record>>
    ShipType ship
    int row
    int col
    Orientation orientation
  }
  class FireRequest {
    <<record>>
    int row
    int col
  }
  class GameStateResponse {
    <<record>>
    GameState phase
    List~ShipType~ shipsToPlace
    String[][] playerBoard
    String[][] enemyBoard
    List~String~ messages
    String winner
    String error
    +from(Game, MessageLog)$ GameStateResponse
    +withError(String) GameStateResponse
    -ownView(Board)$ String[][]
    -toStrings(Enum[][])$ String[][]
  }
 
  %% ---------- Factory pattern ----------
  class PlayerFactory {
    -FleetFactory fleetFactory
    -Random random
    +PlayerFactory(FleetFactory, Random)
    +createHuman(String name) HumanPlayer
    +createBot() BotPlayer
  }
  class FleetFactory {
    +createStandardFleet() List~Ship~
  }
 
  %% ---------- Core game ----------
  class Game {
    -HumanPlayer human
    -BotPlayer bot
    -List~Ship~ humanShipsToPlace
    -List~GameEventListener~ listeners
    -GameState state
    -Player winner
    +Game(HumanPlayer, BotPlayer, List~Ship~ humanFleet)
    +addListener(GameEventListener)
    +placeHumanShip(ShipType, Coordinate, Orientation) boolean
    +shipsLeftToPlace() List~ShipType~
    +fire(Coordinate) ShotResult
    -takeTurn(Player shooter, Player opponent) ShotResult
    -notifyShot(Player, Coordinate, ShotResult)
    -notifyShipSunk(Player, ShipType)
    -notifyGameOver(Player)
    +getState() GameState
    +getWinner() Player
    +getHuman() HumanPlayer
    +getBot() BotPlayer
  }
  class Player {
    <<abstract>>
    -String name
    -Board board
    -Map~Coordinate, ShotResult~ shotHistory
    -PlacementStrategy placementStrategy
    +getName() String
    +getBoard() Board
    +chooseTarget()* Coordinate
    +recordShot(Coordinate, ShotResult)
    +hasLost() boolean
    +hasAlreadyShotAtChosenCoordinate(Coordinate) boolean
    +placeFleet(List~Ship~)
  }
  class HumanPlayer {
    -ClickTargetingStrategy clickTargetingStrategy
    +HumanPlayer(String, ClickTargetingStrategy)
    +placeShip(Ship, Coordinate, Orientation) boolean
    +setNextTarget(Coordinate)
    +chooseTarget() Coordinate
  }
  class BotPlayer {
    -TargetingStrategy targetingStrategy
    +BotPlayer(String, TargetingStrategy, PlacementStrategy)
    +chooseTarget() Coordinate
    +recordShot(Coordinate, ShotResult)
  }
 
  %% ---------- Strategy pattern ----------
  class TargetingStrategy {
    <<interface>>
    +chooseTarget() Coordinate
    +recordShot(Coordinate, ShotResult)
  }
  class RandomTargetingStrategy {
    -Random random
    -Set~Coordinate~ alreadyFired
    +RandomTargetingStrategy(Random)
    +chooseTarget() Coordinate
    +recordShot(Coordinate, ShotResult)
  }
  class ClickTargetingStrategy {
    -Coordinate nextTarget
    +setNextTarget(Coordinate)
    +chooseTarget() Coordinate
    +recordShot(Coordinate, ShotResult)
  }
  class PlacementStrategy {
    <<interface>>
    +placeFleet(Board, List~Ship~)
  }
  class RandomPlacementStrategy {
    -Random random
    +RandomPlacementStrategy(Random)
    +placeFleet(Board, List~Ship~)
  }
 
  %% ---------- Observer pattern ----------
  class GameEventListener {
    <<interface>>
    +onShot(Player shooter, Coordinate, ShotResult)
    +onShipSunk(Player owner, ShipType)
    +onGameOver(Player winner)
  }
  class ConsoleGameLogger {
    +onShot(Player, Coordinate, ShotResult)
    +onShipSunk(Player, ShipType)
    +onGameOver(Player)
  }
  class MessageLog {
    -List~String~ messages
    +getMessages() List~String~
    +onShot(Player, Coordinate, ShotResult)
    +onShipSunk(Player, ShipType)
    +onGameOver(Player)
  }
 
  %% ---------- Board model ----------
  class Board {
    +int SIZE$
    -Cell[][] grid
    -List~Ship~ ships
    +placeShip(Ship, Coordinate, Orientation) boolean
    +receiveShot(Coordinate) ShotResult
    +allShipsSunk() boolean
    +getOpponentView() CellView[][]
    +getOwnView() OwnCellView[][]
    +getCell(Coordinate) Cell
    +getShips() List~Ship~
  }
  class Cell {
    -Ship ship
    -boolean hit
    +hasShip() boolean
    +isHit() boolean
    +markHit()
    +getShip() Ship
    +setShip(Ship)
  }
  class Ship {
    -ShipType type
    -int hits
    +Ship(ShipType)
    +hit()
    +isSunk() boolean
    +getType() ShipType
    +getSize() int
    +getHits() int
  }
  class Coordinate {
    <<record>>
    int row
    int col
    +isInBounds(int size) boolean
  }
 
  %% ---------- Enums ----------
  class ShipType {
    <<enumeration>>
    CARRIER_5
    BATTLESHIP_4
    CRUISER_3
    SUBMARINE_3
    DESTROYER_2
  }
  class Orientation {
    <<enumeration>>
    HORIZONTAL
    VERTICAL
  }
  class GameState {
    <<enumeration>>
    PLACING
    IN_PROGRESS
    GAME_OVER
  }
  class ShotResult {
    <<enumeration>>
    MISS
    HIT
    SUNK
    ALREADY_FIRED
  }
  class CellView {
    <<enumeration>>
    UNKNOWN
    HIT
    MISS
  }
  class OwnCellView {
    <<enumeration>>
    EMPTY
    SHIP
    HIT
    MISS
  }
 
  %% ---------- Relationships ----------
  GameController --> GameService
  GameController ..> PlaceRequest
  GameController ..> FireRequest
  GameController ..> GameStateResponse
  GameService --> PlayerFactory
  GameService --> FleetFactory
  GameService --> Game
  GameService --> MessageLog
  GameService ..> ConsoleGameLogger : creates
  GameService ..> GameStateResponse : returns
  GameStateResponse ..> Game : reads
  GameStateResponse ..> MessageLog : reads
  GameConfig ..> PlayerFactory : provides bean
  GameConfig ..> FleetFactory : provides bean
 
  PlayerFactory --> FleetFactory
  PlayerFactory ..> HumanPlayer : creates
  PlayerFactory ..> BotPlayer : creates
  FleetFactory ..> Ship : creates
 
  Game --> "1" HumanPlayer
  Game --> "1" BotPlayer
  Game o-- "*" GameEventListener
  Game --> GameState
  Player <|-- HumanPlayer
  Player <|-- BotPlayer
  Player *-- Board
  Player --> "0..1" PlacementStrategy
 
  HumanPlayer --> ClickTargetingStrategy
  BotPlayer --> TargetingStrategy
  TargetingStrategy <|.. RandomTargetingStrategy
  TargetingStrategy <|.. ClickTargetingStrategy
  PlacementStrategy <|.. RandomPlacementStrategy
 
  GameEventListener <|.. ConsoleGameLogger
  GameEventListener <|.. MessageLog
 
  Board *-- "100" Cell
  Board *-- "5" Ship
  Cell --> "0..1" Ship
  Ship --> ShipType
  Board ..> Coordinate
  Board ..> Orientation
  Board ..> ShotResult
  Board ..> CellView : opponent view
  Board ..> OwnCellView : own view
```
 