/**
 * Cheat strategy for the Rock Paper Scissors game.
 * The computer cheats by always selecting the move that beats
 * the player's already-chosen move.
 * Implemented as an external class per the lab specification.
 *
 * @author Han Nguyen
 * @version 1.0
 */
public class Cheat implements Strategy
{
    /**
     * Returns the move that always beats the player's move.
     *
     * @param playerMove the player's move: "R", "P", or "S"
     * @return the winning counter-move: "P", "S", or "R" respectively
     */
    @Override
    public String getMove(String playerMove)
    {
        String computerMove = "";
        switch (playerMove)
        {
            case "R":
                computerMove = "P";   // Paper covers Rock
                break;
            case "P":
                computerMove = "S";   // Scissors cuts Paper
                break;
            case "S":
                computerMove = "R";   // Rock breaks Scissors
                break;
            default:
                computerMove = "X";
                break;
        }
        return computerMove;
    }
}