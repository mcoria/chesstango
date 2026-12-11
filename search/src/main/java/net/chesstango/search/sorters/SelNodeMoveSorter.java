package net.chesstango.search.sorters;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.containers.MoveContainerReader;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;
import net.chesstango.search.sorters.scores.MoveScorer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * @author Mauricio Coria
 */
@Getter
public class SelNodeMoveSorter implements MoveSorter, Acceptor {
    private final List<SortListener> sortListeners = new ArrayList<>();
    private final List<MoveScorer> moveScorers = new ArrayList<>();
    private final Predicate<Move> filter;

    private int scoreDimensions;

    @Setter
    private Game game;

    public SelNodeMoveSorter() {
        this(_ -> true);
    }

    public SelNodeMoveSorter(Predicate<Move> filter) {
        this.filter = filter;
        this.scoreDimensions = 0;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public Iterable<Move> getOrderedMoves(final int currentPly) {
        MoveContainerReader<Move> moves = game.getPossibleMoves();

        List<MoveScore> movesScores = new ArrayList<>(moves.size());

        triggerBeforeSort(currentPly);

        for (Move move : moves) {
            if (filter.test(move)) {
                int[] scores = new int[scoreDimensions];
                for (int i = 0; i < scoreDimensions; i++) {
                    MoveScorer moveScore = moveScorers.get(i);
                    scores[i] = moveScore.score(move);
                }
                movesScores.add(new MoveScore(move, scores));
            }
        }

        triggerAfterSort();


        return () -> new MoveScoreIterator(movesScores, scoreDimensions);
    }


    public void add(Object object) {
        if (object instanceof SortListener sortListener) {
            addSortListener(sortListener);
        }
        if (object instanceof MoveScorer moveScorer) {
            addMoveScorer(moveScorer);
        }
    }

    void addMoveScorer(MoveScorer moveScorer) {
        moveScorers.add(moveScorer);
        scoreDimensions++;
    }

    void addSortListener(SortListener sortListener) {
        sortListeners.add(sortListener);
    }

    void triggerBeforeSort(int currentPly) {
        sortListeners.forEach(sortListener -> sortListener.beforeSort(currentPly));
    }

    void triggerAfterSort() {
        sortListeners.forEach(SortListener::afterSort);
    }

}
