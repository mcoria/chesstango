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
        // no promotion, no captures, no en passant, WITHOUT castling
        executeTest(FEN.START_POSITION_STRING);
        executeTest("4k3/8/8/8/8/8/8/4K3 w - - 0 1");
        executeTest("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1");
        executeTest("4k3/4p3/8/8/8/8/8/4K3 b - - 0 1");
        executeTest("r3k3/8/8/8/8/8/8/4K2R w - - 0 1");
        executeTest("4k3/8/8/8/8/8/8/1N2K3 w - - 0 1");
        executeTest("4k3/8/8/8/8/8/PPPPPPPP/4K3 w - - 0 1");
        executeTest("4k3/8/8/8/8/8/8/2B1K3 w - - 0 1");
        executeTest("4k3/pppppppp/8/8/8/8/8/4K3 b - - 0 1");
        executeTest("4k3/8/8/p7/P7/8/8/4K3 w - - 0 1");

        // no promotion, no captures, no en passant, WITH castling
        executeTest("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        executeTest("r3k2r/8/8/8/8/8/8/4K3 b kq - 0 1");
        executeTest("r3k2r/p6p/8/8/8/8/P6P/R3K2R w KQkq - 0 1");
        executeTest("r3k2r/p6p/8/8/8/8/P6P/R3K2R b KQkq - 0 1");
        executeTest("4k3/8/8/8/8/8/PPPPPPPP/R3K2R w KQ - 0 1");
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
            long m1Score = jumpScorer.score(m1);
            long m2Score = jumpScorer.score(m2);
            if (m1Score > m2Score) {
                return 1;
            } else if (m1Score < m2Score) {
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
