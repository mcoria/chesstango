package net.chesstango.search.sorters.scores;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Game;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.board.position.GameHistoryRecord;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;
import net.chesstango.search.sorters.SortListener;

import java.util.Objects;

/**
 * @author Mauricio Coria
 */
public class RecaptureScorer implements MoveScorer, Acceptor, SortListener {

    @Getter
    @Setter
    private MoveScorer next;

    @Setter
    private Game game;

    private Square previousMoveToSquare;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void beforeSort(final int currentPly) {
        previousMoveToSquare = null;
        GameHistoryRecord stateHistory = this.game.getHistory().peekLastRecord();
        if(stateHistory!= null) {
            Move previousMove = stateHistory.playedMove();
            if (previousMove != null && !previousMove.isQuiet()) {
                previousMoveToSquare = previousMove.getTo().square();
            }
        }
    }

    @Override
    public long score(Move move) {
        int add = 0;
        if (previousMoveToSquare != null) {
            Square moveToSquare = move.getTo().square();
            if (Objects.equals(previousMoveToSquare, moveToSquare)) {
                add = 100;
            }
        }
        return add + next.score(move);
    }
}
