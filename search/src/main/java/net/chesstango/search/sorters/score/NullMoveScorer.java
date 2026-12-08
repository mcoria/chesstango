package net.chesstango.search.sorters.score;

import net.chesstango.board.Piece;
import net.chesstango.board.PiecePositioned;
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
        PiecePositioned from = move.getFrom();
        return getMovePieceValue(from.piece());
    }

    static int getMovePieceValue(Piece piece) {
        return switch (piece) {
            case KING_WHITE, KING_BLACK -> 0;
            case ROOK_WHITE, ROOK_BLACK -> 1;
            case QUEEN_WHITE, QUEEN_BLACK -> 3;
            case BISHOP_WHITE, BISHOP_BLACK -> 4;
            case KNIGHT_WHITE, KNIGHT_BLACK -> 5;
            case PAWN_WHITE, PAWN_BLACK -> 6;
            default -> throw new RuntimeException("Invalid move piece");
        };
    }
}
