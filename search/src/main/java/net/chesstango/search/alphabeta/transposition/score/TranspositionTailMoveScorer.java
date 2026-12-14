package net.chesstango.search.alphabeta.transposition.score;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.moves.Move;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.transposition.TTable;
import net.chesstango.search.alphabeta.transposition.TranspositionEntry;
import net.chesstango.search.sorters.scores.MoveScorer;

/**
 * @author Mauricio Coria
 */
public class TranspositionTailMoveScorer implements MoveScorer, Acceptor {

    private final TranspositionEntry entryWorkspace;

    @Setter
    @Getter
    private TTable tTable;

    public TranspositionTailMoveScorer() {
        entryWorkspace = new TranspositionEntry();
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public int score(Move move) {
        long hash = move.getZobristHash();

        boolean loaded = tTable.load(hash, entryWorkspace) && hash == entryWorkspace.getHash();

        return loaded ? (-1) * entryWorkspace.getValue()  : Integer.MIN_VALUE;
    }

}