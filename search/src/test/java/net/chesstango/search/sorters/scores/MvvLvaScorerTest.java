package net.chesstango.search.sorters.scores;

import net.chesstango.board.Game;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.MoveCaptureEnPassant;
import net.chesstango.gardel.fen.FEN;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/**
 * @author Mauricio Coria
 */
public class MvvLvaScorerTest {

    @Test
    public void testScoresCaptureByVictimAndAttacker() {
        MvvLvaScorer scorer = new MvvLvaScorer();

        Game game = Game.from(FEN.from("k7/8/8/3r4/4Q3/8/8/4K3 w - - 0 1"));

        Move queenCapturesRook = game.getMove(Square.e4, Square.d5);

        assertEquals(41, scorer.score(queenCapturesRook));
    }

    @Test
    public void testPieceColorsDoNotChangeCaptureScore() {
        MvvLvaScorer scorer = new MvvLvaScorer();

        Game game = Game.from(FEN.from("7k/8/8/4p3/3Q4/8/8/K7 b - - 0 1"));

        Move pawnCapturesQueen = game.getMove(Square.e5, Square.d4);

        assertEquals(55, scorer.score(pawnCapturesQueen));
    }

    @Test
    public void testQuietMoveHasZeroScore() {
        MvvLvaScorer scorer = new MvvLvaScorer();

        Game game = Game.from(FEN.START_POSITION);

        Move quietMove = game.getMove(Square.e2, Square.e4);

        assertEquals(0, scorer.score(quietMove));
    }

    @Test
    public void testEnPassantUsesCapturedPawnAsVictim() {
        MvvLvaScorer scorer = new MvvLvaScorer();

        Game game = Game.from(FEN.from("k7/8/8/3pP3/8/8/8/4K3 w - d6 0 1"));

        Move enPassant = game.getMove(Square.e5, Square.d6);

        assertInstanceOf(MoveCaptureEnPassant.class, enPassant);

        assertEquals(15, scorer.score(enPassant));
    }

    @Test
    public void testCapturePawn() {
        MvvLvaScorer scorer = new MvvLvaScorer();

        Game game = Game.from(FEN.from("r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2N2N2/PPPP1PPP/R1BQK2R w KQkq - 6 5"));

        Move capturePawnByBishop = game.getMove(Square.c4, Square.f7);

        Move capturePawnByKnight = game.getMove(Square.f3, Square.e5);

        assertEquals(13, scorer.score(capturePawnByBishop));

        assertEquals(14, scorer.score(capturePawnByKnight));
    }
}