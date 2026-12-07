package net.chesstango.search.sorters;

import net.chesstango.board.moves.Move;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveScoreIterator implements Iterator<Move> {
    private final List<MoveScore> movesScores;
    private int currentIdx;

    public MoveScoreIterator(List<MoveScore> movesScores) {
        this.movesScores = movesScores;
        this.currentIdx = 0;
    }

    @Override
    public boolean hasNext() {
        return currentIdx < movesScores.size();
    }

    @Override
    public Move next() {
        Move result = null;
        if (currentIdx < movesScores.size()) {
            MoveScore bestScore = movesScores.get(currentIdx);
            int bestIdx = currentIdx;
            for (int i = currentIdx + 1; i < movesScores.size(); i++) {
                MoveScore currentScore = movesScores.get(i);
                if (currentScore.score() > bestScore.score()) {
                    bestScore = currentScore;
                    bestIdx = i;
                }
            }
            result = bestScore.move();

            Collections.swap(movesScores, currentIdx, bestIdx);
            currentIdx++;
        }
        return result;
    }
}
