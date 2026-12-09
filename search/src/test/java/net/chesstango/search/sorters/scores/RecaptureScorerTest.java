package net.chesstango.search.sorters.scores;

import net.chesstango.board.Game;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.gardel.fen.FEN;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mauricio Coria
 */
public class RecaptureScorerTest {

    @Test
    public void testAddsBonusWhenMoveRecapturesOnPreviousCaptureSquare() {
        RecaptureScorer scorer = createScorer();
        Game game = Game.from(FEN.from("k7/4p3/3n4/2B5/8/8/8/4K3 w - - 0 1"));

        game.executeMove(Square.c5, Square.d6);
        scorer.setGame(game);
        scorer.beforeSort(0);

        Move recapture = game.getMove(Square.e7, Square.d6);

        assertEquals(107, scorer.score(recapture));
    }

    @Test
    public void testDoesNotAddBonusForDifferentDestination() {
        RecaptureScorer scorer = createScorer();
        Game game = Game.from(FEN.from("k7/4p3/3n4/2B5/8/8/8/4K3 w - - 0 1"));

        game.executeMove(Square.c5, Square.d6);
        scorer.setGame(game);
        scorer.beforeSort(0);

        Move otherMove = game.getMove(Square.a8, Square.a7);

        assertEquals(7, scorer.score(otherMove));
    }

    @Test
    public void testDoesNotAddBonusAfterPreviousQuietMove() {
        RecaptureScorer scorer = createScorer();
        Game game = Game.from(FEN.START_POSITION);

        game.executeMove(Square.e2, Square.e4);
        scorer.setGame(game);
        scorer.beforeSort(0);

        Move move = game.getMove(Square.e7, Square.e5);

        assertEquals(7, scorer.score(move));
    }

    @Test
    public void testDelegatesWhenThereIsNoPreviousMove() {
        RecaptureScorer scorer = createScorer();
        Game game = Game.from(FEN.START_POSITION);

        scorer.setGame(game);
        scorer.beforeSort(0);

        Move move = game.getMove(Square.e2, Square.e4);

        assertEquals(7, scorer.score(move));
    }

    private RecaptureScorer createScorer() {
        RecaptureScorer scorer = new RecaptureScorer();
        scorer.setNext(move -> 7);
        return scorer;
    }
}