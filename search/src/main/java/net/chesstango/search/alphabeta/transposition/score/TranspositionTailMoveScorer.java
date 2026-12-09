package net.chesstango.search.alphabeta.transposition.score;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.containers.MoveContainerReader;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;
import net.chesstango.search.alphabeta.transposition.TTable;
import net.chesstango.search.alphabeta.transposition.TranspositionEntry;
import net.chesstango.search.sorters.SortListener;
import net.chesstango.search.sorters.scores.MoveScorer;

import java.util.Arrays;
import java.util.Comparator;

/**
 * @author Mauricio Coria
 */
public class TranspositionTailMoveScorer implements MoveScorer, Acceptor, SortListener {

    @Getter
    @Setter
    private MoveScorer next;

    @Setter
    @Getter
    private TTable tTable;

    @Setter
    private Game game;

    private static final int MAX_MOVES = 100;

    private final TranspositionEntry moveEntry;
    private final MoveToValue[] moveToValues;
    private int movesInArray;

    public TranspositionTailMoveScorer() {
        moveEntry = new TranspositionEntry();
        moveToValues = new MoveToValue[MAX_MOVES];
        for (int i = 0; i < MAX_MOVES; i++) {
            moveToValues[i] = new MoveToValue();
        }
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public void beforeSort(int currentPly) {
        movesInArray = 0;
        MoveContainerReader<Move> moves = game.getPossibleMoves();
        for (Move move : moves) {
            long hash = move.getZobristHash();

            boolean loaded = tTable.load(hash, moveEntry) && hash == moveEntry.getHash();

            if (loaded) {
                MoveToValue moveToValue = moveToValues[movesInArray];
                moveToValue.move = move;
                moveToValue.value = moveEntry.getValue();
                movesInArray++;
            }
        }

        Arrays.sort(moveToValues, 0, movesInArray, Comparator.comparing(MoveToValue::getValue));
    }

    @Override
    public int score(Move move) {
        for (int i = 0; i < movesInArray; i++) {
            MoveToValue moveToValue = moveToValues[i];
            if (moveToValue.move.equals(move)) {
                return 1000 * i;
            }
        }

        return next.score(move);
    }


    @Getter
    static class MoveToValue {
        Move move;
        int value;
    }
}