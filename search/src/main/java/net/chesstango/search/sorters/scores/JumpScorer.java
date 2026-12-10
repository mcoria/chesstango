package net.chesstango.search.sorters.scores;

import net.chesstango.board.Color;
import net.chesstango.board.Piece;
import net.chesstango.board.PiecePositioned;
import net.chesstango.board.moves.Move;

/**
 * @author Mauricio Coria
 */
public class JumpScorer implements MoveScorer {


    @Override
    public long score(Move move) {
        PiecePositioned from = move.getFrom();
        PiecePositioned to = move.getTo();
        if (Color.BLACK.equals(from.piece().getColor())) {
            from = from.getMirrorPosition();
            to = to.getMirrorPosition();
        }

        int movePieceValue = getMovePieceValue(from.piece());
        int fromRank = from.square().getRank();
        int fromFile = from.square().getFile();

        int toRank = to.square().getRank();
        int toFile = to.square().getFile();

        return movePieceValue + fromRank + fromFile + toRank + toFile;
    }

    static int getMovePieceValue(Piece piece) {
        return switch (piece) {
            case QUEEN_WHITE -> 5;
            case KNIGHT_WHITE -> 4;
            case BISHOP_WHITE -> 3;
            case ROOK_WHITE -> 2;
            case PAWN_WHITE -> 1;
            case KING_WHITE -> 0;
            default -> throw new RuntimeException("Invalid piece");
        };
    }
}
