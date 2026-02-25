/**
 * Strategy interface for the Rock Paper Scissors game.
 * Defines the contract for all computer move strategies.
 * This is an implementation of the Strategy Design Pattern.
 *
 * @author Han Nguyen
 * @version 1.0
 */
public interface Strategy
{
    /**
     * Determines and returns the computer's move.
     *
     * @param playerMove the player's move: "R", "P", or "S"
     * @return the computer's move: "R", "P", or "S"
     */
    public String getMove(String playerMove);
}