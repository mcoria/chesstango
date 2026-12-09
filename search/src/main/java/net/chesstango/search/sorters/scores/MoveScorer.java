package net.chesstango.search.sorters.scores;

import net.chesstango.board.moves.Move;

/**
 * @author Mauricio Coria
 */
public interface MoveScorer {
    long score(Move move);
}
