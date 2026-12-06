package net.chesstango.search.sorters;

import net.chesstango.board.moves.Move;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.debug.DebugNodeTracker;
import net.chesstango.search.alphabeta.debug.model.DebugNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DebugMoveSorterTest {

    @InjectMocks
    private DebugMoveSorter debugMoveSorter;

    @Mock
    private MoveSorter nextMock;

    @Mock
    private DebugNodeTracker debugNodeTracker;

    /**
     * Tests that the sorter delegates and records moves as they are consumed.
     */
    @Test
    void testGetOrderedMoves() {
        DebugNode debugNode = new DebugNode();
        Move firstMove = mock(Move.class);
        Move secondMove = mock(Move.class);
        List<Move> moves = Arrays.asList(firstMove, null, secondMove);

        when(debugNodeTracker.getCurrentNode()).thenReturn(debugNode);
        when(nextMock.getOrderedMoves(4)).thenReturn(moves);
        when(firstMove.coordinateEncoding()).thenReturn("e2e4");
        when(secondMove.coordinateEncoding()).thenReturn("d2d4");

        Iterable<Move> orderedMoves = debugMoveSorter.getOrderedMoves(4);

        verify(nextMock).getOrderedMoves(4);
        assertTrue(debugNode.getSortedMoves().isEmpty());

        var iterator = orderedMoves.iterator();
        assertTrue(iterator.hasNext());
        assertSame(firstMove, iterator.next());
        assertEquals(List.of("e2e4"), debugNode.getSortedMoves());

        assertTrue(iterator.hasNext());
        assertNull(iterator.next());
        assertEquals(List.of("e2e4"), debugNode.getSortedMoves());

        assertTrue(iterator.hasNext());
        assertSame(secondMove, iterator.next());
        assertEquals(List.of("e2e4", "d2d4"), debugNode.getSortedMoves());
        assertFalse(iterator.hasNext());

        verify(firstMove).coordinateEncoding();
        verify(secondMove).coordinateEncoding();
    }

    @Test
    void testAccept() {
        Visitor mockVisitor = mock(Visitor.class);

        debugMoveSorter.accept(mockVisitor);

        verify(mockVisitor).visit(debugMoveSorter);
    }
}