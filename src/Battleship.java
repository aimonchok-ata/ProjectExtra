import java.util.Scanner;

public class Battleship {

    // Game settings
    static int BOARD_SIZE = 10;
    static int TOTAL_SHIPS = 3;

    static char WATER = '~';
    static char SHIP = 'S';
    static char HIT = 'X';
    static char MISS = 'o';
    static char SUNK = '#';   // a cell of a ship that was destroyed completely ("crossed-out" X)

    // Choices made at the start of the game
    static int gameMode;        // 1 = Player vs Computer, 2 = Player 1 vs Player 2
    static int difficulty;      // 1 = Standard, 2 = Challenge
    static int[] shipSizes;     // size of each ship for the chosen difficulty
    static String player1Name;  // name of player 1
    static String player2Name;  // name of player 2 or "Computer"

    // Methods write their results into these variables
    static int inputNumber;             // last number read by readInt
    static int stepRow;                 // direction read by readDirection: -1 up, 1 down, 0 none
    static int stepCol;                 // direction read by readDirection: -1 left, 1 right, 0 none
    static boolean placementOk;         // result of checkPlacement
    static String placementError;       // reason why placement is not allowed
    static int shotRow;                 // last chosen shot
    static int shotCol;
    static boolean shotWasHit;          // result of the last shootAt
    static boolean shotSankShip;        // true if the last shot destroyed a whole ship

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        printBanner();
        chooseGameMode(scanner);
        chooseDifficulty(scanner);
        enterPlayerNames(scanner);
        int mode = gameMode;

        char[][] board1 = new char[BOARD_SIZE][BOARD_SIZE];
        char[][] board2 = new char[BOARD_SIZE][BOARD_SIZE];
        initBoard(board1);
        initBoard(board2);

        // ids: 0 = no ship, 1..3 = number of the ship standing on that cell
        int[][] ids1 = new int[BOARD_SIZE][BOARD_SIZE];
        int[][] ids2 = new int[BOARD_SIZE][BOARD_SIZE];

        // cells1[i] = how many cells of ship i+1 are still not hit
        int[] cells1 = new int[TOTAL_SHIPS];
        int[] cells2 = new int[TOTAL_SHIPS];
        for (int i = 0; i < TOTAL_SHIPS; i++) {
            cells1[i] = shipSizes[i];
            cells2[i] = shipSizes[i];
        }

        String name1 = player1Name + "'s Board";
        String name2 = player2Name + "'s Board";

        // 1. Ship placement phase
        if (mode == 1) {
            placeShipsManually(scanner, board1, ids1, player1Name);
            placeShipsRandomly(board2, ids2);
            System.out.println("\nComputer has placed its " + TOTAL_SHIPS + " ships. Let the battle begin!");
        } else {
            placeShipsManually(scanner, board1, ids1, player1Name);
            pauseAndClearScreen(scanner, player2Name);

            placeShipsManually(scanner, board2, ids2, player2Name);
            pauseAndClearScreen(scanner, player1Name);
        }

        int shipsLeft1 = TOTAL_SHIPS;
        int shipsLeft2 = TOTAL_SHIPS;
        int shots1 = 0;
        int shots2 = 0;
        int turn = 1;

        // 2. Main battle loop
        while (shipsLeft1 > 0 && shipsLeft2 > 0) {
            if (mode == 1) {
                // --- MODE 1: PLAYER VS COMPUTER ---
                // Player keeps shooting while hitting ships
                boolean keepShooting = true;
                while (keepShooting && shipsLeft2 > 0) {
                    System.out.println("\n=========================== TURN " + turn + " ===========================");
                    System.out.println("Ships left:  " + player1Name + " [" + shipsLeft1
                            + "]   vs   " + player2Name + " [" + shipsLeft2 + "]\n");
                    printBoards(board1, board2, name1, name2, true);

                    getHumanShot(scanner, board2, player1Name);
                    shots1++;
                    shootAt(board2, ids2, cells2, shotRow, shotCol);

                    System.out.println("\n> " + player1Name + "'s shot: row " + shotRow + ", column " + shotCol);
                    printResult(player1Name + " sank a computer ship!");
                    if (shotSankShip) {
                        shipsLeft2--;
                    }

                    if (shotWasHit && shipsLeft2 > 0) {
                        System.out.println("  -> Hit! " + player1Name + " gets to shoot again!");
                    } else {
                        keepShooting = false;
                    }
                }

                if (shipsLeft2 == 0) {
                    break;
                }

                // Computer keeps shooting while hitting ships
                keepShooting = true;
                while (keepShooting && shipsLeft1 > 0) {
                    getComputerShot(board1);
                    shots2++;
                    shootAt(board1, ids1, cells1, shotRow, shotCol);

                    System.out.println("\n> Computer shot: row " + shotRow + ", column " + shotCol);
                    printResult("Computer sank " + player1Name + "'s ship!");
                    if (shotSankShip) {
                        shipsLeft1--;
                    }

                    if (shotWasHit && shipsLeft1 > 0) {
                        System.out.println("  -> Hit! Computer shoots again!");
                    } else {
                        keepShooting = false;
                    }
                }

            } else {
                // --- MODE 2: PLAYER 1 VS PLAYER 2 (HOT-SEAT) ---
                // Player 1 keeps shooting while hitting ships
                boolean keepShooting = true;
                while (keepShooting && shipsLeft2 > 0) {
                    System.out.println("\n==================== TURN " + turn + ": " + player1Name.toUpperCase() + " ====================");
                    System.out.println("Ships left:  " + player1Name + " [" + shipsLeft1
                            + "]   vs   " + player2Name + " [" + shipsLeft2 + "]\n");
                    printBoards(board1, board2, name1, name2, true);

                    getHumanShot(scanner, board2, player1Name);
                    shots1++;
                    shootAt(board2, ids2, cells2, shotRow, shotCol);

                    System.out.println("\n> " + player1Name + "'s shot: row " + shotRow + ", column " + shotCol);
                    printResult(player1Name + " sank " + player2Name + "'s ship!");
                    if (shotSankShip) {
                        shipsLeft2--;
                    }

                    if (shotWasHit && shipsLeft2 > 0) {
                        System.out.println("  -> Hit! " + player1Name + " gets to shoot again!");
                    } else {
                        keepShooting = false;
                    }
                }

                if (shipsLeft2 == 0) {
                    break;
                }
                pauseAndClearScreen(scanner, player2Name);

                // Player 2 keeps shooting while hitting ships (board2 on the left, board1 hidden on the right)
                keepShooting = true;
                while (keepShooting && shipsLeft1 > 0) {
                    System.out.println("\n==================== TURN " + turn + ": " + player2Name.toUpperCase() + " ====================");
                    System.out.println("Ships left:  " + player2Name + " [" + shipsLeft2
                            + "]   vs   " + player1Name + " [" + shipsLeft1 + "]\n");
                    printBoards(board2, board1, name2, name1, true);

                    getHumanShot(scanner, board1, player2Name);
                    shots2++;
                    shootAt(board1, ids1, cells1, shotRow, shotCol);

                    System.out.println("\n> " + player2Name + "'s shot: row " + shotRow + ", column " + shotCol);
                    printResult(player2Name + " sank " + player1Name + "'s ship!");
                    if (shotSankShip) {
                        shipsLeft1--;
                    }

                    if (shotWasHit && shipsLeft1 > 0) {
                        System.out.println("  -> Hit! " + player2Name + " gets to shoot again!");
                    } else {
                        keepShooting = false;
                    }
                }

                if (shipsLeft1 == 0) {
                    break;
                }
                pauseAndClearScreen(scanner, player1Name);
            }

            turn++;
        }

        // 3. Game over summary (reveal all ships on both boards)
        System.out.println("\n========================= GAME OVER =========================");
        printBoards(board1, board2, name1, name2, false);

        if (shipsLeft2 == 0) {
            System.out.println("Winner: " + player1Name + "!");
        } else {
            System.out.println("Winner: " + player2Name + "!");
        }
        System.out.println(player1Name + " valid shots: " + shots1);
        System.out.println(player2Name + " valid shots: " + shots2);

        scanner.close();
    }

    // Prints game title and symbol legend
    public static void printBanner() {
        System.out.println("============================================================");
        System.out.println("                         BATTLESHIP                         ");
        System.out.println("============================================================");
        System.out.println("Legend:  ~ water  |  S ship  |  X hit  |  o miss  |  # sunk ship");
        System.out.println("Rules:   Each side places 3 ships on a 0-9 grid.");
        System.out.println("         Standard  = three single-cell ships.");
        System.out.println("         Challenge = three multi-cell ships (sizes 3, 2, 2).");
        System.out.println("         Hit an enemy ship to earn a bonus shot!");
        System.out.println("         When a ship is completely destroyed, its X marks turn into #.\n");
    }

    // Lets the user choose between PvC and PvP (result is saved in gameMode)
    public static void chooseGameMode(Scanner scanner) {
        System.out.println("Select game mode:");
        System.out.println("  1 - Player vs Computer");
        System.out.println("  2 - Player 1 vs Player 2 (same device)");

        gameMode = 0;
        while (gameMode != 1 && gameMode != 2) {
            System.out.print("Enter 1 or 2: ");
            readInt(scanner);
            gameMode = inputNumber;
            if (gameMode != 1 && gameMode != 2) {
                System.out.println("Invalid choice! Please enter 1 or 2.");
            }
        }
    }

    // Lets the user choose Standard or Challenge (result is saved in difficulty and shipSizes)
    public static void chooseDifficulty(Scanner scanner) {
        System.out.println("\nSelect difficulty:");
        System.out.println("  1 - Standard  (3 single-cell ships)");
        System.out.println("  2 - Challenge (3 multi-cell ships: sizes 3, 2, 2)");

        difficulty = 0;
        while (difficulty != 1 && difficulty != 2) {
            System.out.print("Enter 1 or 2: ");
            readInt(scanner);
            difficulty = inputNumber;
            if (difficulty != 1 && difficulty != 2) {
                System.out.println("Invalid choice! Please enter 1 or 2.");
            }
        }

        if (difficulty == 1) {
            shipSizes = new int[]{1, 1, 1};
        } else {
            shipSizes = new int[]{3, 2, 2};
        }
    }

    // Asks for player names (saves results in player1Name and player2Name)
    public static void enterPlayerNames(Scanner scanner) {
        System.out.println();
        if (gameMode == 1) {
            System.out.print("Enter your name: ");
            player1Name = scanner.nextLine().trim();
            if (player1Name.isEmpty()) {
                player1Name = "Player";
            }
            player2Name = "Computer";
        } else {
            System.out.print("Enter Player 1 name: ");
            player1Name = scanner.nextLine().trim();
            if (player1Name.isEmpty()) {
                player1Name = "Player 1";
            }

            System.out.print("Enter Player 2 name: ");
            player2Name = scanner.nextLine().trim();
            if (player2Name.isEmpty()) {
                player2Name = "Player 2";
            }
        }
    }

    // Fills a 10x10 board with water symbols
    public static void initBoard(char[][] board) {
        for (int r = 0; r < BOARD_SIZE; r++) {
            for (int c = 0; c < BOARD_SIZE; c++) {
                board[r][c] = WATER;
            }
        }
    }

    // Reads a whole line and converts it to an integer safely (result is saved in inputNumber)
    public static void readInt(Scanner scanner) {
        boolean ok = false;
        while (!ok) {
            String input = scanner.nextLine().trim();
            try {
                inputNumber = Integer.parseInt(input);
                ok = true;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input! Enter a number: ");
            }
        }
    }

    // Reads the ship direction (result is saved in stepRow and stepCol):
    // H = horizontal (then L = left or R = right), V = vertical (then U = up or D = down)
    public static void readDirection(Scanner scanner) {
        stepRow = 0;
        stepCol = 0;

        String orientation = "";
        while (!orientation.equals("H") && !orientation.equals("V")) {
            System.out.print("  Orientation (H = horizontal, V = vertical): ");
            orientation = scanner.nextLine().trim().toUpperCase();
            if (!orientation.equals("H") && !orientation.equals("V")) {
                System.out.println("  Invalid orientation! Enter H or V.");
            }
        }

        boolean ok = false;
        while (!ok) {
            if (orientation.equals("H")) {
                System.out.print("  Side (L = left, R = right): ");
            } else {
                System.out.print("  Side (U = up, D = down): ");
            }
            String side = scanner.nextLine().trim().toUpperCase();

            if (orientation.equals("H") && side.equals("L")) {
                stepCol = -1;
                ok = true;
            } else if (orientation.equals("H") && side.equals("R")) {
                stepCol = 1;
                ok = true;
            } else if (orientation.equals("V") && side.equals("U")) {
                stepRow = -1;
                ok = true;
            } else if (orientation.equals("V") && side.equals("D")) {
                stepRow = 1;
                ok = true;
            } else if (orientation.equals("H")) {
                System.out.println("  Invalid side! Enter L or R.");
            } else {
                System.out.println("  Invalid side! Enter U or D.");
            }
        }
    }

    // Checks that a ship fits on the board and does not overlap another ship.
    // The answer is saved in placementOk (and placementError if it is false).
    // The ship starts at (row, col) and goes size cells in the direction (dRow, dCol).
    public static void checkPlacement(char[][] board, int row, int col, int size, int dRow, int dCol) {
        placementOk = true;
        placementError = "";

        int endRow = row + (size - 1) * dRow;
        int endCol = col + (size - 1) * dCol;

        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            placementOk = false;
            placementError = "Coordinates must be between 0 and 9.";
        } else if (endRow < 0 || endRow >= BOARD_SIZE || endCol < 0 || endCol >= BOARD_SIZE) {
            placementOk = false;
            placementError = "The ship does not fit on the board in that direction.";
        } else {
            for (int i = 0; i < size; i++) {
                int r = row + i * dRow;
                int c = col + i * dCol;
                if (board[r][c] == SHIP) {
                    placementOk = false;
                    placementError = "There is already a ship at (" + r + ", " + c + ").";
                }
            }
        }
    }

    // Puts a checked ship on the board and remembers its number in ids
    public static void putShip(char[][] board, int[][] ids, int row, int col,
                               int size, int dRow, int dCol, int shipNumber) {
        for (int i = 0; i < size; i++) {
            int r = row + i * dRow;
            int c = col + i * dCol;
            board[r][c] = SHIP;
            ids[r][c] = shipNumber;
        }
    }

    // Manual placement of the ships with validation
    public static void placeShipsManually(Scanner scanner, char[][] board, int[][] ids, String playerName) {
        System.out.println("\n--- " + playerName.toUpperCase() + ": PLACE YOUR SHIPS ---");

        int shipNum = 1;
        while (shipNum <= TOTAL_SHIPS) {
            int size = shipSizes[shipNum - 1];

            printSingleBoard(board);
            System.out.println("Placing ship " + shipNum + " of " + TOTAL_SHIPS + " (size " + size + "):");

            if (size > 1) {
                System.out.println("  Enter the first cell, then choose the orientation and the side the ship goes to.");
            }

            System.out.print("  Enter row (0-9): ");
            readInt(scanner);
            int row = inputNumber;
            System.out.print("  Enter col (0-9): ");
            readInt(scanner);
            int col = inputNumber;

            int dRow = 0;
            int dCol = 0;
            if (size > 1) {
                readDirection(scanner);
                dRow = stepRow;
                dCol = stepCol;
            }

            checkPlacement(board, row, col, size, dRow, dCol);
            if (placementOk) {
                putShip(board, ids, row, col, size, dRow, dCol, shipNum);
                shipNum++;
                System.out.println("  Ship placed!\n");
            } else {
                System.out.println("  Error: " + placementError + "\n");
            }
        }
    }

    // Random placement of the ships for the computer
    public static void placeShipsRandomly(char[][] board, int[][] ids) {
        int shipNum = 1;
        while (shipNum <= TOTAL_SHIPS) {
            int size = shipSizes[shipNum - 1];
            int row = (int) (Math.random() * BOARD_SIZE);
            int col = (int) (Math.random() * BOARD_SIZE);

            // random direction: left, right, up or down
            int sign = 1;
            if (Math.random() < 0.5) {
                sign = -1;
            }
            int dRow = 0;
            int dCol = 0;
            if (Math.random() < 0.5) {
                dRow = sign;
            } else {
                dCol = sign;
            }

            checkPlacement(board, row, col, size, dRow, dCol);
            if (placementOk) {
                putShip(board, ids, row, col, size, dRow, dCol, shipNum);
                shipNum++;
            }
        }
    }

    // Reads a valid, non-repeated shot from a human player (saved in shotRow and shotCol)
    public static void getHumanShot(Scanner scanner, char[][] targetBoard, String shooterName) {
        boolean valid = false;
        while (!valid) {
            System.out.println("\n> " + shooterName + "'s turn to shoot!");
            System.out.print("  Enter row (0-9): ");
            readInt(scanner);
            int row = inputNumber;
            System.out.print("  Enter col (0-9): ");
            readInt(scanner);
            int col = inputNumber;

            if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
                System.out.println("  Error: Coordinates must be between 0 and 9.");
            } else if (targetBoard[row][col] == HIT || targetBoard[row][col] == MISS
                    || targetBoard[row][col] == SUNK) {
                System.out.println("  Error: Cell (" + row + ", " + col + ") was already shot! Try again.");
            } else {
                shotRow = row;
                shotCol = col;
                valid = true;
            }
        }
    }

    // Picks a random cell that has not been shot yet (saved in shotRow and shotCol)
    public static void getComputerShot(char[][] playerBoard) {
        int row;
        int col;

        do {
            row = (int) (Math.random() * BOARD_SIZE);
            col = (int) (Math.random() * BOARD_SIZE);
        } while (playerBoard[row][col] == HIT || playerBoard[row][col] == MISS
                || playerBoard[row][col] == SUNK);

        shotRow = row;
        shotCol = col;
    }

    // Marks HIT or MISS on the target board.
    // Saves in shotWasHit if a ship was hit and in shotSankShip if that ship is now fully destroyed.
    // If the ship is fully destroyed, all its X marks are replaced with SUNK ("crossed-out" X).
    public static void shootAt(char[][] targetBoard, int[][] ids, int[] cellsLeft, int row, int col) {
        shotWasHit = false;
        shotSankShip = false;

        if (targetBoard[row][col] == SHIP) {
            targetBoard[row][col] = HIT;
            shotWasHit = true;

            int shipNumber = ids[row][col];
            int shipIndex = shipNumber - 1;
            cellsLeft[shipIndex]--;
            if (cellsLeft[shipIndex] == 0) {
                shotSankShip = true;

                // Cross out every cell that belongs to this ship
                for (int r = 0; r < BOARD_SIZE; r++) {
                    for (int c = 0; c < BOARD_SIZE; c++) {
                        if (ids[r][c] == shipNumber) {
                            targetBoard[r][c] = SUNK;
                        }
                    }
                }
            }
        } else {
            targetBoard[row][col] = MISS;
        }
    }

    // Prints the result of the last shot
    public static void printResult(String sankMessage) {
        if (shotWasHit && shotSankShip) {
            System.out.println("  -> Result: HIT! " + sankMessage);
        } else if (shotWasHit) {
            System.out.println("  -> Result: HIT! The ship is damaged but still afloat.");
        } else {
            System.out.println("  -> Result: Miss.");
        }
    }

    // Hides the screen between turns in 2-player mode
    public static void pauseAndClearScreen(Scanner scanner, String nextPlayerName) {
        System.out.print("\nPress ENTER to hide your board and pass to " + nextPlayerName + "...");
        scanner.nextLine();

        for (int i = 0; i < 40; i++) {
            System.out.println();
        }

        System.out.println("============================================================");
        System.out.print(nextPlayerName + ", press ENTER when you are ready...");
        scanner.nextLine();
    }

    // Prints one framed board (used during ship placement)
    public static void printSingleBoard(char[][] board) {
        System.out.println("    Col 0 1 2 3 4 5 6 7 8 9");
        System.out.println("      +---------------------+");

        for (int r = 0; r < BOARD_SIZE; r++) {
            System.out.print("Row " + r + " | ");
            for (int c = 0; c < BOARD_SIZE; c++) {
                System.out.print(board[r][c] + " ");
            }
            System.out.println("|");
        }

        System.out.println("      +---------------------+");
    }

    // Prints two framed boards side by side
    public static void printBoards(char[][] leftBoard, char[][] rightBoard,
                                   String leftTitle, String rightTitle, boolean hideRightShips) {
        String gap = "      ";
        printCentered(leftTitle, 29);
        System.out.print(gap);
        printCentered(rightTitle, 29);
        System.out.println();

        System.out.println("    Col 0 1 2 3 4 5 6 7 8 9  " + gap + "    Col 0 1 2 3 4 5 6 7 8 9  ");
        System.out.println("      +---------------------+" + gap + "      +---------------------+");

        for (int r = 0; r < BOARD_SIZE; r++) {
            // Left board (current player's own board)
            System.out.print("Row " + r + " | ");
            for (int c = 0; c < BOARD_SIZE; c++) {
                System.out.print(leftBoard[r][c] + " ");
            }
            System.out.print("|" + gap);

            // Right board (opponent's board)
            System.out.print("Row " + r + " | ");
            for (int c = 0; c < BOARD_SIZE; c++) {
                char cell = rightBoard[r][c];
                if (hideRightShips && cell == SHIP) {
                    System.out.print(WATER + " ");
                } else {
                    System.out.print(cell + " ");
                }
            }
            System.out.println("|");
        }

        System.out.println("      +---------------------+" + gap + "      +---------------------+");
        System.out.println("Legend:  ~ water  |  S ship  |  X hit  |  o miss  |  # sunk ship");
    }

    // Prints a title centered inside a fixed width so headers align over the boards
    public static void printCentered(String text, int width) {
        int leftPadding = 0;
        int rightPadding = 0;
        if (text.length() < width) {
            leftPadding = (width - text.length()) / 2;
            rightPadding = width - text.length() - leftPadding;
        }

        for (int i = 0; i < leftPadding; i++) {
            System.out.print(" ");
        }
        System.out.print(text);
        for (int i = 0; i < rightPadding; i++) {
            System.out.print(" ");
        }
    }
}