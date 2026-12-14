package net.chesstango.search.sorters.scores;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.moves.Move;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;
import net.chesstango.search.sorters.comparators.MoveComparator;

/**
 * @author Mauricio Coria
 */
@Setter
@Getter
public class NoQuietScorer implements MoveScorer, Acceptor {

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public int score(Move move) {
        return !move.isQuiet() ? Integer.MAX_VALUE : Integer.MIN_VALUE;
    }
}
