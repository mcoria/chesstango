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
    private final int scoreDimensions;
    private int currentIdx;

    public MoveScoreIterator(List<MoveScore> movesScores, int scoreDimensions) {
        this.movesScores = movesScores;
        this.scoreDimensions = scoreDimensions;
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
            int[] bestScores = bestScore.scores();
            int bestIdx = currentIdx;
            for (int i = currentIdx + 1; i < movesScores.size(); i++) {
                MoveScore currentScore = movesScores.get(i);
                int[] currentScores = currentScore.scores();
                for (int j = 0; j < scoreDimensions; j++) {
                    if (currentScores[j] > bestScores[j]) {
                        bestScore = currentScore;
                        bestScores = currentScores;
                        bestIdx = i;
                        break;
                    } else if (currentScores[j] < bestScores[j]) {
                        break;
                    }

                    //currentScores[j] == bestScores[j]
                }
            }
            result = bestScore.move();

            Collections.swap(movesScores, currentIdx, bestIdx);
            currentIdx++;
        }
        return result;
    }
}
