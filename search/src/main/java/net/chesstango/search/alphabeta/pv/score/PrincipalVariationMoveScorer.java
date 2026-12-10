package net.chesstango.search.alphabeta.pv.score;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.search.Acceptor;
import net.chesstango.search.PVMove;
import net.chesstango.search.SearchListener;
import net.chesstango.search.Visitor;
import net.chesstango.search.sorters.SortListener;
import net.chesstango.search.sorters.scores.MoveScorer;

import java.util.List;

/**
 * @author Mauricio Coria
 */
public class PrincipalVariationMoveScorer implements MoveScorer, Acceptor, SearchListener, SortListener {

    @Getter
    @Setter
    private MoveScorer next;

    @Setter
    private List<PVMove> lastPVMoves;

    @Setter
    private Game game;

    private Move pvMove;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void beforeSearch() {
        lastPVMoves = null;
    }

    @Override
    public void beforeSort(int currentPly) {
        if (lastPVMoves != null) {
            if (lastPVMoves.size() > currentPly) {
                long hash = game.getPosition().getZobristHash();
                PVMove pvMove = lastPVMoves.get(currentPly);
                if (pvMove.hash() == hash) {
                    this.pvMove = pvMove.move();
                }
            }
        }
    }

    @Override
    public void afterSort() {
        this.pvMove = null;
    }

    @Override
    public long score(Move move) {
        if (pvMove != null && pvMove.equals(move)) {
            return Long.MAX_VALUE;
        }
        return next.score(move);
    }
}
