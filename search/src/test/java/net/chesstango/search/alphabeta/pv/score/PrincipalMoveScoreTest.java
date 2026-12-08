package net.chesstango.search.alphabeta.pv.score;

import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.board.position.PositionReader;
import net.chesstango.search.PVMove;
import net.chesstango.search.Visitor;
import net.chesstango.search.sorters.score.MoveScorer;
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
public class PrincipalMoveScoreTest {

    private static final long POSITION_HASH = 123L;

    private PrincipalMoveScore principalMoveScore;
    private MoveScorer next;
    private Move move;
    private Move otherMove;

    @BeforeEach
    public void setup() {
        principalMoveScore = new PrincipalMoveScore();
        next = mock(MoveScorer.class);
        move = mock(Move.class);
        otherMove = mock(Move.class);
        principalMoveScore.setNext(next);
    }

    @Test
    public void score_PrioritizesPrincipalVariationMoveAtCurrentPly() {
        Game game = mock(Game.class);
        PositionReader position = mock(PositionReader.class);
        when(game.getPosition()).thenReturn(position);
        when(position.getZobristHash()).thenReturn(POSITION_HASH);
        principalMoveScore.setGame(game);
        principalMoveScore.setLastPVMoves(List.of(new PVMove(456L, otherMove), new PVMove(POSITION_HASH, move)));
        when(next.score(otherMove)).thenReturn(10);

        principalMoveScore.beforeSort(1);

        assertEquals(1_000, principalMoveScore.score(move));
        assertEquals(10, principalMoveScore.score(otherMove));
        verify(next).score(otherMove);
    }

    @Test
    public void score_DelegatesWhenPositionHashDoesNotMatch() {
        Game game = mock(Game.class);
        PositionReader position = mock(PositionReader.class);
        when(game.getPosition()).thenReturn(position);
        when(position.getZobristHash()).thenReturn(POSITION_HASH);
        principalMoveScore.setGame(game);
        principalMoveScore.setLastPVMoves(List.of(new PVMove(456L, move)));
        when(next.score(move)).thenReturn(25);

        principalMoveScore.beforeSort(0);

        assertEquals(25, principalMoveScore.score(move));
        verify(next).score(move);
    }

    @Test
    public void score_DelegatesWhenCurrentPlyIsOutsidePrincipalVariation() {
        principalMoveScore.setLastPVMoves(List.of(new PVMove(POSITION_HASH, move)));
        when(next.score(move)).thenReturn(25);

        principalMoveScore.beforeSort(1);

        assertEquals(25, principalMoveScore.score(move));
        verify(next).score(move);
    }

    @Test
    public void afterSort_ClearsPrincipalVariationMove() {
        Game game = mock(Game.class);
        PositionReader position = mock(PositionReader.class);
        when(game.getPosition()).thenReturn(position);
        when(position.getZobristHash()).thenReturn(POSITION_HASH);
        principalMoveScore.setGame(game);
        principalMoveScore.setLastPVMoves(List.of(new PVMove(POSITION_HASH, move)));
        when(next.score(move)).thenReturn(25);
        principalMoveScore.beforeSort(0);

        principalMoveScore.afterSort();

        assertEquals(25, principalMoveScore.score(move));
        verify(next).score(move);
    }

    @Test
    public void beforeSearch_ClearsPrincipalVariationLine() {
        principalMoveScore.setLastPVMoves(List.of(new PVMove(POSITION_HASH, move)));
        when(next.score(move)).thenReturn(25);

        principalMoveScore.beforeSearch();
        principalMoveScore.beforeSort(0);

        assertEquals(25, principalMoveScore.score(move));
        verify(next).score(move);
    }

    @Test
    public void accept_DispatchesToVisitor() {
        Visitor visitor = mock(Visitor.class);

        principalMoveScore.accept(visitor);

        verify(visitor).visit(principalMoveScore);
    }
}