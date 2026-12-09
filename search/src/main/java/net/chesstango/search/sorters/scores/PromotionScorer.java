package net.chesstango.search.sorters.scores;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Piece;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.MovePromotion;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;

/**
 * @author Mauricio Coria
 */
@Setter
@Getter
public class PromotionScorer implements MoveScorer, Acceptor {

    private MoveScorer next;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public long score(Move move) {
        int add = 0;

        if (move instanceof MovePromotion movePromotion) {
            add = piecePromotionValue(movePromotion.getPromotion()) * 10;
        }

        return add + next.score(move);
    }

    private static int piecePromotionValue(Piece piece) {
        return switch (piece) {
            case QUEEN_WHITE, QUEEN_BLACK -> 5;
            case ROOK_WHITE, ROOK_BLACK -> 4;
            case BISHOP_WHITE, BISHOP_BLACK -> 3;
            case KNIGHT_WHITE, KNIGHT_BLACK -> 2;
            default -> throw new RuntimeException("Invalid promotion piece");
        };
    }
}
