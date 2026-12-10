package net.chesstango.search.alphabeta.transposition.score;

import net.chesstango.board.moves.Move;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.transposition.TTable;
import net.chesstango.search.alphabeta.transposition.TTableMap;
import net.chesstango.search.alphabeta.transposition.TranspositionEntry;
import net.chesstango.search.sorters.scores.MoveScorer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * @author Mauricio Coria
 */
public class TranspositionTailMoveScorerTest {

    private static final long MOVE_HASH = 123L;

    private TranspositionTailMoveScorer scorer;
    private TTableMap tTable;
    private MoveScorer next;
    private Move move;

    @BeforeEach
    public void setup() {
        scorer = new TranspositionTailMoveScorer();
        tTable = new TTableMap();
        next = mock(MoveScorer.class);
        move = mock(Move.class);

        when(move.getZobristHash()).thenReturn(MOVE_HASH);
        scorer.setNext(next);
        scorer.setTTable(tTable);
    }

    @Test
    public void score_AddsTranspositionValueAndDownstreamScoreWhenEntryIsFound() {
        tTable.save(new TranspositionEntry()
                .setHash(MOVE_HASH)
                .setValue(5));
        when(next.score(move)).thenReturn(17L);

        assertEquals(2L * Integer.MAX_VALUE - 5 + 17, scorer.score(move));
        verify(next).score(move);
    }

    @Test
    public void score_DelegatesWhenEntryIsMissing() {
        when(next.score(move)).thenReturn(17L);

        assertEquals(17L, scorer.score(move));
        verify(next).score(move);
    }

    @Test
    public void score_DelegatesWhenLoadedEntryHasDifferentHash() {
        TTable mismatchedTTable = mock(TTable.class);
        doAnswer(invocation -> {
            TranspositionEntry entry = invocation.getArgument(1);
            entry.setHash(MOVE_HASH + 1);
            entry.setValue(5);
            return true;
        }).when(mismatchedTTable).load(anyLong(), any(TranspositionEntry.class));
        scorer.setTTable(mismatchedTTable);
        when(next.score(move)).thenReturn(17L);

        assertEquals(17L, scorer.score(move));
        verify(next).score(move);
    }

    @Test
    public void accept_DispatchesToVisitor() {
        Visitor visitor = mock(Visitor.class);

        scorer.accept(visitor);

        verify(visitor).visit(scorer);
    }
}