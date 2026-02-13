Java Pacman Arcade 👻

Key Features
**Speed Boost:** Increases player movement speed.
**Freeze:** Temporarily stops all ghosts.
**Invisibility:** Prevents ghosts from killing Pacman.
**Dynamic Difficulty:** Three board sizes (Tiny, Standard, Huge) that adjust tile sizes and game pacing.
**High Score System:** Uses Java I/O (`Serializable`) to save and load top player scores locally.
**Smart Ghosts:** 4 unique ghost types (Red, Blue, Pink, Orange) with distinct target-chasing algorithms.

Technical Implementation
**Language:** Java (JDK 17+)
**Graphics:** Java Swing & AWT (Custom `paintComponent` rendering).
**Architecture:** * **Game Loop:** Implemented using `Runnable` and Threads for smooth 60 FPS gameplay.
**Entity Management:** Modular design separating UI (`BoardPanel`) from Logic (`Ghost`, `Score`).
**File Handling:** Object Serialization for robust data persistence.

How to Run
1.  Clone the repository.
2.  Open the project in IntelliJ IDEA or Eclipse.
3.  Run `src/pacman/Main.java`.
