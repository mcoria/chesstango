package net.chesstango.search.sorters.scores;

import net.chesstango.board.moves.Move;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;

import java.util.Comparator;

/**
 * @author Mauricio Coria
 */
public class DefaultScorer implements MoveScorer, Acceptor {
    private static final int PROMOTION_FACTOR = 1_500_000;
    private static final int MVV_LVA_FACTOR = 25_000;
    private static final int JUMP_FACTOR = 1;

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
    public int score(Move move) {
        return PROMOTION_FACTOR * promotionScorer.score(move) + MVV_LVA_FACTOR * mvvLvaScorer.score(move) + JUMP_FACTOR * jumpScorer.score(move);
    }

    public static Comparator<Move> createComparator() {
        return new Comparator<Move>() {
            final DefaultScorer defaultScorer = new DefaultScorer();

            @Override
            public int compare(Move m1, Move m2) {
                int m1Score = defaultScorer.score(m1);
                int m2Score = defaultScorer.score(m2);
                if (m1Score > m2Score) {
                    return 1;
                } else if (m1Score < m2Score) {
                    return -1;
                }
                return 0;
            }
        };
    }
}
