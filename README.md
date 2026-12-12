# CaptureGo
 
A networked, multiplayer version of **Capture Go** written in Java. Players connect to a central server over TCP, join a matchmaking queue, and play against each other (or against an AI client) on a 7×7 board. The server matches players, enforces the rules, and announces the result.
 
- **Server:** accepts many clients at once, handles login, matchmaking with named queues, and runs every game.
- **Client:** text-based UI that can be played by a human or by one of three AI strategies.
- **Protocol:** simple line-based text messages, documented below, so any client that follows it can join.

---
## Game rules

- The board is 7×7. Fields are numbered **0 to 48**, row by row, starting top-left:
![CaptureGo game in the terminal](docs/images/gameplay.png)

- Player 1 plays black (`B`) and moves first. Player 2 plays white (`W`).
- On your turn you place one stone on an empty field.
- A group of connected stones (up, down, left, right) is **captured** when it has no empty neighbouring field left.
- **The first player to capture an opponent's group wins.** If the board fills up with no capture, the game is a draw.

- Example of how to win:
  
![CaptureGo game win scenario](docs/images/win_scenario.png)
