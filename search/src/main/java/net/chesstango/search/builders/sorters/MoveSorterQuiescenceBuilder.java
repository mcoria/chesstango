package net.chesstango.search.builders.sorters;

import net.chesstango.search.alphabeta.evalcache.comparators.EvaluatorCacheComparator;
import net.chesstango.search.alphabeta.pv.comparators.PrincipalVariationComparator;
import net.chesstango.search.alphabeta.transposition.comparators.TranspositionHeadMoveComparator;
import net.chesstango.search.alphabeta.transposition.comparators.TranspositionTailMoveComparator;
import net.chesstango.search.sorters.SelNodeMoveSorter;
import net.chesstango.search.sorters.comparators.MoveComparator;
import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.NodeMoveSorter;
import net.chesstango.search.sorters.comparators.DefaultMoveComparator;
import net.chesstango.search.sorters.comparators.MvvLvaComparator;
import net.chesstango.search.sorters.comparators.PromotionComparator;
import net.chesstango.search.sorters.comparators.RecaptureMoveComparator;
import net.chesstango.search.sorters.score.MoveScorer;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveSorterQuiescenceBuilder extends AbstractSelMoveSorterBuilder {
    private final SelNodeMoveSorter selNodeMoveSorter;

    private DebugMoveSorter debugMoveSorter;

    private boolean withIterativeDeepening;
    private boolean withTranspositionTable;
    private boolean withDebugSearchTree;
    private boolean withRecaptureSorter;
    private boolean withMvvLva;
    private boolean withGameEvaluatorCache;

    public MoveSorterQuiescenceBuilder() {
        this.selNodeMoveSorter = new SelNodeMoveSorter(move -> !move.isQuiet());
    }

    @Override
    public MoveSorterBuilder withIterativeDeepening() {
        this.withIterativeDeepening = true;
        return null;
    }

    @Override
    public MoveSorterQuiescenceBuilder withDebugSearchTree() {
        this.withDebugSearchTree = true;
        return this;
    }

    public MoveSorterQuiescenceBuilder withGameEvaluatorCache() {
        this.withGameEvaluatorCache = true;
        return this;
    }

    public MoveSorterQuiescenceBuilder withTranspositionTable() {
        this.withTranspositionTable = true;
        return this;
    }

    public MoveSorterQuiescenceBuilder withRecaptureSorter() {
        this.withRecaptureSorter = true;
        return this;
    }


    public MoveSorterQuiescenceBuilder withMvvLva() {
        this.withMvvLva = true;
        return this;
    }


    @Override
    protected void buildObjects() {
        /*
        defaultMoveComparator = new DefaultMoveComparator();

        if (withIterativeDeepening) {
            principalVariationComparator = new PrincipalVariationComparator();
        }

        if (withTranspositionTable) {
            transpositionHeadMoveComparator = new TranspositionHeadMoveComparator();
            transpositionTailMoveComparator = new TranspositionTailMoveComparator();
        }

        if (withDebugSearchTree) {
            debugMoveSorter = new DebugMoveSorter();
        }

        if (withGameEvaluatorCache) {
            evaluatorCacheComparator = new EvaluatorCacheComparator();
        }

        if (withRecaptureSorter) {
            recaptureMoveComparator = new RecaptureMoveComparator();
        }

        if (withMvvLva) {
            mvvLvaComparator = new MvvLvaComparator();
        }

        promotionComparator = new PromotionComparator();
        */
    }

    @Override
    protected void setupListeners() {
        listenerMediator.add(selNodeMoveSorter);

        /*
        if (transpositionHeadMoveComparator != null) {
            listenerMediator.add(transpositionHeadMoveComparator);
            selNodeMoveSorter.addSortListener(transpositionHeadMoveComparator);
        }

        if (transpositionTailMoveComparator != null) {
            listenerMediator.add(transpositionTailMoveComparator);
        }

        if (principalVariationComparator != null) {
            listenerMediator.add(principalVariationComparator);
            selNodeMoveSorter.addSortListener(principalVariationComparator);
        }

        if (recaptureMoveComparator != null) {
            listenerMediator.add(recaptureMoveComparator);
            selNodeMoveSorter.addSortListener(recaptureMoveComparator);
        }

        if (evaluatorCacheComparator != null) {
            listenerMediator.add(evaluatorCacheComparator);
            selNodeMoveSorter.addSortListener(evaluatorCacheComparator);
        }

        if (debugMoveSorter != null) {
            listenerMediator.add(debugMoveSorter);
        }

         */
    }

    @Override
    protected void link() {
        selNodeMoveSorter.setMoveScorer (createMoveScorerChain());
    }

    @Override
    protected MoveSorter buildSorterChain() {
        List<MoveSorter> chain = new LinkedList<>();

        if (debugMoveSorter != null) {
            chain.add(debugMoveSorter);
        }

        chain.add(selNodeMoveSorter);

        return linkMoveSorterChain(chain);
    }


    private MoveScorer createMoveScorerChain() {
        List<MoveScorer> chain = new LinkedList<>();

        /*
        if (principalVariationComparator != null) {
            chain.add(principalVariationComparator);
        }

        if (withTranspositionTable) {
            chain.add(transpositionHeadMoveComparator);
            chain.add(transpositionTailMoveComparator);
        }

        chain.add(promotionComparator);

        if (recaptureMoveComparator != null) {
            chain.add(recaptureMoveComparator);
        }

        if (mvvLvaComparator != null) {
            chain.add(mvvLvaComparator);
        }

        if (evaluatorCacheComparator != null) {
            chain.add(evaluatorCacheComparator);
        }

        chain.add(defaultMoveComparator);
         */

        return linkMoveScorerChain(chain);
    }
}
