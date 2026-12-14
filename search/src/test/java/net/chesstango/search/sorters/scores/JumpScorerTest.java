package net.chesstango.search.sorters.scores;

import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.gardel.fen.FEN;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mauricio Coria
 */
public class JumpScorerTest {

    private JumpScorer jumpScorer;

    @BeforeEach
    public void setUp() {
        jumpScorer = new JumpScorer();
    }

    @Test
    public void tests() {
        // no promotion, no captures, no en passant, WITHOUT castling
        executeTest(FEN.START_POSITION_STRING, "[a2a3, a2a4, b2b3, b2b4, c2c3, c2c4, d2d3, d2d4, e2e3, e2e4, f2f3, f2f4, g2g3, g2g4, h2h3, h2h4, b1a3, b1c3, g1f3, g1h3]");
        executeTest("4k3/8/8/8/8/8/8/4K3 w - - 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2]");
        executeTest("4k3/8/8/8/8/8/4P3/4K3 w - - 0 1", "[e1d1, e1f1, e1d2, e1f2, e2e3, e2e4]");
        executeTest("4k3/4p3/8/8/8/8/8/4K3 b - - 0 1", "[e8d8, e8f8, e8d7, e8f7, e7e6, e7e5]");
        executeTest("r3k3/8/8/8/8/8/8/4K2R w - - 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2, h1f1, h1g1, h1h2, h1h3, h1h4, h1h5, h1h6, h1h7, h1h8]");
        executeTest("4k3/8/8/8/8/8/8/1N2K3 w - - 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2, b1d2, b1a3, b1c3]");
        executeTest("4k3/8/8/8/8/8/PPPPPPPP/4K3 w - - 0 1", "[e1d1, e1f1, a2a3, a2a4, b2b3, b2b4, c2c3, c2c4, d2d3, d2d4, e2e3, e2e4, f2f3, f2f4, g2g3, g2g4, h2h3, h2h4]");
        executeTest("4k3/8/8/8/8/8/8/2B1K3 w - - 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2, c1b2, c1d2, c1a3, c1e3, c1f4, c1g5, c1h6]");
        executeTest("4k3/pppppppp/8/8/8/8/8/4K3 b - - 0 1", "[e8d8, e8f8, a7a6, a7a5, b7b6, b7b5, c7c6, c7c5, d7d6, d7d5, e7e6, e7e5, f7f6, f7f5, g7g6, g7g5, h7h6, h7h5]");
        executeTest("4k3/8/8/p7/P7/8/8/4K3 w - - 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2]");

        // no promotion, no captures, no en passant, WITH castling
        executeTest("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1", "[e1c1, e1d1, e1f1, e1g1, e1d2, e1e2, e1f2, a1b1, a1c1, a1d1, a1a2, a1a3, a1a4, a1a5, a1a6, a1a7, a1a8, h1f1, h1g1, h1h2, h1h3, h1h4, h1h5, h1h6, h1h7, h1h8]");
        executeTest("r3k2r/8/8/8/8/8/8/4K3 b kq - 0 1", "[e8c8, e8d8, e8f8, e8g8, e8d7, e8e7, e8f7, a8b8, a8c8, a8d8, a8a7, a8a6, a8a5, a8a4, a8a3, a8a2, a8a1, h8f8, h8g8, h8h7, h8h6, h8h5, h8h4, h8h3, h8h2, h8h1]");
        executeTest("r3k2r/p6p/8/8/8/8/P6P/R3K2R w KQkq - 0 1", "[e1c1, e1d1, e1f1, e1g1, e1d2, e1e2, e1f2, a2a3, a2a4, h2h3, h2h4, a1b1, a1c1, a1d1, h1f1, h1g1]");
        executeTest("r3k2r/p6p/8/8/8/8/P6P/R3K2R b KQkq - 0 1", "[e8c8, e8d8, e8f8, e8g8, e8d7, e8e7, e8f7, a7a6, a7a5, h7h6, h7h5, a8b8, a8c8, a8d8, h8f8, h8g8]");
        executeTest("4k3/8/8/8/8/8/PPPPPPPP/R3K2R w KQ - 0 1", "[e1c1, e1d1, e1f1, e1g1, a2a3, a2a4, b2b3, b2b4, c2c3, c2c4, d2d3, d2d4, e2e3, e2e4, f2f3, f2f4, g2g3, g2g4, h2h3, h2h4, a1b1, a1c1, a1d1, h1f1, h1g1]");
    }

    void executeTest(String fen, String movesExpectedStr) {
        Game game = Game.from(FEN.from(fen));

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

        String movesActualStr = movesActual
                .stream()
                .map(Move::coordinateEncoding)
                .toList()
                .toString();


        assertEquals(movesExpectedStr, movesActualStr);
    }
}
