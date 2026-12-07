package net.chesstango.search.sorters.score;

import net.chesstango.board.moves.Move;

/**
 * @author Mauricio Coria
 */
public interface MoveScorer {
    int score(Move move, int baseScore);
}
