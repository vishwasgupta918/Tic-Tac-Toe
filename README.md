# Tic Tac Toe — Spring Boot

A tic tac toe web app where **all game rules run in Java** (Spring Boot 3, Java 17).
The browser page is a thin HTML/CSS/JS client that calls a REST API.

- 2-player mode and vs-computer mode (CPU plays O: win > block > center > corner > side)
- Scoreboard (X / O / draws), "New round" (alternates who starts), "Reset scores"
- Each browser gets its own game, stored in the HTTP session

## Requirements
- JDK 17+
- Maven 3.8+ (or open the folder in IntelliJ IDEA / Eclipse / VS Code / Spring Tool Suite)

## Run
```bash
mvn spring-boot:run
# open http://localhost:8080
```
Or build a runnable jar:
```bash
mvn package                       # also runs the tests
java -jar target/tictactoe-springboot-1.0.0.jar
```
In IntelliJ: open the folder → run `TicTacToeApplication`.

Change the port with `--server.port=9090` or in `application.properties`.

## Test
```bash
mvn test
```
- `GameLogicTest` / `GameTest` — the rules and game state (plain JUnit 5)
- `GameControllerTest` — the REST API end to end with MockMvc

## REST API
| Method | Path                    | Body                  | Description                       |
|--------|-------------------------|-----------------------|-----------------------------------|
| GET    | `/api/game`             |                       | Current game state                |
| POST   | `/api/game/move`        | `{"index": 0..8}`     | Play a cell (409 if not allowed)  |
| POST   | `/api/game/cpu-move`    |                       | Computer plays O (CPU mode)       |
| POST   | `/api/game/new-round`   |                       | Clear board, keep scores          |
| POST   | `/api/game/reset`       |                       | Clear board and scores            |
| PUT    | `/api/game/mode`        | `{"mode": "PVP"\|"CPU"}` | Switch mode (resets scores)    |

Example response:
```json
{
  "board": ["X", null, null, null, "O", null, null, null, null],
  "turn": "X", "mode": "CPU", "winner": null, "winningLine": null,
  "draw": false, "over": false, "cpuTurn": false,
  "status": "X's turn", "scores": { "x": 0, "o": 0, "draw": 0 }
}
```

Try it with curl (keep the session cookie):
```bash
curl -c c.txt -b c.txt localhost:8080/api/game
curl -c c.txt -b c.txt -X POST -H "Content-Type: application/json" -d '{"index":4}' localhost:8080/api/game/move
```

## Project layout
```
src/main/java/com/tictactoe/
  TicTacToeApplication.java   Spring Boot entry point
  game/                       pure rules — no Spring imports
    Player.java  Result.java  GameLogic.java  Game.java
  web/
    GameController.java       REST endpoints, one Game per HttpSession
    GameState.java            JSON response (record)
src/main/resources/
  application.properties
  static/                     index.html, styles.css, app.js (served at /)
src/test/java/com/tictactoe/
  game/GameLogicTest.java  game/GameTest.java  web/GameControllerTest.java
```

## Ideas for next steps
- Persist games/scores with Spring Data JPA + H2 or PostgreSQL
- Online multiplayer with Spring WebSocket (STOMP)
- Swap the page for Thymeleaf templates


https://tic-tac-toe-production-f9b91032.up.railway.app/
