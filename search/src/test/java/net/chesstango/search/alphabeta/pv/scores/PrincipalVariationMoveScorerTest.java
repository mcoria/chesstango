package net.chesstango.search.alphabeta.pv.scores;

import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.board.position.PositionReader;
import net.chesstango.search.PVMove;
import net.chesstango.search.Visitor;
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
    private Move move;
    private Move otherMove;

    @BeforeEach
    public void setup() {
        principalVariationMoveScorer = new PrincipalVariationMoveScorer();
        move = mock(Move.class);
        otherMove = mock(Move.class);
    }

    @Test
    public void score_PrioritizesPrincipalVariationMoveAtCurrentPly() {
        Game game = mock(Game.class);
        PositionReader position = mock(PositionReader.class);
        when(game.getPosition()).thenReturn(position);
        when(position.getZobristHash()).thenReturn(POSITION_HASH);
        principalVariationMoveScorer.setGame(game);
        principalVariationMoveScorer.setLastPVMoves(List.of(new PVMove(456L, otherMove), new PVMove(POSITION_HASH, move)));

        principalVariationMoveScorer.beforeSort(1);

        assertEquals(Integer.MAX_VALUE, principalVariationMoveScorer.score(move));
        assertEquals(Integer.MIN_VALUE, principalVariationMoveScorer.score(otherMove));
    }

    @Test
    public void score_DoesNotPrioritizeWhenPositionHashDoesNotMatch() {
        Game game = mock(Game.class);
        PositionReader position = mock(PositionReader.class);
        when(game.getPosition()).thenReturn(position);
        when(position.getZobristHash()).thenReturn(POSITION_HASH);
        principalVariationMoveScorer.setGame(game);
        principalVariationMoveScorer.setLastPVMoves(List.of(new PVMove(456L, move)));

        principalVariationMoveScorer.beforeSort(0);

        assertEquals(Integer.MIN_VALUE, principalVariationMoveScorer.score(move));
    }

    @Test
    public void score_DoesNotPrioritizeWhenCurrentPlyIsOutsidePrincipalVariation() {
        principalVariationMoveScorer.setLastPVMoves(List.of(new PVMove(POSITION_HASH, move)));

        principalVariationMoveScorer.beforeSort(1);

        assertEquals(Integer.MIN_VALUE, principalVariationMoveScorer.score(move));
    }

    @Test
    public void afterSort_ClearsPrincipalVariationMove() {
        Game game = mock(Game.class);
        PositionReader position = mock(PositionReader.class);
        when(game.getPosition()).thenReturn(position);
        when(position.getZobristHash()).thenReturn(POSITION_HASH);
        principalVariationMoveScorer.setGame(game);
        principalVariationMoveScorer.setLastPVMoves(List.of(new PVMove(POSITION_HASH, move)));
        principalVariationMoveScorer.beforeSort(0);

        principalVariationMoveScorer.afterSort();

        assertEquals(Integer.MIN_VALUE, principalVariationMoveScorer.score(move));
    }

    @Test
    public void beforeSearch_ClearsPrincipalVariationLine() {
        principalVariationMoveScorer.setLastPVMoves(List.of(new PVMove(POSITION_HASH, move)));

        principalVariationMoveScorer.beforeSearch();
        principalVariationMoveScorer.beforeSort(0);

        assertEquals(Integer.MIN_VALUE, principalVariationMoveScorer.score(move));
    }

    @Test
    public void accept_DispatchesToVisitor() {
        Visitor visitor = mock(Visitor.class);

        principalVariationMoveScorer.accept(visitor);

        verify(visitor).visit(principalVariationMoveScorer);
    }
}