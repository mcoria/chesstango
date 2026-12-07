package net.chesstango.search.builders.sorters;

import net.chesstango.search.ListenerMediator;
import net.chesstango.search.alphabeta.evalcache.comparators.EvaluatorCacheComparator;
import net.chesstango.search.alphabeta.killermoves.comparators.KillerMoveComparator;
import net.chesstango.search.alphabeta.pv.comparators.PrincipalVariationComparator;
import net.chesstango.search.alphabeta.transposition.comparators.TranspositionHeadMoveComparator;
import net.chesstango.search.alphabeta.transposition.comparators.TranspositionTailMoveComparator;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.RootMoveSorter;
import net.chesstango.search.sorters.comparators.MoveComparator;
import net.chesstango.search.sorters.comparators.MvvLvaComparator;
import net.chesstango.search.sorters.comparators.PromotionComparator;
import net.chesstango.search.sorters.comparators.RecaptureMoveComparator;
import net.chesstango.search.sorters.score.MoveScorer;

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

                case RootMoveSorter rootMoveSorter -> {}

                case null -> throw new RuntimeException(String.format("MoveSorter %d is null", i));

                default ->
                        throw new RuntimeException("MoveSorter not found: " + currentSorter.getClass().getSimpleName());
            }
        }
        return chain.getFirst();
    }

    protected MoveScorer linkMoveScorerChain(List<MoveScorer> chain) {
        return null;
    }
}
