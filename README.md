# Galaxy Trucker — Software Engineering Final Project

Academic project for the **Software Engineering** course (Prof. Gianpaolo Cugola, A.Y. 2024/2025) at Politecnico di Milano.

A digital implementation of the board game **Galaxy Trucker** by Vlaada Chvátil (Czech Games Edition), developed in Java following the MVC architecture with both a text-based and a graphical user interface.

---

## Team

| Name | GitHub |
|------|--------|
| Ignazio Spaccavento | [@IgnazioSpaccavento](https://github.com/IgnazioSpaccavento) |
| Greta Severi | [@gretaseveri04](https://github.com/gretaseveri04) |
| Alessandro Selva | [@Alesselva](https://github.com/Alesselva) |
| Dong Ha Shin | [@DongHaShin03](https://github.com/DongHaShin03) |

---

## Architecture

The project follows the **MVC** pattern and relies on three additional design patterns:

- **State Pattern** — manages transitions between game phases (ship building → card draw → card effect resolution)
- **Snapshot Pattern** — drives TUI rendering; the server pushes serialised snapshots to clients on each state change
- **Observer Pattern** — drives GUI rendering; views observe the model and update reactively

Network communication is available via two protocols:

| Protocol | Notes |
|----------|-------|
| **RMI** | Fully functional |
| **TCP** | Functional, but real-time TUI updates are not guaranteed (known issue) |

---

## Features

| Feature | Status |
|---------|--------|
| Ship building phase | ✅ |
| Adventure card draw and resolution | ✅ |
| Multiple concurrent games | ✅ |
| Trial Flight (level 1) | ✅ |
| Disconnect resilience | ✅ |
| TUI (JLine) | ✅ Functional |
| GUI (JavaFX) | ⚠️ Incomplete |

---

## Known Limitations

- **TCP + TUI**: state updates may not refresh the terminal view in real time.
- **GUI**: the graphical interface is partially implemented and not fully playable.
- **Game assets**: board game images are copyright-protected (Czech Games Edition / Rio Grande Games) and are not included in this repository. The GUI requires these assets to display correctly; see [Game Assets](#game-assets) below.

---

## Requirements

- Java 23
- Maven 3.8+
- JavaFX 21 (for GUI)

---

## Running the Game

Pre-built JARs are available in `deliverables/`.

### 1. Start the server

```bash
java -jar deliverables/Server.jar
```

The server prints its IP address to the console — take note of it.

### 2. Start a client

```bash
java -jar deliverables/Client.jar
```

At startup, choose:
- **Interface**: TUI or GUI
- **Protocol**: RMI or TCP
- **Server IP**: the address printed by the server

### 3. TUI tips

- Run the terminal in full-screen for correct rendering.
- Recommended terminal size: **2600 × 1600 px**.
- Enter `1` when prompted for game level to start a **Trial Flight**.

### TUI component legend

| Symbol | Component |
|--------|-----------|
| 🔋 | Battery |
| 🛸 | Crew cabin |
| 📦 | Cargo hold |
| 🔫 | Single cannon |
| 🔫 D | Double cannon |
| 🚂 | Single engine |
| 🚂 D | Double engine |
| 🪖 | Shield |
| ⚙️ | Structural module |
| 👽 | Life support unit |

Each game state shows a **💡 Commands** / **💡 Available Commands** summary listing all valid actions.

---

## Building from Source

```bash
mvn clean package
```

The JARs are produced in `target/`.

---

## Game Assets

The images used by the GUI are scanned tiles and cards from the **Galaxy Trucker** board game and are **not redistributable**. They are excluded from this repository via `.gitignore`.

To run the GUI, place the original game-asset images in `src/main/resources/images/` following the naming convention expected by `ImageLoader.java`.

---

## Test Coverage

Unit tests cover the game model and logic layers. Network, View, and Main classes are excluded from coverage requirements by design.

A coverage report screenshot is available at `deliverables/Coverage.PNG`.

---

## Documentation

- UML diagrams: `deliverables/UML_alto_livello/` and `deliverables/UML_basso_livello/`
- Sequence diagrams: `deliverables/SequenceDiagrams/`
- Javadoc: `deliverables/javadoc/index.html`

---

## License

This project is released for academic purposes only.  
*Galaxy Trucker* is a trademark of Czech Games Edition. All game assets, rules, and artwork belong to their respective owners and are not included in this repository.
