package net.chesstango.search.alphabeta.pv.score;

import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.board.position.PositionReader;
import net.chesstango.search.PVMove;
import net.chesstango.search.Visitor;
import net.chesstango.search.sorters.scores.MoveScorer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author Mauricio Coria
 */
public class PrincipalVariationMoveScorerTest {

    private static final long POSITION_HASH = 123L;

    private PrincipalVariationMoveScorer principalVariationMoveScorer;
    private MoveScorer next;
    private Move move;
    private Move otherMove;

    @BeforeEach
    public void setup() {
        principalVariationMoveScorer = new PrincipalVariationMoveScorer();
        next = mock(MoveScorer.class);
        move = mock(Move.class);
        otherMove = mock(Move.class);
        principalVariationMoveScorer.setNext(next);
    }

    @Test
    public void score_PrioritizesPrincipalVariationMoveAtCurrentPly() {
        Game game = mock(Game.class);
        PositionReader position = mock(PositionReader.class);
        when(game.getPosition()).thenReturn(position);
        when(position.getZobristHash()).thenReturn(POSITION_HASH);
        principalVariationMoveScorer.setGame(game);
        principalVariationMoveScorer.setLastPVMoves(List.of(new PVMove(456L, otherMove), new PVMove(POSITION_HASH, move)));
        when(next.score(otherMove)).thenReturn(10L);

        principalVariationMoveScorer.beforeSort(1);

        assertEquals(Long.MAX_VALUE, principalVariationMoveScorer.score(move));
        assertEquals(10, principalVariationMoveScorer.score(otherMove));
        verify(next).score(otherMove);
    }

    @Test
    public void score_DelegatesWhenPositionHashDoesNotMatch() {
        Game game = mock(Game.class);
        PositionReader position = mock(PositionReader.class);
        when(game.getPosition()).thenReturn(position);
        when(position.getZobristHash()).thenReturn(POSITION_HASH);
        principalVariationMoveScorer.setGame(game);
        principalVariationMoveScorer.setLastPVMoves(List.of(new PVMove(456L, move)));
        when(next.score(move)).thenReturn(25L);

        principalVariationMoveScorer.beforeSort(0);

        assertEquals(25, principalVariationMoveScorer.score(move));
        verify(next).score(move);
    }

    @Test
    public void score_DelegatesWhenCurrentPlyIsOutsidePrincipalVariation() {
        principalVariationMoveScorer.setLastPVMoves(List.of(new PVMove(POSITION_HASH, move)));
        when(next.score(move)).thenReturn(25L);

        principalVariationMoveScorer.beforeSort(1);

        assertEquals(25, principalVariationMoveScorer.score(move));
        verify(next).score(move);
    }

    @Test
    public void afterSort_ClearsPrincipalVariationMove() {
        Game game = mock(Game.class);
        PositionReader position = mock(PositionReader.class);
        when(game.getPosition()).thenReturn(position);
        when(position.getZobristHash()).thenReturn(POSITION_HASH);
        principalVariationMoveScorer.setGame(game);
        principalVariationMoveScorer.setLastPVMoves(List.of(new PVMove(POSITION_HASH, move)));
        when(next.score(move)).thenReturn(25L);
        principalVariationMoveScorer.beforeSort(0);

        principalVariationMoveScorer.afterSort();

        assertEquals(25, principalVariationMoveScorer.score(move));
        verify(next).score(move);
    }

    @Test
    public void beforeSearch_ClearsPrincipalVariationLine() {
        principalVariationMoveScorer.setLastPVMoves(List.of(new PVMove(POSITION_HASH, move)));
        when(next.score(move)).thenReturn(25L);

        principalVariationMoveScorer.beforeSearch();
        principalVariationMoveScorer.beforeSort(0);

        assertEquals(25, principalVariationMoveScorer.score(move));
        verify(next).score(move);
    }

    @Test
    public void accept_DispatchesToVisitor() {
        Visitor visitor = mock(Visitor.class);

        principalVariationMoveScorer.accept(visitor);

        verify(visitor).visit(principalVariationMoveScorer);
    }
}