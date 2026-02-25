import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

/**
 * RockPaperScissorsFrame is the main GUI class for the Rock Paper Scissors game.
 * Extends JFrame and contains all game logic, GUI components, and the three
 * inner Strategy implementations: LeastUsed, MostUsed, and LastUsed.
 *
 * <p>Strategy probability table:</p>
 * <ul>
 *   <li>1–10:   Cheat   (10%)</li>
 *   <li>11–30:  Least Used (20%)</li>
 *   <li>31–50:  Most Used  (20%)</li>
 *   <li>51–70:  Last Used  (20%)</li>
 *   <li>71–100: Random     (30%)</li>
 * </ul>
 *
 * @author Han Nguyen
 * @version 1.0
 */
public class RockPaperScissorsFrame extends JFrame
{
    // ── Session win/tie counters ─────────────────────────────────────────────
    /** Running total of rounds the player has won. */
    private int playerWins = 0;

    /** Running total of rounds the computer has won. */
    private int computerWins = 0;

    /** Running total of tied rounds. */
    private int ties = 0;

    // ── Player symbol usage counts (accessed by inner Strategy classes) ──────
    /** Number of times the player has chosen Rock this session. */
    private int playerRockCount = 0;

    /** Number of times the player has chosen Paper this session. */
    private int playerPaperCount = 0;

    /** Number of times the player has chosen Scissors this session. */
    private int playerScissorsCount = 0;

    /** The player's move from the previous round; empty string before first round. */
    private String lastPlayerMove = "";

    // ── Strategy instances ───────────────────────────────────────────────────
    /** External Cheat strategy instance. */
    private Strategy cheatStrategy = new Cheat();

    /** External Random strategy instance. */
    private Strategy randomStrategy = new RandomStrategy();

    /** Inner LeastUsed strategy instance. */
    private Strategy leastUsedStrategy = new LeastUsed();

    /** Inner MostUsed strategy instance. */
    private Strategy mostUsedStrategy = new MostUsed();

    /** Inner LastUsed strategy instance. */
    private Strategy lastUsedStrategy = new LastUsed();

    /** Random number generator for selecting which strategy to use (1–100). */
    private Random strategyRandom = new Random();

    // ── GUI components ───────────────────────────────────────────────────────
    /** Read-only text field showing the player's win count. */
    private JTextField playerWinsField;

    /** Read-only text field showing the computer's win count. */
    private JTextField computerWinsField;

    /** Read-only text field showing the number of ties. */
    private JTextField tiesField;

    /** Scrollable text area that accumulates one result line per round. */
    private JTextArea resultsArea;

    // ── Image resource paths (place images inside src/images/) ───────────────
    private static final String IMG_ROCK     = "/rock.png";
    private static final String IMG_PAPER    = "/paper.png";
    private static final String IMG_SCISSORS = "/scissors.png";
    private static final String IMG_QUIT     = "/exit.png";

    // ════════════════════════════════════════════════════════════════════════
    //  Constructor
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Constructs and displays the Rock Paper Scissors game window.
     * Builds all panels and makes the frame visible.
     */
    public RockPaperScissorsFrame()
    {
        super("Rock Paper Scissors Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(buildButtonPanel(),  BorderLayout.NORTH);
        add(buildStatsPanel(),   BorderLayout.CENTER);
        add(buildResultsPanel(), BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(620, 520));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Panel builders
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Builds the move-selection panel containing Rock, Paper, Scissors,
     * and Quit buttons, each with an ImageIcon and a titled border.
     *
     * @return the configured JPanel
     */
    private JPanel buildButtonPanel()
    {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        panel.setBorder(new TitledBorder("Choose Your Move"));

        // Single ActionListener shared by all three move buttons
        ActionListener moveListener = new MoveListener();

        JButton rockBtn     = createMoveButton("Rock",     "R", IMG_ROCK,     moveListener);
        JButton paperBtn    = createMoveButton("Paper",    "P", IMG_PAPER,    moveListener);
        JButton scissorsBtn = createMoveButton("Scissors", "S", IMG_SCISSORS, moveListener);

        JButton quitBtn = new JButton("Quit");
        loadIcon(quitBtn, IMG_QUIT);
        quitBtn.setPreferredSize(new Dimension(110, 90));
        quitBtn.addActionListener(e -> System.exit(0));

        panel.add(rockBtn);
        panel.add(paperBtn);
        panel.add(scissorsBtn);
        panel.add(quitBtn);

        return panel;
    }

    /**
     * Creates a single move button with the given label, action command,
     * icon, and listener.
     *
     * @param label    the text displayed on the button
     * @param command  the action command string ("R", "P", or "S")
     * @param iconPath the classpath resource path for the button icon
     * @param listener the ActionListener to attach
     * @return the configured JButton
     */
    private JButton createMoveButton(String label, String command,
                                     String iconPath, ActionListener listener)
    {
        JButton btn = new JButton(label);
        btn.setActionCommand(command);
        btn.setPreferredSize(new Dimension(110, 90));
        btn.setVerticalTextPosition(SwingConstants.BOTTOM);
        btn.setHorizontalTextPosition(SwingConstants.CENTER);
        loadIcon(btn, iconPath);
        btn.addActionListener(listener);
        return btn;
    }

    /**
     * Attempts to load an image resource from the given classpath path and
     * sets it as the icon of the supplied button. Silently skips if the
     * resource cannot be found.
     *
     * @param btn  the button to decorate with an icon
     * @param path the classpath resource path (e.g. "/images/rock.png")
     */
    private void loadIcon(JButton btn, String path)
    {
        java.net.URL url = getClass().getResource(path);
        if (url != null)
        {
            ImageIcon icon = new ImageIcon(url);
            Image scaled = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            btn.setIcon(new ImageIcon(scaled));
        }
    }

    /**
     * Builds the statistics panel with three labelled, read-only JTextFields
     * showing running totals for Player Wins, Computer Wins, and Ties.
     *
     * @return the configured JPanel
     */
    private JPanel buildStatsPanel()
    {
        JPanel panel = new JPanel(new GridLayout(1, 3, 15, 0));
        panel.setBorder(new TitledBorder("Statistics"));

        playerWinsField   = createStatField();
        computerWinsField = createStatField();
        tiesField         = createStatField();

        panel.add(labelledStat("Player Wins:",   playerWinsField));
        panel.add(labelledStat("Computer Wins:", computerWinsField));
        panel.add(labelledStat("Ties:",          tiesField));

        updateStatsDisplay();
        return panel;
    }

    /**
     * Creates a read-only, horizontally centred JTextField for displaying
     * a single statistic value.
     *
     * @return the configured JTextField
     */
    private JTextField createStatField()
    {
        JTextField field = new JTextField("0", 5);
        field.setEditable(false);
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setFont(new Font("Arial", Font.BOLD, 18));
        return field;
    }

    /**
     * Wraps a JLabel and a JTextField together in a small BorderLayout panel
     * for use inside the stats panel.
     *
     * @param labelText the descriptive label string
     * @param field     the read-only text field to display beneath the label
     * @return the assembled JPanel
     */
    private JPanel labelledStat(String labelText, JTextField field)
    {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        JLabel lbl = new JLabel(labelText, SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.PLAIN, 14));
        p.add(lbl,   BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    /**
     * Builds the results panel containing a non-editable, scrollable JTextArea
     * that accumulates one result line per round played.
     *
     * @return the configured JPanel
     */
    private JPanel buildResultsPanel()
    {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new TitledBorder("Game Results"));

        resultsArea = new JTextArea(10, 50);
        resultsArea.setEditable(false);
        resultsArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultsArea.setLineWrap(true);
        resultsArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(resultsArea);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Game logic
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Executes one complete round of Rock Paper Scissors.
     * Updates player symbol counts, selects a strategy via probability,
     * obtains the computer move, evaluates the outcome, appends a result
     * line to the JTextArea, and refreshes the statistics display.
     *
     * @param playerMove the player's chosen move: "R", "P", or "S"
     */
    private void playRound(String playerMove)
    {
        // Update player symbol usage counts before strategy selection
        switch (playerMove)
        {
            case "R":
                playerRockCount++;
                break;
            case "P":
                playerPaperCount++;
                break;
            case "S":
                playerScissorsCount++;
                break;
        }

        // Generate probability value 1–100 to select strategy
        int prob = strategyRandom.nextInt(100) + 1;
        String strategyName;
        String computerMove;

        if (prob <= 10)
        {
            strategyName = "Cheat";
            computerMove = cheatStrategy.getMove(playerMove);
        }
        else if (prob <= 30)
        {
            strategyName = "Least Used";
            computerMove = leastUsedStrategy.getMove(playerMove);
        }
        else if (prob <= 50)
        {
            strategyName = "Most Used";
            computerMove = mostUsedStrategy.getMove(playerMove);
        }
        else if (prob <= 70)
        {
            // LastUsed cannot run on the very first round
            if (lastPlayerMove.isEmpty())
            {
                strategyName = "Random (Last Used fallback)";
                computerMove = randomStrategy.getMove(playerMove);
            }
            else
            {
                strategyName = "Last Used";
                computerMove = lastUsedStrategy.getMove(playerMove);
            }
        }
        else
        {
            strategyName = "Random";
            computerMove = randomStrategy.getMove(playerMove);
        }

        // Evaluate outcome, update counters, and build the result line
        String resultLine = evaluateRound(playerMove, computerMove, strategyName);

        // Append result to the scrolling log
        resultsArea.append(resultLine + "\n");
        resultsArea.setCaretPosition(resultsArea.getDocument().getLength());

        // Refresh stats display
        updateStatsDisplay();

        // Save this round's player move for the LastUsed strategy
        lastPlayerMove = playerMove;
    }

    /**
     * Determines the winner of a single round, increments the appropriate
     * counter, and builds the formatted result string.
     *
     * @param playerMove   the player's move
     * @param computerMove the computer's move
     * @param strategyName the name of the strategy the computer used
     * @return a formatted result string, e.g.
     *         "Rock breaks Scissors. (Player wins! Computer: Least Used)"
     */
    private String evaluateRound(String playerMove, String computerMove, String strategyName)
    {
        String outcome;
        String winner;

        if (playerMove.equals(computerMove))
        {
            ties++;
            outcome = moveName(playerMove) + " ties " + moveName(computerMove);
            winner  = "Tie!";
        }
        else if (beats(playerMove, computerMove))
        {
            playerWins++;
            outcome = beatsDescription(playerMove, computerMove);
            winner  = "Player wins!";
        }
        else
        {
            computerWins++;
            outcome = beatsDescription(computerMove, playerMove);
            winner  = "Computer wins!";
        }

        return outcome + " (" + winner + " Computer: " + strategyName + ")";
    }

    /**
     * Returns {@code true} if {@code move} beats {@code other} according
     * to the standard Rock Paper Scissors rules.
     *
     * @param move  the move being evaluated
     * @param other the opposing move
     * @return true if move beats other; false otherwise
     */
    private boolean beats(String move, String other)
    {
        return (move.equals("R") && other.equals("S"))
                || (move.equals("P") && other.equals("R"))
                || (move.equals("S") && other.equals("P"));
    }

    /**
     * Returns a human-readable description of how the winning move beats
     * the losing move, matching the assignment's required phrasing.
     *
     * @param winner the winning move code
     * @param loser  the losing move code
     * @return e.g. "Rock breaks Scissors", "Paper covers Rock",
     *         or "Scissors cuts Paper"
     */
    private String beatsDescription(String winner, String loser)
    {
        if (winner.equals("R") && loser.equals("S"))
            return "Rock breaks Scissors";
        if (winner.equals("P") && loser.equals("R"))
            return "Paper covers Rock";
        if (winner.equals("S") && loser.equals("P"))
            return "Scissors cuts Paper";

        return moveName(winner) + " beats " + moveName(loser);
    }

    /**
     * Converts a single-letter move code to its full display name.
     *
     * @param move "R", "P", or "S"
     * @return "Rock", "Paper", "Scissors", or "Unknown"
     */
    private String moveName(String move)
    {
        switch (move)
        {
            case "R": return "Rock";
            case "P": return "Paper";
            case "S": return "Scissors";
            default:  return "Unknown";
        }
    }

    /**
     * Returns the move that beats the given move.
     * Used by all three inner Strategy classes.
     *
     * @param move the move to counter
     * @return "P" if move is "R", "S" if move is "P", "R" if move is "S"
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
     * Refreshes all three statistics text fields with the current
     * win and tie counts.
     */
    private void updateStatsDisplay()
    {
        playerWinsField.setText(String.valueOf(playerWins));
        computerWinsField.setText(String.valueOf(computerWins));
        tiesField.setText(String.valueOf(ties));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  ActionListener (single listener for all three move buttons)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * MoveListener handles button-click events for the Rock, Paper, and
     * Scissors buttons. A single instance of this listener is attached to
     * all three buttons; the action command identifies which button was clicked.
     */
    private class MoveListener implements ActionListener
    {
        /**
         * Invoked when the user clicks Rock, Paper, or Scissors.
         * The action command ("R", "P", or "S") is passed directly
         * to {@code playRound} as the player's move.
         *
         * @param ae the ActionEvent fired by the clicked button
         */
        @Override
        public void actionPerformed(ActionEvent ae)
        {
            String playerMove = ae.getActionCommand();
            playRound(playerMove);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Inner Strategy classes
    //  (must be inner classes because they access the enclosing frame's
    //   player symbol counts and lastPlayerMove field)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * LeastUsed inner strategy.
     * Keeps track of how many times the player has used each symbol and
     * picks the move that beats the symbol used least, on the assumption
     * the player is most likely to use what they have used the least recently.
     *
     * <p>Must be an inner class to access {@code playerRockCount},
     * {@code playerPaperCount}, and {@code playerScissorsCount}.</p>
     */
    private class LeastUsed implements Strategy
    {
        /**
         * Returns the move that beats the player's least-used symbol.
         *
         * @param playerMove the player's current move (not used in calculation)
         * @return the move that counters the player's least-used symbol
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
     * MostUsed inner strategy.
     * Picks the move that beats the symbol the player has used most,
     * on the assumption the player tends to repeat their favourite symbol.
     *
     * <p>Must be an inner class to access the player symbol counts.</p>
     */
    private class MostUsed implements Strategy
    {
        /**
         * Returns the move that beats the player's most-used symbol.
         *
         * @param playerMove the player's current move (not used in calculation)
         * @return the move that counters the player's most-used symbol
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
     * LastUsed inner strategy.
     * Assumes the player will repeat their previous move and picks
     * the symbol that would beat it. This strategy is an implementation
     * of the famous "prisoner's dilemma" solution in computer science.
     *
     * <p>Must be an inner class to access {@code lastPlayerMove}.
     * Should not be called on the very first round; the enclosing
     * {@code playRound} method falls back to Random in that case.</p>
     */
    private class LastUsed implements Strategy
    {
        /**
         * Returns the move that beats the player's previous move.
         *
         * @param playerMove the player's current move (not used; last move is used)
         * @return the move that counters {@code lastPlayerMove}
         */
        @Override
        public String getMove(String playerMove)
        {
            return getWinningMoveAgainst(lastPlayerMove);
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Entry point
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Application entry point.
     * Launches the GUI on the Swing Event Dispatch Thread using invokeLater.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(RockPaperScissorsFrame::new);
    }
}