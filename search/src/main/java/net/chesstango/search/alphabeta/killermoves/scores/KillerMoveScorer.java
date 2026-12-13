package net.chesstango.search.alphabeta.killermoves.scores;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.moves.Move;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.killermoves.KillerMoves;
import net.chesstango.search.sorters.SortListener;
import net.chesstango.search.sorters.comparators.MoveComparator;
import net.chesstango.search.sorters.scores.MoveScorer;

/**
 * @author Mauricio Coria
 */
public class KillerMoveScorer implements MoveScorer, Acceptor, SortListener {

    @Getter
    @Setter
    private MoveComparator next;

    @Setter
    private KillerMoves killerMoves;

    private int currentPly;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void beforeSort(int currentPly) {
        this.currentPly = currentPly;
    }


    @Override
    public int score(Move move) {
        if(killerMoves.isKiller(move, currentPly)){
            return Integer.MAX_VALUE;
        }
        return Integer.MIN_VALUE;
    }
}
