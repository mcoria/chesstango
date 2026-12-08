package net.chesstango.search.sorters.score;

import net.chesstango.board.moves.Move;

/**
 * @author Mauricio Coria
 */
public class NullMoveScorer implements MoveScorer {
    @Override
    public int score(Move move) {
        return 0;
    }
}
