package net.chesstango.search.builders.sorters;

import net.chesstango.search.ListenerMediator;
import net.chesstango.search.alphabeta.pv.score.PrincipalVariationMoveScorer;
import net.chesstango.search.alphabeta.transposition.score.TranspositionHeadMoveScorer;
import net.chesstango.search.alphabeta.transposition.score.TranspositionTailMoveScorer;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.RootMoveSorter;
import net.chesstango.search.sorters.scores.*;

import java.util.List;

/**
 * @author Mauricio Coria
 */
public abstract class AbstractSelMoveSorterBuilder implements MoveSorterBuilder {

    protected ListenerMediator listenerMediator;

    @Override
    public AbstractSelMoveSorterBuilder withSmartListenerMediator(ListenerMediator listenerMediator) {
        this.listenerMediator = listenerMediator;
        return this;
    }

    @Override
    public MoveSorter build() {
        buildObjects();

        setupListeners();

        link();

        return buildSorterChain();
    }

    protected abstract void buildObjects();

    protected abstract void link();

    protected abstract void setupListeners();

    protected abstract MoveSorter buildSorterChain();

    protected MoveSorter linkMoveSorterChain(List<MoveSorter> chain) {
        for (int i = 0; i < chain.size() - 1; i++) {
            MoveSorter currentSorter = chain.get(i);
            MoveSorter next = chain.get(i + 1);
            switch (currentSorter) {
                case DebugMoveSorter debugMoveSorter -> debugMoveSorter.setNext(next);

                case RootMoveSorter rootMoveSorter -> {
                }

                case null -> throw new RuntimeException(String.format("MoveSorter %d is null", i));

                default ->
                        throw new RuntimeException("MoveSorter not found: " + currentSorter.getClass().getSimpleName());
            }
        }
        return chain.getFirst();
    }

    protected MoveScorer linkMoveScorerChain(List<MoveScorer> chain) {
        for (int i = 0; i < chain.size() - 1; i++) {
            MoveScorer currentSorter = chain.get(i);
            MoveScorer next = chain.get(i + 1);
            switch (currentSorter) {
                case PrincipalVariationMoveScorer principalVariationMoveScorer -> principalVariationMoveScorer.setNext(next);

                case TranspositionHeadMoveScorer transpositionHeadMoveScorer ->
                        transpositionHeadMoveScorer.setNext(next);

                case TranspositionTailMoveScorer transpositionTailMoveScorer ->
                        transpositionTailMoveScorer.setNext(next);

                case PromotionScorer promotionScorer -> promotionScorer.setNext(next);

                case RecaptureScorer recaptureScorer -> recaptureScorer.setNext(next);

                case MvvLvaScorer mvvLvaScorer -> mvvLvaScorer.setNext(next);

                case NullMoveScorer nullMoveScorer -> {
                }

                case null -> throw new RuntimeException(String.format("MoveSorter %d is null", i));

                default ->
                        throw new RuntimeException("MoveSorter not found: " + currentSorter.getClass().getSimpleName());
            }
        }
        return chain.getFirst();
    }
}
