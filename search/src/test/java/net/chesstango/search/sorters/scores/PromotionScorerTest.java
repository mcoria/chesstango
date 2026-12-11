package net.chesstango.search.sorters.scores;

import net.chesstango.board.Game;
import net.chesstango.board.Piece;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.gardel.fen.FEN;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mauricio Coria
 */
public class PromotionScorerTest {

    @Test
    public void testScoresWhitePromotionsByPromotedPiece() {
        PromotionScorer scorer = new PromotionScorer();

        Game game = Game.from(FEN.from("k7/4P3/8/8/8/8/8/K7 w - - 0 1"));

        assertEquals(4, scorer.score(game.getMove(Square.e7, Square.e8, Piece.QUEEN_WHITE)));
        assertEquals(3, scorer.score(game.getMove(Square.e7, Square.e8, Piece.ROOK_WHITE)));
        assertEquals(2, scorer.score(game.getMove(Square.e7, Square.e8, Piece.BISHOP_WHITE)));
        assertEquals(1, scorer.score(game.getMove(Square.e7, Square.e8, Piece.KNIGHT_WHITE)));
    }

    @Test
    public void testScoresBlackPromotionsByPromotedPiece() {
        PromotionScorer scorer = new PromotionScorer();

        Game game = Game.from(FEN.from("4k3/8/8/8/8/8/4p3/K7 b - - 0 1"));

        assertEquals(4, scorer.score(game.getMove(Square.e2, Square.e1, Piece.QUEEN_BLACK)));
        assertEquals(3, scorer.score(game.getMove(Square.e2, Square.e1, Piece.ROOK_BLACK)));
        assertEquals(2, scorer.score(game.getMove(Square.e2, Square.e1, Piece.BISHOP_BLACK)));
        assertEquals(1, scorer.score(game.getMove(Square.e2, Square.e1, Piece.KNIGHT_BLACK)));
    }

    @Test
    public void testQuietMove() {
        PromotionScorer scorer = new PromotionScorer();

        Game game = Game.from(FEN.START_POSITION);

        Move quietMove = game.getMove(Square.e2, Square.e4);

        assertEquals(Integer.MIN_VALUE, scorer.score(quietMove));
    }

    @Test
    public void testPromotionScoreQueen() {
        PromotionScorer scorer = new PromotionScorer();

        Game game = Game.from(FEN.from("k7/4P3/8/8/8/8/8/K7 w - - 0 1"));

        Move promotion = game.getMove(Square.e7, Square.e8, Piece.QUEEN_WHITE);

        assertEquals(4, scorer.score(promotion));
    }
}