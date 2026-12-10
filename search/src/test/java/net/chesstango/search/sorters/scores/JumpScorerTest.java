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
public class JumpScorerTest {

    private DefaultComparator defaultComparator;
    private JumpScorer jumpScorer;

    @BeforeEach
    public void setUp() {
        defaultComparator = new DefaultComparator();
        jumpScorer = new JumpScorer();
    }

    @Test
    public void tests() {
        executeTest(FEN.START_POSITION_STRING);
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
            if (jumpScorer.score(m1) > jumpScorer.score(m2)) {
                return 1;
            } else if (jumpScorer.score(m1) < jumpScorer.score(m2)) {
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
