package net.chesstango.search.alphabeta;

import net.chesstango.board.Game;
import net.chesstango.board.Piece;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.evaluation.evaluators.EvaluatorByMaterial;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.evaluation.Evaluator;
import net.chesstango.search.PVMove;
import net.chesstango.search.Search;
import net.chesstango.search.SearchResult;
import net.chesstango.search.builders.AlphaBetaBuilder;
import net.chesstango.search.visitors.SetMaxDepthVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mauricio Coria
 */
public class MateIn1Test {

    protected Search search;

    @BeforeEach
    public void setup() {
        this.search = AlphaBetaBuilder
                .createDefaultBuilderInstance()
                .withGameEvaluator(new EvaluatorByMaterial())
                .build();

        this.search.accept(new SetMaxDepthVisitor(1));
    }

    @Test
    public void testQueenWhiteCheckMate() {
        // Jaque Mate en movimiento de QUEEN_WHITE
        Game game = Game.from(FEN.from("rnbqkbnr/2pppppp/8/pp4N1/8/4PQ2/PPPP1PPP/RNB1KB1R w KQkq - 0 5"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.QUEEN_WHITE, smartMove.getFrom().piece());
        assertEquals(Square.f3, smartMove.getFrom().square());
        assertEquals(Square.f7, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

    @Test
    public void testQueenBlackCheckMate() {
        // Jaque Mate en movimiento de QUEEN_BLACK
        Game game = Game.from(FEN.from("rnb1kb1r/pppp1ppp/4pq2/PN6/1P4n1/8/2PPPPPP/R1BQKBNR b KQkq - 0 7"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.QUEEN_BLACK, smartMove.getFrom().piece());
        assertEquals(Square.f6, smartMove.getFrom().square());
        assertEquals(Square.f2, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }

    @Test
    public void testKingTrapped() {
        // Jaque Mate en movimiento de QUEEN_WHITE	(rey esta solo y atrapado por torre blanca)
        Game game = Game.from(FEN.from("1k6/6R1/7Q/8/2KP3P/5P2/4P1P1/1N3BNR w - - 0 40"));

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.QUEEN_WHITE, smartMove.getFrom().piece());
        assertEquals(Square.h6, smartMove.getFrom().square());
        assertEquals(Square.h8, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());
    }


    @Test
    public void testFoolsMateTest() {
        // Fool's mate
        Game game = Game.from(FEN.from("rnbqkbnr/pppp1ppp/4p3/8/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq - 0 2"));
        long hash = game.getPosition().getZobristHash();

        SearchResult searchResult = search.startSearch(game);

        Move smartMove = searchResult.getBestMove();

        assertEquals(Piece.QUEEN_BLACK, smartMove.getFrom().piece());
        assertEquals(Square.d8, smartMove.getFrom().square());
        assertEquals(Square.h4, smartMove.getTo().square());

        assertEquals(Evaluator.WON, searchResult.getBestEvaluation());

        List<PVMove> pvMoves = searchResult.getPrincipalVariation().pvMoves();
        assertEquals(1, pvMoves.size());

        PVMove firstPV = pvMoves.getFirst();
        assertEquals(hash, firstPV.hash());
        assertEquals(smartMove, firstPV.move());
    }

}
