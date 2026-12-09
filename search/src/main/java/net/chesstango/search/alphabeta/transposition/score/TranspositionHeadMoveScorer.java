package net.chesstango.search.alphabeta.transposition.score;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.transposition.TTable;
import net.chesstango.search.alphabeta.transposition.TranspositionEntry;
import net.chesstango.search.sorters.SortListener;
import net.chesstango.search.sorters.scores.MoveScorer;

/**
 * @author Mauricio Coria
 */
public class TranspositionHeadMoveScorer implements MoveScorer, Acceptor, SortListener {

    private final TranspositionEntry entryWorkspace;

    @Getter
    @Setter
    private MoveScorer next;

    @Getter
    @Setter
    private TTable tTable;

    @Setter
    private Game game;

    @Setter(AccessLevel.PACKAGE)
    @Getter(AccessLevel.PACKAGE)
    private short bestMoveEncoded;

    @Setter(AccessLevel.PACKAGE)
    @Getter(AccessLevel.PACKAGE)
    private int bestMoveValue;

    public TranspositionHeadMoveScorer() {
        entryWorkspace = new TranspositionEntry();
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void beforeSort(final int currentPly) {
        long hash = game.getPosition().getZobristHash();
        if (tTable.load(hash, entryWorkspace) && hash == entryWorkspace.getHash()) {
            bestMoveEncoded = entryWorkspace.getMove();
            bestMoveValue = entryWorkspace.getValue();
        } else {
            bestMoveEncoded = 0;
        }
    }

    @Override
    public long score(Move move) {
        if (bestMoveEncoded != 0 && bestMoveEncoded == move.binaryEncoding()) {
            return 2L * Integer.MAX_VALUE + bestMoveValue;
        }
        return next.score(move);
    }
}
