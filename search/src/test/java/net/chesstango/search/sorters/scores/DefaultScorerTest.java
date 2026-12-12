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
    public void test01() {
        executeTest(FEN.START_POSITION_STRING);
        executeTest("rnbqkbnr/pppp1ppp/8/4p3/3P4/8/PPP1PPPP/RNBQKBNR w - - 0 1");
        executeTest("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1");
        executeTest("4k3/8/8/8/3r4/8/8/3RK3 w - - 0 1");
        executeTest("4k3/8/8/8/2b5/8/8/4KB2 b - - 0 1");
        executeTest("4k3/8/8/8/8/2n5/8/2R1K3 w - - 0 1");
        executeTest("r3k3/8/8/8/8/8/8/R3K3 w - - 0 1");
        executeTest("r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w - - 2 3");
        executeTest("4k3/8/8/8/3p4/2P5/8/4K3 b - - 0 1");
        executeTest("3qk3/8/8/8/8/8/3Q4/3K4 w - - 0 1");
        executeTest("4k3/8/8/5n2/4B3/8/8/4K3 w - - 0 1");

        executeTest("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1");
        executeTest("8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1");
        executeTest("1n2k3/P7/8/8/8/8/8/4K3 w - - 0 1");
        executeTest("4k3/8/8/8/8/8/p7/1N2K3 b - - 0 1");
        executeTest("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1");
        executeTest("4k3/8/8/8/3Pp3/8/8/4K3 b - d3 0 1");
        executeTest("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1");
        executeTest("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1");
        executeTest("r3k2r/1P6/8/8/8/8/8/R3K2R w KQkq - 0 1");
        executeTest("4k3/P7/8/2pP4/8/8/8/4K3 w - c6 0 1");
        executeTest("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1");
        executeTest("r3k2r/8/8/8/8/2K5/6p1/5R1N b kq - 0 1");
        executeTest("4k3/8/8/8/8/8/4r3/4K3 w - - 0 1");
        executeTest("r2q1rk1/pp2bppp/2n1pn2/2pp4/3P1B2/2PBPN2/PP3PPP/RN1Q1RK1 w - - 0 9");
        executeTest("1r2k3/P7/8/8/8/8/p7/1R2K3 w - - 0 1");
        executeTest("8/8/8/KPp4r/8/8/8/4k3 w - c6 0 1");
        executeTest("4k3/8/8/8/8/8/5r2/R3K2R w KQ - 0 1");
        executeTest("rnbqkbnr/1P6/8/8/8/8/8/4K3 w - - 0 1");
        executeTest("r3k2r/1p6/8/8/pP6/8/p7/RN2K2R b KQkq b3 0 1");
    }

    @Test
    public void test02() {
        executeTest("r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2N2N2/PPPP1PPP/R1BQK2R w KQkq - 6 5", List.of("e1f1","e1g1","e1e2","a2a3","a2a4","b2b3","b2b4","d2d3","d2d4","g2g3","g2g4","h2h3","h2h4","a1b1","h1f1","h1g1","c4f1","c4e2","c4b3","c4d3","c4b5","c4d5","c4a6","c4e6","c3b1","c3e2","c3a4","c3b5","c3d5","f3g1","f3d4","f3h4","f3g5","d1e2","c4f7","f3e5"));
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

        executeTest(fen, movesExpectedStr);
    }


    void executeTest(String fen, List<String> movesExpectedStr) {
        Game game = Game.from(FEN.from(fen));


        List<Move> movesActual = new ArrayList<>();
        game.getPossibleMoves()
                .forEach(movesActual::add);
        movesActual.sort((m1, m2) -> {
            long m1Score = defaultScorer.score(m1);
            long m2Score = defaultScorer.score(m2);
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
