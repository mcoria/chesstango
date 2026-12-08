package net.chesstango.search.sorters.score;

import net.chesstango.board.moves.Move;

/**
 * @author Mauricio Coria
 */
public class NullMoveScore implements MoveScorer {
    @Override
    public int score(Move move, int baseScore) {
        return baseScore;
    }
}
