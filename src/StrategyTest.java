/**
 * StrategyTest is a test driver that demonstrates and verifies all five
 * Strategy implementations used in the Rock Paper Scissors game.
 *
 * <p>Modelled after the professor-provided CheatStrategyDemo.java, this class
 * tests the two external strategies (Cheat, RandomStrategy) as external class
 * instances, and uses local inner classes to simulate the three inner
 * strategies (LeastUsed, MostUsed, LastUsed) that require access to player
 * session data in the real game.</p>
 *
 * <p>Run the {@code main} method to execute all tests and see output in the console.</p>
 *
 * @author Han Nguyen
 * @version 1.0
 */
public class StrategyTest
{
    // ── Player symbol counts – accessed by inner test strategy classes ────────
    /** Number of times "R" has been played in this test session. */
    private int playerRockCount = 0;

    /** Number of times "P" has been played in this test session. */
    private int playerPaperCount = 0;

    /** Number of times "S" has been played in this test session. */
    private int playerScissorsCount = 0;

    /** The player's move from the previous simulated round. */
    private String lastPlayerMove = "";

    // ════════════════════════════════════════════════════════════════════════
    //  Inner test Strategy classes
    //  These mirror the inner classes inside RockPaperScissorsFrame exactly.
    //  They are local to StrategyTest so the test can access the same data
    //  fields the real inner classes would access in the frame.
    // ════════════════════════════════════════════════════════════════════════

    /**
     * LeastUsed test inner class.
     * Picks the move that beats the player's least-used symbol.
     */
    private class LeastUsed implements Strategy
    {
        /**
         * Returns the move that counters the player's least-used symbol.
         *
         * @param playerMove the player's current move (not used in calculation)
         * @return the winning counter-move for the least-used symbol
         */
        @Override
        public String getMove(String playerMove)
        {
            String leastUsed;

            if (playerRockCount <= playerPaperCount && playerRockCount <= playerScissorsCount)
            {
                leastUsed = "R";
            }
            else if (playerPaperCount <= playerRockCount && playerPaperCount <= playerScissorsCount)
            {
                leastUsed = "P";
            }
            else
            {
                leastUsed = "S";
            }

            return getWinningMoveAgainst(leastUsed);
        }
    }

    /**
     * MostUsed test inner class.
     * Picks the move that beats the player's most-used symbol.
     */
    private class MostUsed implements Strategy
    {
        /**
         * Returns the move that counters the player's most-used symbol.
         *
         * @param playerMove the player's current move (not used in calculation)
         * @return the winning counter-move for the most-used symbol
         */
        @Override
        public String getMove(String playerMove)
        {
            String mostUsed;

            if (playerRockCount >= playerPaperCount && playerRockCount >= playerScissorsCount)
            {
                mostUsed = "R";
            }
            else if (playerPaperCount >= playerRockCount && playerPaperCount >= playerScissorsCount)
            {
                mostUsed = "P";
            }
            else
            {
                mostUsed = "S";
            }

            return getWinningMoveAgainst(mostUsed);
        }
    }

    /**
     * LastUsed test inner class.
     * Picks the move that beats the player's previous move.
     */
    private class LastUsed implements Strategy
    {
        /**
         * Returns the move that counters the player's last move.
         *
         * @param playerMove the player's current move (not used; lastPlayerMove is used)
         * @return the winning counter-move for lastPlayerMove
         */
        @Override
        public String getMove(String playerMove)
        {
            return getWinningMoveAgainst(lastPlayerMove);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Helper methods
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Returns the move that beats the given move.
     *
     * @param move the move to counter: "R", "P", or "S"
     * @return "P" beats "R", "S" beats "P", "R" beats "S"
     */
    private String getWinningMoveAgainst(String move)
    {
        switch (move)
        {
            case "R": return "P";
            case "P": return "S";
            case "S": return "R";
            default:  return "R";
        }
    }

    /**
     * Simulates a player choosing a move: increments the relevant symbol
     * count and records the move as the last player move.
     *
     * @param move the simulated player move: "R", "P", or "S"
     */
    private void simulatePlayerMove(String move)
    {
        switch (move)
        {
            case "R": playerRockCount++;     break;
            case "P": playerPaperCount++;    break;
            case "S": playerScissorsCount++; break;
        }
        lastPlayerMove = move;
    }

    /**
     * Resets all player symbol counts and lastPlayerMove to their
     * initial state so each test group starts clean.
     */
    private void resetCounts()
    {
        playerRockCount     = 0;
        playerPaperCount    = 0;
        playerScissorsCount = 0;
        lastPlayerMove      = "";
    }

    // ════════════════════════════════════════════════════════════════════════
    //  main – runs all five strategy tests
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Entry point. Creates a StrategyTest instance and runs all five
     * strategy tests, printing pass/fail results to the console.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args)
    {
        StrategyTest tester = new StrategyTest();
        tester.runAllTests();
    }

    /**
     * Runs all five strategy tests in sequence.
     */
    public void runAllTests()
    {
        System.out.println("============================================");
        System.out.println("  Rock Paper Scissors – Strategy Tests");
        System.out.println("  Modelled after CheatStrategyDemo.java");
        System.out.println("============================================\n");

        testCheat();
        testRandom();
        testLeastUsed();
        testMostUsed();
        testLastUsed();

        System.out.println("============================================");
        System.out.println("  All strategy tests complete.");
        System.out.println("============================================");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Individual strategy tests
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Tests the Cheat external strategy.
     * Cheat always picks the move that beats the player's current move.
     * Expected: R → P, P → S, S → R.
     */
    private void testCheat()
    {
        System.out.println("--- Cheat Strategy (external class) ---");

        // Create an instance of the external Cheat class, just as in CheatStrategyDemo
        Strategy cheat = new Cheat();

        System.out.println(cheat.getMove("R"));   // should print P
        System.out.println(cheat.getMove("P"));   // should print S
        System.out.println(cheat.getMove("S"));   // should print R

        // Verify with assertions
        assertMove("Cheat vs R", cheat.getMove("R"), "P");
        assertMove("Cheat vs P", cheat.getMove("P"), "S");
        assertMove("Cheat vs S", cheat.getMove("S"), "R");

        System.out.println();
    }

    /**
     * Tests the RandomStrategy external strategy.
     * Random should always return "R", "P", or "S" — never anything else.
     * Runs 100 iterations to give confidence in the result.
     */
    private void testRandom()
    {
        System.out.println("--- Random Strategy (external class) ---");

        // Create an instance of the external RandomStrategy class
        Strategy random = new RandomStrategy();

        boolean allValid = true;
        for (int i = 0; i < 100; i++)
        {
            String move = random.getMove("R");
            if (!move.equals("R") && !move.equals("P") && !move.equals("S"))
            {
                System.out.println("  FAIL: unexpected move '" + move + "' on iteration " + i);
                allValid = false;
            }
        }

        if (allValid)
        {
            System.out.println("  PASS: 100 random moves all valid (R, P, or S)");
        }

        System.out.println();
    }

    /**
     * Tests the LeastUsed inner strategy.
     *
     * <p>Scenario: player has used Rock 5 times, Paper 2 times, Scissors 0 times.
     * Least used = Scissors (0). Computer should pick Rock (beats Scissors).</p>
     */
    private void testLeastUsed()
    {
        System.out.println("--- LeastUsed Strategy (inner class) ---");
        resetCounts();

        // Build up a simulated session history
        simulatePlayerMove("R");
        simulatePlayerMove("R");
        simulatePlayerMove("R");
        simulatePlayerMove("R");
        simulatePlayerMove("R");  // Rock x5
        simulatePlayerMove("P");
        simulatePlayerMove("P");  // Paper x2
        // Scissors x0 – least used

        System.out.println("  Session: Rock×5, Paper×2, Scissors×0");
        System.out.println("  Least used = Scissors  →  computer should pick Rock (beats Scissors)");

        Strategy leastUsed = new LeastUsed();
        String move = leastUsed.getMove("R");   // current player move is irrelevant
        System.out.println("  LeastUsed returned: " + move);  // should print R

        assertMove("LeastUsed (Scissors is least)", move, "R");

        // Second scenario: all equal at start (first move of session)
        resetCounts();
        System.out.println("\n  Session: all counts = 0 (first move)");
        System.out.println("  Least used = Rock (tie-break to first)  →  computer should pick Paper");
        move = leastUsed.getMove("S");
        System.out.println("  LeastUsed returned: " + move);  // should print P
        assertMove("LeastUsed (all zero)", move, "P");

        System.out.println();
    }

    /**
     * Tests the MostUsed inner strategy.
     *
     * <p>Scenario: player has used Rock 5 times, Paper 2 times, Scissors 0 times.
     * Most used = Rock (5). Computer should pick Paper (beats Rock).</p>
     */
    private void testMostUsed()
    {
        System.out.println("--- MostUsed Strategy (inner class) ---");
        resetCounts();

        simulatePlayerMove("R");
        simulatePlayerMove("R");
        simulatePlayerMove("R");
        simulatePlayerMove("R");
        simulatePlayerMove("R");  // Rock x5
        simulatePlayerMove("P");
        simulatePlayerMove("P");  // Paper x2

        System.out.println("  Session: Rock×5, Paper×2, Scissors×0");
        System.out.println("  Most used = Rock  →  computer should pick Paper (beats Rock)");

        Strategy mostUsed = new MostUsed();
        String move = mostUsed.getMove("P");    // current player move is irrelevant
        System.out.println("  MostUsed returned: " + move);  // should print P

        assertMove("MostUsed (Rock is most)", move, "P");

        System.out.println();
    }

    /**
     * Tests the LastUsed inner strategy.
     *
     * <p>The computer should always pick the move that beats the player's
     * <em>previous</em> move.</p>
     * <ul>
     *   <li>After player plays R, computer should pick P</li>
     *   <li>After player plays P, computer should pick S</li>
     *   <li>After player plays S, computer should pick R</li>
     * </ul>
     */
    private void testLastUsed()
    {
        System.out.println("--- LastUsed Strategy (inner class) ---");
        resetCounts();

        Strategy lastUsed = new LastUsed();

        // Round 1: player plays R
        simulatePlayerMove("R");
        System.out.println("  Player last played: R  →  computer should pick P (beats R)");
        String move = lastUsed.getMove("P");
        System.out.println("  LastUsed returned: " + move);  // should print P
        assertMove("LastUsed after R", move, "P");

        // Round 2: player plays P
        simulatePlayerMove("P");
        System.out.println("  Player last played: P  →  computer should pick S (beats P)");
        move = lastUsed.getMove("R");
        System.out.println("  LastUsed returned: " + move);  // should print S
        assertMove("LastUsed after P", move, "S");

        // Round 3: player plays S
        simulatePlayerMove("S");
        System.out.println("  Player last played: S  →  computer should pick R (beats S)");
        move = lastUsed.getMove("P");
        System.out.println("  LastUsed returned: " + move);  // should print R
        assertMove("LastUsed after S", move, "R");

        System.out.println();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Assertion helper
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Prints a PASS or FAIL message for a single move assertion.
     *
     * @param label    a short description of the test case
     * @param actual   the move actually returned by the strategy
     * @param expected the move that should have been returned
     */
    private void assertMove(String label, String actual, String expected)
    {
        if (actual.equals(expected))
        {
            System.out.println("  PASS [" + label + "] → " + actual);
        }
        else
        {
            System.out.println("  FAIL [" + label + "] expected=" + expected + "  got=" + actual);
        }
    }
}