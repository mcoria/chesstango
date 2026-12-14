package net.chesstango.search.sorters.scores;

import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.gardel.fen.FEN;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mauricio Coria
 */
public class DefaultScorerTest {
    private Comparator<Move> defaultComparator;
    //private DefaultScorer defaultScorer;


    @BeforeEach
    public void setUp() {
        //defaultScorer = new DefaultScorer();
        defaultComparator = DefaultScorer.createComparator();
    }

    @Test
    public void test01() {
        executeTest(FEN.START_POSITION_STRING, "[a2a3, a2a4, b2b3, b2b4, c2c3, c2c4, d2d3, d2d4, e2e3, e2e4, f2f3, f2f4, g2g3, g2g4, h2h3, h2h4, b1a3, b1c3, g1f3, g1h3]");
        executeTest("rnbqkbnr/pppp1ppp/8/4p3/3P4/8/PPP1PPPP/RNBQKBNR w - - 0 1", "[e1d2, a2a3, a2a4, b2b3, b2b4, c2c3, c2c4, e2e3, e2e4, f2f3, f2f4, g2g3, g2g4, h2h3, h2h4, d4d5, c1d2, c1e3, c1f4, c1g5, c1h6, b1d2, b1a3, b1c3, g1f3, g1h3, d1d2, d1d3, d4e5]");
        executeTest("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2, e4e5, e4d5]");
        executeTest("4k3/8/8/8/3r4/8/8/3RK3 w - - 0 1", "[e1f1, e1e2, e1f2, d1a1, d1b1, d1c1, d1d2, d1d3, d1d4]");
        executeTest("4k3/8/8/8/2b5/8/8/4KB2 b - - 0 1", "[e8d8, e8f8, e8d7, e8e7, e8f7, c4g8, c4f7, c4a6, c4e6, c4b5, c4d5, c4b3, c4d3, c4a2, c4e2, c4f1]");
        executeTest("4k3/8/8/8/8/2n5/8/2R1K3 w - - 0 1", "[e1f1, e1d2, e1f2, c1a1, c1b1, c1d1, c1c2, c1c3]");
        executeTest("r3k3/8/8/8/8/8/8/R3K3 w - - 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2, a1b1, a1c1, a1d1, a1a2, a1a3, a1a4, a1a5, a1a6, a1a7, a1a8]");
        executeTest("r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w - - 2 3", "[e1e2, a2a3, a2a4, b2b3, b2b4, c2c3, c2c4, d2d3, d2d4, g2g3, g2g4, h2h3, h2h4, h1g1, f1e2, f1d3, f1c4, f1b5, f1a6, b1a3, b1c3, f3g1, f3d4, f3h4, f3g5, d1e2, f3e5]");
        executeTest("4k3/8/8/8/3p4/2P5/8/4K3 b - - 0 1", "[e8d8, e8f8, e8d7, e8e7, e8f7, d4d3, d4c3]");
        executeTest("3qk3/8/8/8/8/8/3Q4/3K4 w - - 0 1", "[d1c1, d1e1, d1c2, d1e2, d2d3, d2d4, d2d5, d2d6, d2d7, d2d8]");
        executeTest("4k3/8/8/5n2/4B3/8/8/4K3 w - - 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2, e4b1, e4h1, e4c2, e4g2, e4d3, e4f3, e4d5, e4c6, e4b7, e4a8, e4f5]");

        executeTest("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1", "[e1c1, e1d1, e1f1, e1g1, a2a3, a2a4, b2b3, g2g3, g2g4, d5d6, a1b1, a1c1, a1d1, h1f1, h1g1, d2c1, d2e3, d2f4, d2g5, d2h6, e2d1, e2f1, e2d3, e2c4, e2b5, c3b1, c3d1, c3a4, c3b5, e5d3, e5c4, e5g4, e5c6, f3d3, f3e3, f3g3, f3f4, f3g4, f3f5, f3h5, f3h3, e5g6, e5d7, e5f7, g2h3, d5e6, f3f6, e2a6]");
        executeTest("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1", "[a5a4, a5a6, e2e3, e2e4, g2g3, g2g4, b4b1, b4b2, b4b3, b4a4, b4c4, b4d4, b4e4, b4f4]");
        executeTest("1n2k3/P7/8/8/8/8/8/4K3 w - - 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2, a7a8n, a7b8n, a7a8b, a7b8b, a7a8r, a7b8r, a7a8q, a7b8q]");
        executeTest("4k3/8/8/8/8/8/p7/1N2K3 b - - 0 1", "[e8d8, e8f8, e8d7, e8e7, e8f7, a2a1n, a2b1n, a2a1b, a2b1b, a2a1r, a2b1r, a2a1q, a2b1q]");
        executeTest("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2, e5e6, e5d6]");
        executeTest("4k3/8/8/8/3Pp3/8/8/4K3 b - d3 0 1", "[e8d8, e8f8, e8d7, e8e7, e8f7, e4e3, e4d3]");
        executeTest("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", "[e1c1, e1d1, e1f1, e1g1, e1d2, e1e2, e1f2, a1b1, a1c1, a1d1, a1a2, a1a3, a1a4, a1a5, a1a6, a1a7, h1f1, h1g1, h1h2, h1h3, h1h4, h1h5, h1h6, h1h7, a1a8, h1h8]");
        executeTest("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1", "[e8c8, e8d8, e8f8, e8g8, e8d7, e8e7, e8f7, a8b8, a8c8, a8d8, a8a7, a8a6, a8a5, a8a4, a8a3, a8a2, h8f8, h8g8, h8h7, h8h6, h8h5, h8h4, h8h3, h8h2, a8a1, h8h1]");
        executeTest("r3k2r/1P6/8/8/8/8/8/R3K2R w KQkq - 0 1", "[e1c1, e1d1, e1f1, e1g1, e1d2, e1e2, e1f2, a1b1, a1c1, a1d1, a1a2, a1a3, a1a4, a1a5, a1a6, a1a7, h1f1, h1g1, h1h2, h1h3, h1h4, h1h5, h1h6, h1h7, a1a8, h1h8, b7b8n, b7a8n, b7b8b, b7a8b, b7b8r, b7a8r, b7b8q, b7a8q]");
        executeTest("4k3/P7/8/2pP4/8/8/8/4K3 w - c6 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2, d5d6, d5c6, a7a8n, a7a8b, a7a8r, a7a8q]");
        executeTest("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1", "[a2a3, a2a4, b2b3, b2b4, c2c3, c2c4, d2d3, d2d4, e2e3, e2e4, f2f3, f2f4, g2g3, g2g4, h2h3, h2h4, b1a3, b1c3, g1f3, g1h3]");
        executeTest("r3k2r/8/8/8/8/2K5/6p1/5R1N b kq - 0 1", "[e8c8, e8d8, e8d7, e8e7, a8b8, a8c8, a8d8, a8a7, a8a6, a8a5, a8a4, a8a3, a8a2, a8a1, h8f8, h8g8, h8h7, h8h6, h8h5, h8h4, h8h3, h8h2, h8h1, g2g1n, g2h1n, g2f1n, g2g1b, g2h1b, g2f1b, g2g1r, g2h1r, g2f1r, g2g1q, g2h1q, g2f1q]");
        executeTest("4k3/8/8/8/8/8/4r3/4K3 w - - 0 1", "[e1d1, e1f1, e1e2]");
        executeTest("r2q1rk1/pp2bppp/2n1pn2/2pp4/3P1B2/2PBPN2/PP3PPP/RN1Q1RK1 w - - 0 9", "[g1h1, a2a3, a2a4, b2b3, b2b4, g2g3, g2g4, h2h3, h2h4, c3c4, e3e4, f1e1, d3c2, d3e2, d3c4, d3e4, d3b5, d3f5, d3a6, d3g6, f4g3, f4e5, f4g5, f4d6, f4h6, f4c7, f4b8, b1d2, b1a3, f3e1, f3d2, f3h4, f3e5, f3g5, d1c1, d1e1, d1c2, d1d2, d1e2, d1b3, d1a4, d3h7, d4c5]");
        executeTest("1r2k3/P7/8/8/8/8/p7/1R2K3 w - - 0 1", "[e1d1, e1f1, e1d2, e1e2, e1f2, b1a1, b1c1, b1d1, b1b2, b1b3, b1b4, b1b5, b1b6, b1b7, b1b8, a7a8n, a7b8n, a7a8b, a7b8b, a7a8r, a7b8r, a7a8q, a7b8q]");
        executeTest("8/8/8/KPp4r/8/8/8/4k3 w - c6 0 1", "[a5a4, a5a6, a5b6, b5b6]");
        executeTest("4k3/8/8/8/8/8/5r2/R3K2R w KQ - 0 1", "[e1c1, e1d1, a1b1, a1c1, a1d1, a1a2, a1a3, a1a4, a1a5, a1a6, a1a7, a1a8, h1f1, h1g1, h1h2, h1h3, h1h4, h1h5, h1h6, h1h7, h1h8, e1f2]");
        executeTest("rnbqkbnr/1P6/8/8/8/8/8/4K3 w - - 0 1", "[e1f1, e1e2, e1f2, b7c8n, b7a8n, b7c8b, b7a8b, b7c8r, b7a8r, b7c8q, b7a8q]");
        executeTest("r3k2r/1p6/8/8/pP6/8/p7/RN2K2R b KQkq b3 0 1", "[e8c8, e8d8, e8f8, e8g8, e8d7, e8e7, e8f7, b7b6, b7b5, a4a3, a8b8, a8c8, a8d8, a8a7, a8a6, a8a5, h8f8, h8g8, h8h7, h8h6, h8h5, h8h4, h8h3, h8h2, a4b3, h8h1, a2b1n, a2b1b, a2b1r, a2b1q]");
        executeTest("r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2N2N2/PPPP1PPP/R1BQK2R w KQkq - 6 5", "[e1f1, e1g1, e1e2, a2a3, a2a4, b2b3, b2b4, d2d3, d2d4, g2g3, g2g4, h2h3, h2h4, a1b1, h1f1, h1g1, c4f1, c4e2, c4b3, c4d3, c4b5, c4d5, c4a6, c4e6, c3b1, c3e2, c3a4, c3b5, c3d5, f3g1, f3d4, f3h4, f3g5, d1e2, c4f7, f3e5]");
    }


    void executeTest(String fen, String movesExpectedStr) {
        Game game = Game.from(FEN.from(fen));


        List<Move> movesActual = new ArrayList<>();
        game.getPossibleMoves()
                .forEach(movesActual::add);
        movesActual.sort(defaultComparator);
        String movesActualStr = movesActual
                .stream()
                .map(Move::coordinateEncoding)
                .toList()
                .toString();

        //System.out.println(movesActualStr);

        assertEquals(movesExpectedStr, movesActualStr);
    }
}
