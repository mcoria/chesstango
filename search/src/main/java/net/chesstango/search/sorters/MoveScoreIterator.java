package net.chesstango.search.sorters;

import net.chesstango.board.moves.Move;

import java.util.Iterator;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveScoreIterator implements Iterator<Move> {
    private final List<MoveScore> movesScores;

    public MoveScoreIterator(List<MoveScore> movesScores) {
        this.movesScores = movesScores;
    }

    @Override
    public boolean hasNext() {
        return false;
    }

    @Override
    public Move next() {
        return null;
    }
}
