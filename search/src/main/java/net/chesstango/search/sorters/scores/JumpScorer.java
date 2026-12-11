package net.chesstango.search.sorters.scores;

import net.chesstango.board.Color;
import net.chesstango.board.Piece;
import net.chesstango.board.PiecePositioned;
import net.chesstango.board.moves.Move;

/**
 * @author Mauricio Coria
 */
public class JumpScorer implements MoveScorer {

    private static final long PIECE_FACTOR = 4096;
    private static final long FROM_RANK_FACTOR = 512;
    private static final long FROM_FILE_FACTOR = 64;
    private static final long TO_RANK_FACTOR = 8;
    private static final long TO_FILE_FACTOR = 1;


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

        return PIECE_FACTOR * movePieceValue + FROM_RANK_FACTOR * fromRank + FROM_FILE_FACTOR * fromFile + TO_RANK_FACTOR * toRank + TO_FILE_FACTOR * toFile;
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
