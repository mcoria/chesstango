package net.chesstango.search.sorters;

import net.chesstango.board.moves.Move;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

/**
 * @author Mauricio Coria
 */
public class MoveScoreIteratorTest {

    @Test
    void iteratesMovesByDescendingScore() {
        Move lowScore = mock(Move.class);
        Move mediumScore = mock(Move.class);
        Move highScore = mock(Move.class);
        List<MoveScore> movesScores = new ArrayList<>(List.of(
                new MoveScore(lowScore, new int[]{10}),
                new MoveScore(highScore, new int[]{30}),
                new MoveScore(mediumScore, new int[]{20})
        ));
        MoveScoreIterator iterator = new MoveScoreIterator(movesScores, 1);

        assertTrue(iterator.hasNext());
        assertSame(highScore, iterator.next());
        assertSame(highScore, movesScores.getFirst().move());
        assertSame(mediumScore, iterator.next());
        assertSame(lowScore, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void preservesInputOrderForEqualScores() {
        Move first = mock(Move.class);
        Move second = mock(Move.class);
        Move lowerScore = mock(Move.class);
        MoveScoreIterator iterator = new MoveScoreIterator(new ArrayList<>(List.of(
                new MoveScore(first, new int[]{10}),
                new MoveScore(lowerScore, new int[]{5}),
                new MoveScore(second, new int[]{10})
        )), 1);

        assertSame(first, iterator.next());
        assertSame(second, iterator.next());
        assertSame(lowerScore, iterator.next());
    }

    @Test
    void comparesMultipleScoreDimensionsInOrder() {
        Move highestFirstDimension = mock(Move.class);
        Move highestSecondDimension = mock(Move.class);
        Move lowerFirstDimension = mock(Move.class);
        Move lowerSecondDimension = mock(Move.class);
        MoveScoreIterator iterator = new MoveScoreIterator(new ArrayList<>(List.of(
                new MoveScore(lowerFirstDimension, new int[]{1, 100}),
                new MoveScore(lowerSecondDimension, new int[]{2, 5}),
                new MoveScore(highestSecondDimension, new int[]{2, 10}),
                new MoveScore(highestFirstDimension, new int[]{3, 0})
        )), 2);

        assertSame(highestFirstDimension, iterator.next());
        assertSame(highestSecondDimension, iterator.next());
        assertSame(lowerSecondDimension, iterator.next());
        assertSame(lowerFirstDimension, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void preservesInputOrderForEqualScoresAcrossMultipleDimensions() {
        Move first = mock(Move.class);
        Move second = mock(Move.class);
        Move lowerScore = mock(Move.class);
        MoveScoreIterator iterator = new MoveScoreIterator(new ArrayList<>(List.of(
                new MoveScore(first, new int[]{10, 20}),
                new MoveScore(lowerScore, new int[]{10, 19}),
                new MoveScore(second, new int[]{10, 20})
        )), 2);

        assertSame(first, iterator.next());
        assertSame(second, iterator.next());
        assertSame(lowerScore, iterator.next());
    }

    @Test
    void emptyAndExhaustedIteratorReturnsNullFromNext() {
        MoveScoreIterator emptyIterator = new MoveScoreIterator(new ArrayList<>(), 1);

        assertFalse(emptyIterator.hasNext());
        assertNull(emptyIterator.next());

        Move move = mock(Move.class);
        MoveScoreIterator iterator = new MoveScoreIterator(new ArrayList<>(List.of(new MoveScore(move, new int[]{1}))), 1);

        assertTrue(iterator.hasNext());
        assertSame(move, iterator.next());
        assertFalse(iterator.hasNext());
        assertNull(iterator.next());
    }
}