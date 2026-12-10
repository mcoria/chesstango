package net.chesstango.search.sorters.scores;

import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.search.sorters.comparators.DefaultComparator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mauricio Coria
 */
public class DefaultScorerTest {

    private DefaultComparator defaultComparator;
    private DefaultScorer defaultScorer;

    @BeforeEach
    public void setUp() {
        defaultComparator = new DefaultComparator();
        defaultScorer = new DefaultScorer();
    }

    @Test
    public void tests() {
        executeTest(FEN.START_POSITION_STRING);
        executeTest("rnbqkbnr/pppp1ppp/8/4p3/3P4/8/PPP1PPPP/RNBQKBNR w - - 0 1");
    }

    void executeTest(String fen) {
        Game game = Game.from(FEN.from(fen));

        List<Move> movesExpected = new ArrayList<>();
        game.getPossibleMoves()
                .forEach(movesExpected::add);
        movesExpected.sort(defaultComparator);
        List<String> movesExpectedStr = movesExpected
                .stream()
                .map(Move::coordinateEncoding)
                .toList();


        List<Move> movesActual = new ArrayList<>();
        game.getPossibleMoves()
                .forEach(movesActual::add);
        movesActual.sort((m1, m2) -> {
            if (defaultScorer.score(m1) > defaultScorer.score(m2)) {
                return 1;
            } else if (defaultScorer.score(m1) < defaultScorer.score(m2)) {
                return -1;
            }
            return 0;
        });
        List<String> movesActualStr = movesActual
                .stream()
                .map(Move::coordinateEncoding)
                .toList();


        assertEquals(movesExpectedStr, movesActualStr);
    }
}
