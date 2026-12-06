package net.chesstango.search.sorters;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.moves.Move;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.debug.DebugNodeTracker;
import net.chesstango.search.alphabeta.debug.model.DebugNode;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class DegubMoveSorter implements MoveSorter, Acceptor {

    @Setter
    @Getter
    private MoveSorter next;

    @Setter
    private DebugNodeTracker debugNodeTracker;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public Iterable<Move> getOrderedMoves(final int currentPly) {
        DebugNode currentNode = debugNodeTracker.getCurrentNode();

        List<String> sortedMovesStr = new ArrayList<>();

        currentNode.setSortedMoves(sortedMovesStr);

        return new IterableDebug(sortedMovesStr, next.getOrderedMoves(currentPly));
    }

    static class IterableDebug implements Iterable<Move> {

        private final List<String> sortedMovesStr;

        private final Iterable<Move> sortedMoves;

        IterableDebug(List<String> sortedMovesStr, Iterable<Move> sortedMoves) {
            this.sortedMovesStr = sortedMovesStr;
            this.sortedMoves = sortedMoves;
        }

        @Override
        public Iterator<Move> iterator() {
            final Iterator<Move> iterator = sortedMoves.iterator();
            return new Iterator<>() {
                @Override
                public boolean hasNext() {
                    return iterator.hasNext();
                }

                @Override
                public Move next() {
                    Move move = iterator.next();
                    if (move != null) {
                        sortedMovesStr.add(move.coordinateEncoding());
                    }
                    return move;
                }
            };
        }
    }

}
