package net.chesstango.search.sorters.scores;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Piece;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.MovePromotion;

/**
 * @author Mauricio Coria
 */
@Setter
@Getter
public class PromotionScorer implements MoveScorer {

    @Override
    public int score(Move move) {
        if (move instanceof MovePromotion movePromotion) {
            return piecePromotionValue(movePromotion.getPromotion());
        } else {
            return Integer.MIN_VALUE;
        }
    }

    private static int piecePromotionValue(Piece piece) {
        return switch (piece) {
            case QUEEN_WHITE, QUEEN_BLACK -> 4;
            case ROOK_WHITE, ROOK_BLACK -> 3;
            case BISHOP_WHITE, BISHOP_BLACK -> 2;
            case KNIGHT_WHITE, KNIGHT_BLACK -> 1;
            default -> throw new RuntimeException("Invalid promotion piece");
        };
    }
}
