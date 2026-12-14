
package net.chesstango.search.alphabeta;

import net.chesstango.board.Game;
import net.chesstango.board.Piece;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.evaluation.Evaluator;
import net.chesstango.evaluation.evaluators.EvaluatorByMaterial;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.search.Search;
import net.chesstango.search.SearchResult;
import net.chesstango.search.builders.AlphaBetaBuilder;
import net.chesstango.search.visitors.SetMaxDepthVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


/**
 * @author Mauricio Coria
 */
public class MateIn4Test {

    protected Search search;

    @BeforeEach
    public void setup() {
        this.search = AlphaBetaBuilder
                .createDefaultBuilderInstance()
                .withGameEvaluator(new EvaluatorByMaterial())
                .build();

        this.search.accept(new SetMaxDepthVisitor(7));
    }

    @Test //Viktor Korchnoi vs. Peterson
    public void test1() {
        Game game = Game.from(FEN.from("r2r1n2/pp2bk2/2p1p2p/3q4/3PN1QP/2P3R1/P4PP1/5RK1 w - - 0 1"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.QUEEN_WHITE, smartMove.getFrom().piece());
        assertEquals(Square.g4, smartMove.getFrom().square());
        assertEquals(Square.g7, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }


    @Test //Paul Keres vs. Arturo Pomar Salamanca
    public void test2() {
        Game game = Game.from(FEN.from("7R/r1p1q1pp/3k4/1p1n1Q2/3N4/8/1PP2PPP/2B3K1 w - - 1 0"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.ROOK_WHITE, smartMove.getFrom().piece());
        assertEquals(Square.h8, smartMove.getFrom().square());
        assertEquals(Square.d8, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

    @Test //Alexander Meek vs. Paul Morphy
    public void test3() {
        Game game = Game.from(FEN.from("Q7/p1p1q1pk/3p2rp/4n3/3bP3/7b/PP3PPK/R1B2R2 b - - 0 1"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.BISHOP_BLACK, smartMove.getFrom().piece());
        assertEquals(Square.h3, smartMove.getFrom().square());
        assertEquals(Square.g2, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

    @Test
    public void test8() {
        Game game = Game.from(FEN.from("1k1r3r/pp6/2P1bp2/2R1p3/Q3Pnp1/P2q4/1BR3B1/6K1 b - - 0 1"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.KNIGHT_BLACK, smartMove.getFrom().piece());
        assertEquals(Square.f4, smartMove.getFrom().square());
        assertEquals(Square.h3, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

}
