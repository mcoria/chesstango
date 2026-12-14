package net.chesstango.search.alphabeta.killermoves.scores;

import net.chesstango.board.moves.Move;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.killermoves.KillerMoves;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author Mauricio Coria
 */
public class KillerMoveScorerTest {

    private KillerMoveScorer scorer;
    private KillerMoves killerMoves;
    private Move move;
    private Move otherMove;

    @BeforeEach
    public void setup() {
        scorer = new KillerMoveScorer();
        killerMoves = mock(KillerMoves.class);
        move = mock(Move.class);
        otherMove = mock(Move.class);
        scorer.setKillerMoves(killerMoves);
    }

    @Test
    public void score_PrioritizesKillerMoveAtCurrentPly() {
        when(killerMoves.isKiller(move, 3)).thenReturn(true);
        when(killerMoves.isKiller(otherMove, 3)).thenReturn(false);

        scorer.beforeSort(3);

        assertEquals(Integer.MAX_VALUE, scorer.score(move));
        assertEquals(Integer.MIN_VALUE, scorer.score(otherMove));
        verify(killerMoves).isKiller(move, 3);
        verify(killerMoves).isKiller(otherMove, 3);
    }

    @Test
    public void accept_DispatchesToVisitor() {
        Visitor visitor = mock(Visitor.class);

        scorer.accept(visitor);

        verify(visitor).visit(scorer);
    }
}