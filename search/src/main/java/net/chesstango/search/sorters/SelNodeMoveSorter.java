package net.chesstango.search.sorters;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Game;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.containers.MoveContainerReader;
import net.chesstango.search.Acceptor;
import net.chesstango.search.Visitor;
import net.chesstango.search.sorters.score.MoveScorer;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

/**
 * @author Mauricio Coria
 */
public class SelNodeMoveSorter implements MoveSorter, Acceptor {
    private final Predicate<Move> filter;

    @Setter
    private Game game;

    @Getter
    @Setter
    private MoveScorer moveScorer;

    public SelNodeMoveSorter() {
        this(_ -> true);
    }

    public SelNodeMoveSorter(Predicate<Move> filter) {
        this.filter = filter;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    @Override
    public Iterable<Move> getOrderedMoves(final int currentPly) {
        MoveContainerReader<Move> moves = game.getPossibleMoves();

        List<MoveScore> movesScores = new ArrayList<>(moves.size());

        for (Move move : moves) {
            if (filter.test(move)) {
                int score = moveScorer.score(move, 0);
                movesScores.add(new MoveScore(move, score));
            }
        }


        return () -> new MoveScoreIterator(movesScores);
    }

}
