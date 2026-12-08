package net.chesstango.search.sorters.score;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Piece;
import net.chesstango.board.PiecePositioned;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.MoveCaptureEnPassant;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;

/**
 * @author Mauricio Coria
 */
@Setter
@Getter
public class MvvLvaScorer implements MoveScorer, Acceptor {
    // MVV_VLA[victim][attacker]
    private static final int[][] MVVLVA_MATRIX = {
            {
                    0, 0, 0, 0, 0, 0, 0
            }, // victim K, attacker K, Q, R, B, N, P, None

            {
                    50, 51, 52, 53, 54, 55, 0
            }, // victim Q, attacker K, Q, R, B, N, P, None

            {
                    40, 41, 42, 43, 44, 45, 0
            }, // victim R, attacker K, Q, R, B, N, P, None

            {
                    30, 31, 32, 33, 34, 35, 0
            }, // victim B, attacker K, Q, R, B, N, P, None

            {
                    20, 21, 22, 23, 24, 25, 0
            }, // victim N, attacker K, Q, R, B, N, P, None

            {
                    10, 11, 12, 13, 14, 15, 0
            }, // victim P, attacker K, Q, R, B, N, P, None

            {
                    0, 0, 0, 0, 0, 0, 0
            }  // victim None, attacker K, Q, R, B, N, P, None
    };

    private MoveScorer next;

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public int score(Move move) {
        int value = getValue(move);
        return value + next.score(move);
    }


    private int getValue(Move move) {
        int attackerIdx = getIdx(move.getFrom().piece());
        int victimIdx = 0;
        if (move instanceof MoveCaptureEnPassant moveCaptureEnPassant) {
            victimIdx = getIdx(moveCaptureEnPassant.getCapture().piece());
        } else {
            PiecePositioned to = move.getTo();
            if (to.piece() == null) {
                victimIdx = 6;
            } else {
                victimIdx = getIdx(to.piece());
            }
        }

        return MVVLVA_MATRIX[victimIdx][attackerIdx];
    }

    private int getIdx(Piece piece) {
        return switch (piece) {
            case KING_WHITE, KING_BLACK -> 0;
            case QUEEN_WHITE, QUEEN_BLACK -> 1;
            case ROOK_WHITE, ROOK_BLACK -> 2;
            case BISHOP_WHITE, BISHOP_BLACK -> 3;
            case KNIGHT_WHITE, KNIGHT_BLACK -> 4;
            case PAWN_WHITE, PAWN_BLACK -> 5;
        };
    }
}
