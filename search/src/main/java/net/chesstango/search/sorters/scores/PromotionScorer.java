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
    public long score(Move move) {
        if (move instanceof MovePromotion movePromotion) {
            return piecePromotionValue(movePromotion.getPromotion());
        } else {
            return 0L;
        }
    }

    private static long piecePromotionValue(Piece piece) {
        return switch (piece) {
            case QUEEN_WHITE, QUEEN_BLACK -> 5L;
            case ROOK_WHITE, ROOK_BLACK -> 4L;
            case BISHOP_WHITE, BISHOP_BLACK -> 3L;
            case KNIGHT_WHITE, KNIGHT_BLACK -> 2L;
            default -> throw new RuntimeException("Invalid promotion piece");
        };
    }
}
