package net.chesstango.search.sorters.score;

import net.chesstango.board.moves.Move;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;

/**
 * @author Mauricio Coria
 */
public class NullMoveScorer implements MoveScorer, Acceptor {

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public int score(Move move) {
        return 0;
    }
}
