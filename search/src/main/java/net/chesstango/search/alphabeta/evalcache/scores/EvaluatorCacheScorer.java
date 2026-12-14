package net.chesstango.search.alphabeta.evalcache.scores;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Color;
import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.containers.MoveToHashMap;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.evalcache.EvaluatorCache;
import net.chesstango.search.alphabeta.evalcache.EvaluatorCacheEntry;
import net.chesstango.search.sorters.SortListener;
import net.chesstango.search.sorters.comparators.MoveComparator;
import net.chesstango.search.sorters.scores.MoveScorer;

/**
 * @author Mauricio Coria
 */
public class EvaluatorCacheScorer implements MoveScorer, Acceptor, SortListener {

    @Getter
    @Setter
    private EvaluatorCache evaluatorCache;

    @Setter
    private Game game;

    private Color currentTurn;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void beforeSort(final int currentPly) {
        this.currentTurn = game.getPosition().getCurrentTurn();
    }


    @Override
    public int score(Move move) {
        final long hash = move.getZobristHash();
        final EvaluatorCacheEntry moveEvaluation = evaluatorCache.read(hash);
        if (moveEvaluation != null){
            return Color.WHITE.equals(currentTurn) ? moveEvaluation.getEvaluation() : -moveEvaluation.getEvaluation();
        }
        return Integer.MIN_VALUE;
    }
}
