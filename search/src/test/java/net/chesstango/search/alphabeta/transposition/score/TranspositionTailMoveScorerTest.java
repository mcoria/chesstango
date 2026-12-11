package net.chesstango.search.alphabeta.transposition.score;

import net.chesstango.board.moves.Move;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.transposition.TTable;
import net.chesstango.search.alphabeta.transposition.TTableMap;
import net.chesstango.search.alphabeta.transposition.TranspositionEntry;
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
    private Move move;

    @BeforeEach
    public void setup() {
        scorer = new TranspositionTailMoveScorer();
        tTable = new TTableMap();
        move = mock(Move.class);

        when(move.getZobristHash()).thenReturn(MOVE_HASH);
        scorer.setTTable(tTable);
    }

    @Test
    public void score_ReturnsNegatedTranspositionValueWhenEntryIsFound() {
        tTable.save(new TranspositionEntry()
                .setHash(MOVE_HASH)
                .setValue(5));
        assertEquals(-5, scorer.score(move));
    }

    @Test
    public void score_ReturnsMinimumWhenEntryIsMissing() {
        assertEquals(Integer.MIN_VALUE, scorer.score(move));
    }

    @Test
    public void score_ReturnsMinimumWhenLoadedEntryHasDifferentHash() {
        TTable mismatchedTTable = mock(TTable.class);
        doAnswer(invocation -> {
            TranspositionEntry entry = invocation.getArgument(1);
            entry.setHash(MOVE_HASH + 1);
            entry.setValue(5);
            return true;
        }).when(mismatchedTTable).load(anyLong(), any(TranspositionEntry.class));
        scorer.setTTable(mismatchedTTable);
        assertEquals(Integer.MIN_VALUE, scorer.score(move));
    }

    @Test
    public void accept_DispatchesToVisitor() {
        Visitor visitor = mock(Visitor.class);

        scorer.accept(visitor);

        verify(visitor).visit(scorer);
    }
}