package net.chesstango.search.alphabeta.transposition.score;

import net.chesstango.board.Game;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.search.Bound;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.transposition.TTable;
import net.chesstango.search.alphabeta.transposition.TTableMap;
import net.chesstango.search.alphabeta.transposition.TranspositionEntry;
import net.chesstango.search.sorters.score.MoveScorer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author Mauricio Coria
 */
public class TranspositionHeadMoveScorerTest {

    private TranspositionHeadMoveScorer scorer;
    private TTableMap tTable;
    private MoveScorer next;
    private Game game;
    private Move move;
    private Move otherMove;
    private long positionHash;

    @BeforeEach
    public void setup() {
        scorer = new TranspositionHeadMoveScorer();
        tTable = new TTableMap();
        next = mock(MoveScorer.class);
        game = Game.from(FEN.START_POSITION);
        move = game.getMove(Square.e2, Square.e4);
        otherMove = game.getMove(Square.d2, Square.d4);
        positionHash = game.getPosition().getZobristHash();

        scorer.setNext(next);
        scorer.setTTable(tTable);
        scorer.setGame(game);
    }

    @Test
    public void score_PrioritizesTranspositionTableMove() {
        tTable.save(new TranspositionEntry()
                .setHash(positionHash)
                .setBound(Bound.EXACT)
                .setDraft((byte) 1)
                .setMove(move.binaryEncoding())
                .setValue(1));
        when(next.score(move)).thenReturn(10);
        when(next.score(otherMove)).thenReturn(20);

        scorer.beforeSort(0);

        assertEquals(910, scorer.score(move));
        assertEquals(20, scorer.score(otherMove));
        verify(next).score(move);
        verify(next).score(otherMove);
    }

    @Test
    public void beforeSort_ClearsMoveWhenTableEntryIsMissing() {
        tTable.save(new TranspositionEntry()
                .setHash(positionHash)
                .setBound(Bound.EXACT)
                .setDraft((byte) 1)
                .setMove(move.binaryEncoding())
                .setValue(1));
        scorer.beforeSort(0);
        tTable.clear();
        when(next.score(move)).thenReturn(10);

        scorer.beforeSort(0);

        assertEquals(0, scorer.getBestMoveEncoded());
        assertEquals(10, scorer.score(move));
    }

    @Test
    public void beforeSort_IgnoresEntryWithDifferentHash() {
        TTable mismatchedTTable = mock(TTable.class);
        doAnswer(invocation -> {
            TranspositionEntry entry = invocation.getArgument(1);
            entry.setHash(positionHash + 1);
            entry.setMove(move.binaryEncoding());
            return true;
        }).when(mismatchedTTable).load(anyLong(), any(TranspositionEntry.class));
        scorer.setTTable(mismatchedTTable);
        when(next.score(move)).thenReturn(10);

        scorer.beforeSort(0);

        assertEquals(0, scorer.getBestMoveEncoded());
        assertEquals(10, scorer.score(move));
    }

    @Test
    public void accept_DispatchesToVisitor() {
        Visitor visitor = mock(Visitor.class);

        scorer.accept(visitor);

        verify(visitor).visit(scorer);
    }
}