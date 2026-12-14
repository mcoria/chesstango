
package net.chesstango.search.alphabeta;

import net.chesstango.board.Game;
import net.chesstango.board.Piece;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.evaluation.evaluators.EvaluatorByMaterial;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.evaluation.Evaluator;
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
public class MateIn3Test {

    protected Search search;

    @BeforeEach
    public void setup() {
        this.search =  AlphaBetaBuilder
                .createDefaultBuilderInstance()
                .withGameEvaluator(new EvaluatorByMaterial())
                .build();

        this.search.accept(new SetMaxDepthVisitor(5));
    }

    @Test //Roberto Grau vs. Edgar Colle
    public void test1() {
        Game game = Game.from(FEN.from("1k5r/pP3ppp/3p2b1/1BN1n3/1Q2P3/P1B5/KP3P1P/7q w - - 1 0"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.KNIGHT_WHITE, smartMove.getFrom().piece());
        assertEquals(Square.c5, smartMove.getFrom().square());
        assertEquals(Square.a6, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

    @Test //Johannes Zukertort vs. William Norwood Potter
    public void test2() {
        Game game = Game.from(FEN.from("3r4/pR2N3/2pkb3/5p2/8/2B5/qP3PPP/4R1K1 w - - 1 0"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.BISHOP_WHITE, smartMove.getFrom().piece());
        assertEquals(Square.c3, smartMove.getFrom().square());
        assertEquals(Square.e5, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

    @Test //Ossip Bernstein vs. Alexander Kotov
    public void test3() {
        Game game = Game.from(FEN.from("R6R/1r3pp1/4p1kp/3pP3/1r2qPP1/7P/1P1Q3K/8 w - - 1 0"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.PAWN_WHITE, smartMove.getFrom().piece());
        assertEquals(Square.f4, smartMove.getFrom().square());
        assertEquals(Square.f5, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

    @Test //Paul Vaitonis vs. Reuben Fine
    public void test4() {
        Game game = Game.from(FEN.from("4r1k1/5bpp/2p5/3pr3/8/1B3pPq/PPR2P2/2R2QK1 b - - 0 1"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.ROOK_BLACK, smartMove.getFrom().piece());
        assertEquals(Square.e5, smartMove.getFrom().square());
        assertEquals(Square.e1, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

    @Test //Géza Maróczy vs. Heinrich Wolf
    public void test5() {
        Game game = Game.from(FEN.from("2r5/2p2k1p/pqp1RB2/2r5/PbQ2N2/1P3PP1/2P3P1/4R2K w - - 1 0"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.ROOK_WHITE, smartMove.getFrom().piece());
        assertEquals(Square.e6, smartMove.getFrom().square());
        assertEquals(Square.e7, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

    @Test //William Evans vs. Alexander MacDonnell
    public void test6() {
        Game game = Game.from(FEN.from("r3k2r/ppp2Npp/1b5n/4p2b/2B1P2q/BQP2P2/P5PP/RN5K w kq - 1 0"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.BISHOP_WHITE, smartMove.getFrom().piece());
        assertEquals(Square.c4, smartMove.getFrom().square());
        assertEquals(Square.b5, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

    @Test //Max Walter vs. Emanuel Lasker
    public void test7() {
        Game game = Game.from(FEN.from("4r1k1/3n1ppp/4r3/3n3q/Q2P4/5P2/PP2BP1P/R1B1R1K1 b - - 0 1"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.ROOK_BLACK, smartMove.getFrom().piece());
        assertEquals(Square.e6, smartMove.getFrom().square());
        assertEquals(Square.g6, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }
}
