# Java Swing Chess

A desktop chess game implemented in **Java** and **Java Swing** following clean Object-Oriented Programming (OOP) architecture and the Cornell Java Style Guide. The rules engine is decoupled from the graphical user interface via the Observer pattern (`Board.BoardListener`).

## Features

- **Complete Chess Rules Engine:** Strict legal move filtering (prevents leaving the king in check), check detection, checkmate, and stalemate.
- **Special Moves:** Kingside (`O-O`) and queenside (`O-O-O`) castling, *en passant* captures, and interactive pawn promotion (Queen, Rook, Bishop, or Knight).
- **Interactive Swing UI:**
  - Legal move dots, capture rings, and blue castling indicators
  - Last-move square highlighting and red check warnings
  - Captured pieces trays for both White and Black
  - Standard algebraic notation move history log
  - One-click **New Game** reset and **Flip Board** perspective toggle

## OOP Principles Demonstrated

| Principle | Implementation in Project |
| :--- | :--- |
| **Encapsulation** | Private fields across all classes, immutable `Position` coordinates, and unmodifiable list views (`Collections.unmodifiableList`) exposed by `Board`. |
| **Abstraction & Interfaces** | Abstract `Piece` base class defining movement and rendering contracts; `Board.BoardListener` interface decoupling the rules engine from Swing. |
| **Inheritance** | `Pawn`, `Rook`, `Knight`, `Bishop`, `Queen`, and `King` extend `Piece` and reuse shared sliding ray-casting logic. |
| **Polymorphism** | `Board` stores pieces as `Piece[][]` and invokes `getPseudoLegalMoves()`, `getAttackSquares()`, and `copy()` dynamically without type switching. |

## Project Structure

```text
chess-game/
├── docs/
│   └── uml-class-diagram.mmd      # Mermaid.js UML class diagram
└── src/
    └── chess/
        ├── Main.java              # Application entry point (EDT launcher)
        ├── model/
        │   ├── Alliance.java      # Player sides (WHITE / BLACK) & board geometry
        │   ├── Board.java         # Rules engine, state management & move execution
        │   ├── Position.java      # Immutable (row, col) coordinate value object
        │   └── pieces/
        │       ├── Piece.java     # Abstract base class for all chess pieces
        │       ├── Pawn.java
        │       ├── Rook.java
        │       ├── Knight.java
        │       ├── Bishop.java
        │       ├── Queen.java
        │       └── King.java
        └── ui/
            └── SwingChess.java    # Java Swing GUI and custom Graphics2D board renderer

|**How to Compile and Run**|
|**In Power Shell**|
javac -d out (Get-ChildItem -Path src -Filter *.java -Recurse).FullName
java -cp out chess.Main

|**Linux**|
javac -d out src/chess/Main.java src/chess/model/*.java src/chess/model/pieces/*.java src/chess/ui/*.java
java -cp out chess.Main

