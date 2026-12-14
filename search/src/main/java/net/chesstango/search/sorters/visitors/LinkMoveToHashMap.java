package net.chesstango.search.sorters.visitors;

import net.chesstango.board.moves.containers.MoveToHashMap;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.evalcache.comparators.EvaluatorCacheComparator;

/**
 * @author Mauricio Coria
 */
public class LinkMoveToHashMap implements Visitor {
    private final MoveToHashMap moveToZobrist;

    public LinkMoveToHashMap(MoveToHashMap moveToZobrist) {
        this.moveToZobrist = moveToZobrist;
    }


    @Override
    public void visit(EvaluatorCacheComparator evaluatorCacheComparator) {
        evaluatorCacheComparator.setMoveToZobrist(moveToZobrist);
    }


}
