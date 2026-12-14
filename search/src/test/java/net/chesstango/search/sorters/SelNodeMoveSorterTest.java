package net.chesstango.search.sorters;

import net.chesstango.board.Game;
import net.chesstango.board.Piece;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.MovePromotion;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.search.Visitor;
import net.chesstango.search.sorters.scores.DefaultScorer;
import net.chesstango.search.sorters.scores.MoveScorer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * @author Mauricio Coria
 */
public class SelNodeMoveSorterTest {

    @Test
    void testGetOrderedMovesWithoutScorersPreservesMoveOrder() {
        Game game = Game.from(FEN.START_POSITION);
        SelNodeMoveSorter sorter = new SelNodeMoveSorter();
        sorter.setGame(game);

        List<Move> expectedMoves = new ArrayList<>();
        for (Move move : game.getPossibleMoves()) {
            expectedMoves.add(move);
        }

        List<Move> orderedMoves = new ArrayList<>();
        sorter.getOrderedMoves(0).forEach(orderedMoves::add);

        assertEquals(0, sorter.getScoreDimensions());
        assertEquals(expectedMoves, orderedMoves);
    }

    @Test
    void testFiltersScoresAndTriggersSortListeners() {
        Game game = Game.from(FEN.START_POSITION);
        SelNodeMoveSorter sorter = new SelNodeMoveSorter(move -> move.getFrom().square() == Square.e2);
        sorter.setGame(game);

        List<String> events = new ArrayList<>();
        sorter.add(new SortListener() {
            @Override
            public void beforeSort(int currentPly) {
                events.add("before:" + currentPly);
            }

            @Override
            public void afterSort() {
                events.add("after");
            }
        });
        Move e2e4 = game.getMove(Square.e2, Square.e4);
        sorter.add((MoveScorer) move -> {
            events.add("score:" + move.coordinateEncoding());
            return move.getTo().square() == Square.e4 ? 1 : 0;
        });

        List<Move> orderedMoves = new ArrayList<>();
        sorter.getOrderedMoves(3).forEach(orderedMoves::add);

        assertEquals(List.of(e2e4, game.getMove(Square.e2, Square.e3)), orderedMoves);
        assertEquals(1, sorter.getScoreDimensions());
        assertEquals(List.of("before:3", "score:e2e3", "score:e2e4", "after"), events);
    }

    @Test
    void testFilterCanRejectAllMoves() {
        SelNodeMoveSorter sorter = new SelNodeMoveSorter(_ -> false);
        sorter.setGame(Game.from(FEN.START_POSITION));

        var orderedMoves = sorter.getOrderedMoves(0).iterator();

        assertFalse(orderedMoves.hasNext());
    }

    @Test
    void testAccept() {
        SelNodeMoveSorter sorter = new SelNodeMoveSorter();
        Visitor visitor = mock(Visitor.class);

        sorter.accept(visitor);

        verify(visitor).visit(sorter);
    }

    /**
     * Hay dos opciones para capturar la reina negra, desde un peon blanco o desde un caballo blanco
     * Debemos comenzar con la pieza de menor valor, es decir, desde el peon
     */
    @Test
    public void testCapture01() {
        SelNodeMoveSorter sorter = new SelNodeMoveSorter();
        sorter.add(new DefaultScorer());

        Move move = null;

        Game game = Game.from(FEN.from("rnb1kbnr/pppp1ppp/4p3/5q2/4P2N/8/PPPP1PPP/RNBQKB1R w KQkq - 4 4"));

        sorter.setGame(game);

        Iterable<Move> movesSorted = sorter.getOrderedMoves(0);

        Iterator<Move> movesSortedIt = movesSorted.iterator();

        move = movesSortedIt.next();
        assertEquals(Piece.PAWN_WHITE, move.getFrom().piece());
        assertEquals(Square.e4, move.getFrom().square());
        assertEquals(Square.f5, move.getTo().square());

        move = movesSortedIt.next();
        assertEquals(Piece.KNIGHT_WHITE, move.getFrom().piece());
        assertEquals(Square.h4, move.getFrom().square());
        assertEquals(Square.f5, move.getTo().square());
    }

    @Test
    public void testCapture01Mirror() {
        SelNodeMoveSorter sorter = new SelNodeMoveSorter();
        sorter.add(new DefaultScorer());

        Move move = null;

        Game game = Game.from(FEN.from("rnbqkb1r/pppp1ppp/8/4p2n/5Q2/4P3/PPPP1PPP/RNB1KBNR b KQkq - 4 1"));

        sorter.setGame(game);

        Iterable<Move> movesSorted = sorter.getOrderedMoves(0);

        Iterator<Move> movesSortedIt = movesSorted.iterator();

        move = movesSortedIt.next();
        assertEquals(Piece.PAWN_BLACK, move.getFrom().piece());
        assertEquals(Square.e5, move.getFrom().square());
        assertEquals(Square.f4, move.getTo().square());

        move = movesSortedIt.next();
        assertEquals(Piece.KNIGHT_BLACK, move.getFrom().piece());
        assertEquals(Square.h5, move.getFrom().square());
        assertEquals(Square.f4, move.getTo().square());
    }


    /**
     * EL peon blanco puede capturar Reina o Torre negra
     * El caballo blanco puede capturar Reina o Alfil negro
     */

    @Test
    public void testCapture02() {
        SelNodeMoveSorter sorter = new SelNodeMoveSorter();
        sorter.add(new DefaultScorer());

        Move move = null;

        Game game = Game.from(FEN.from("1nb1k1nr/pppp1ppp/4p1b1/3r1q2/4P2N/8/PPPP1PPP/RNBQKB1R w KQk - 4 1"));

        sorter.setGame(game);

        Iterable<Move> movesSorted = sorter.getOrderedMoves(0);

        Iterator<Move> movesSortedIt = movesSorted.iterator();

        move = movesSortedIt.next();
        assertEquals(Piece.PAWN_WHITE, move.getFrom().piece());
        assertEquals(Square.e4, move.getFrom().square());
        assertEquals(Square.f5, move.getTo().square());

        move = movesSortedIt.next();
        assertEquals(Piece.KNIGHT_WHITE, move.getFrom().piece());
        assertEquals(Square.h4, move.getFrom().square());
        assertEquals(Square.f5, move.getTo().square());

        move = movesSortedIt.next();
        assertEquals(Piece.PAWN_WHITE, move.getFrom().piece());
        assertEquals(Square.e4, move.getFrom().square());
        assertEquals(Square.d5, move.getTo().square());

        move = movesSortedIt.next();
        assertEquals(Piece.KNIGHT_WHITE, move.getFrom().piece());
        assertEquals(Square.h4, move.getFrom().square());
        assertEquals(Square.g6, move.getTo().square());
    }

    @Test
    public void testCapture02Mirror() {
        SelNodeMoveSorter sorter = new SelNodeMoveSorter();
        sorter.add(new DefaultScorer());
        Move move = null;

        Game game = Game.from(FEN.from("rnbqkb1r/pppp1ppp/8/4p2n/3R1Q2/4P1B1/PPPP1PPP/1NB1K1NR b Kkq - 4 1"));

        sorter.setGame(game);

        Iterable<Move> movesSorted = sorter.getOrderedMoves(0);

        Iterator<Move> movesSortedIt = movesSorted.iterator();

        move = movesSortedIt.next();
        assertEquals(Piece.PAWN_BLACK, move.getFrom().piece());
        assertEquals(Square.e5, move.getFrom().square());
        assertEquals(Square.f4, move.getTo().square());

        move = movesSortedIt.next();
        assertEquals(Piece.KNIGHT_BLACK, move.getFrom().piece());
        assertEquals(Square.h5, move.getFrom().square());
        assertEquals(Square.f4, move.getTo().square());

        move = movesSortedIt.next();
        assertEquals(Piece.PAWN_BLACK, move.getFrom().piece());
        assertEquals(Square.e5, move.getFrom().square());
        assertEquals(Square.d4, move.getTo().square());

        move = movesSortedIt.next();
        assertEquals(Piece.KNIGHT_BLACK, move.getFrom().piece());
        assertEquals(Square.h5, move.getFrom().square());
        assertEquals(Square.g3, move.getTo().square());
    }

    @Test
    public void testInitial() {
        SelNodeMoveSorter sorter = new SelNodeMoveSorter();
        sorter.add(new DefaultScorer());

        Game game = Game.from(FEN.START_POSITION);

        sorter.setGame(game);

        Move move;
        Iterable<Move> movesSorted = sorter.getOrderedMoves(0);
        Iterator<Move> movesSortedIt = movesSorted.iterator();

        move = movesSortedIt.next();
        assertEquals(Piece.KNIGHT_WHITE, move.getFrom().piece());
        assertEquals(Square.g1, move.getFrom().square());
        assertEquals(Square.h3, move.getTo().square());
    }

    @Test
    public void testGamesMirror() {
        SelNodeMoveSorter sorter = new SelNodeMoveSorter();
        sorter.add(new DefaultScorer());

        testMirror(Game.from(FEN.START_POSITION));
        testMirror(Game.from(FEN.from("r4rk1/1pp2ppp/p2b1n2/3pp3/8/PPNbPN2/3P1PPP/R1B1K2R b KQ - 0 14")));
        testMirror(Game.from(FEN.from("2r1nrk1/p2q1ppp/bp1p4/n1pPp3/P1P1P3/2PBB1N1/4QPPP/R4RK1 w - - 0 1")));
        testMirror(Game.from(FEN.from("r1bqk2r/pp2bppp/2p5/3pP3/P2Q1P2/2N1B3/1PP3PP/R4RK1 b kq - 0 1")));
        testMirror(Game.from(FEN.from("rnb1kbnr/pppp1ppp/4p3/5q2/4P2N/8/PPPP1PPP/RNBQKB1R w KQkq - 4 4")));
        testMirror(Game.from(FEN.from("1nb1k1nr/pppp1ppp/4p1b1/3r1q2/4P2N/8/PPPP1PPP/RNBQKB1R w KQk - 4 1")));
        testMirror(Game.from(FEN.from("r1bqkb1r/ppp2Npp/2n5/3np3/B1Q1P3/8/PPPP1PPP/RNB1K2R b KQkq - 0 1")));
    }


    private void testMirror(Game game) {
        SelNodeMoveSorter sorter = new SelNodeMoveSorter();
        sorter.add(new DefaultScorer());

        Game gameMirror = game.mirror();

        SelNodeMoveSorter moveSorterMirror = new SelNodeMoveSorter();
        moveSorterMirror.add(new DefaultScorer());

        sorter.setGame(game);
        moveSorterMirror.setGame(gameMirror);

        List<Move> movesSorted = new ArrayList<>();
        sorter.getOrderedMoves(0).forEach(movesSorted::add);

        List<Move> movesSortedMirror = new ArrayList<>();
        moveSorterMirror.getOrderedMoves(0).forEach(movesSortedMirror::add);

        final int moveCounter = movesSorted.size();

        assertEquals(moveCounter, movesSortedMirror.size());
        for (int i = 0; i < moveCounter; i++) {
            Move move = movesSorted.get(i);
            Move moveMirror = movesSortedMirror.get(i);

            assertEquals(move.getFrom().piece(), moveMirror.getFrom().piece().getOpposite());
            assertEquals(move.getFrom().square(), moveMirror.getFrom().square().mirror());
            assertEquals(move.getTo().square(), moveMirror.getTo().square().mirror());

            if (move instanceof MovePromotion movePromotion) {
                MovePromotion movePromotionMirror = (MovePromotion) moveMirror;
                assertEquals(movePromotion.getPromotion(), movePromotionMirror.getPromotion().getOpposite());
            }

            //System.out.println("OK " + i);
        }
    }
}