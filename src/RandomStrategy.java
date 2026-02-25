import java.util.Random;

/**
 * Random strategy for the Rock Paper Scissors game.
 * The computer randomly selects Rock, Paper, or Scissors
 * with equal probability (roughly 33% each).
 * Implemented as an external class per the lab specification.
 *
 * @author Han Nguyen
 * @version 1.0
 */
public class RandomStrategy implements Strategy
{
    /** Random number generator used to select the computer's move. */
    private Random random;

    /**
     * Constructs a new RandomStrategy and initialises the random generator.
     */
    public RandomStrategy()
    {
        random = new Random();
    }

    /**
     * Returns a randomly chosen move, independent of the player's move.
     *
     * @param playerMove the player's move (not used by this strategy)
     * @return a random move: "R", "P", or "S"
     */
    @Override
    public String getMove(String playerMove)
    {
        String[] moves = {"R", "P", "S"};
        return moves[random.nextInt(3)];
    }
}