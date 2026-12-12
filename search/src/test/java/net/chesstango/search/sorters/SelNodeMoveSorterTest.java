package net.chesstango.search.sorters;

import net.chesstango.board.Game;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.search.Visitor;
import net.chesstango.search.sorters.scores.MoveScorer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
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
}