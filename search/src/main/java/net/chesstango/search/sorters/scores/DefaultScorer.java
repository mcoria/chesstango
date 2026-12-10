package net.chesstango.search.sorters.scores;

import net.chesstango.board.moves.Move;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;

/**
 * @author Mauricio Coria
 */
public class DefaultScorer implements MoveScorer, Acceptor {
    private final PromotionScorer promotionScorer;
    private final MvvLvaScorer mvvLvaScorer;
    private final JumpScorer jumpScorer;

    public DefaultScorer() {
        promotionScorer = new PromotionScorer();
        mvvLvaScorer = new MvvLvaScorer();
        jumpScorer = new JumpScorer();
    }


    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public long score(Move move) {
        return promotionScorer.score(move) + mvvLvaScorer.score(move) + jumpScorer.score(move);
    }
}
