package net.chesstango.search.builders.sorters;

import net.chesstango.search.alphabeta.pv.score.PrincipalVariationMoveScorer;
import net.chesstango.search.alphabeta.transposition.score.TranspositionHeadMoveScorer;
import net.chesstango.search.alphabeta.transposition.score.TranspositionTailMoveScorer;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.SelNodeMoveSorter;
import net.chesstango.search.sorters.scores.DefaultScorer;
import net.chesstango.search.sorters.scores.RecaptureScorer;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveSorterQuiescenceBuilder extends AbstractSelMoveSorterBuilder {
    private final SelNodeMoveSorter selNodeMoveSorter;
    private DebugMoveSorter debugMoveSorter;

    private final DefaultScorer defaultScorer;
    private PrincipalVariationMoveScorer principalVariationMoveScorer;
    private TranspositionHeadMoveScorer transpositionHeadMoveScorer;
    private TranspositionTailMoveScorer transpositionTailMoveScorer;
    private RecaptureScorer recaptureScorer;

    private boolean withIterativeDeepening;
    private boolean withDebugSearchTree;
    private boolean transpositionHeadMoveSorter;
    private boolean transpositionTailMoveSorter;
    private boolean withRecaptureSorter;
    private boolean withMvvLvaSorter;
    private boolean withPromotionSorter;
    private boolean withGameEvaluatorCache;

    public MoveSorterQuiescenceBuilder() {
        this.selNodeMoveSorter = new SelNodeMoveSorter(move -> !move.isQuiet());
        this.defaultScorer = new DefaultScorer();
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

    public MoveSorterQuiescenceBuilder transpositionHeadMoveSorter() {
        this.transpositionHeadMoveSorter = true;
        return this;
    }

    public MoveSorterQuiescenceBuilder transpositionTailMoveSorter() {
        this.transpositionTailMoveSorter = true;
        return this;
    }

    public MoveSorterQuiescenceBuilder withRecaptureSorter() {
        this.withRecaptureSorter = true;
        return this;
    }


    public MoveSorterQuiescenceBuilder withMvvLvaSorter() {
        this.withMvvLvaSorter = true;
        return this;
    }

    public MoveSorterQuiescenceBuilder withPromotionSorter() {
        this.withPromotionSorter = true;
        return this;
    }


    @Override
    protected void buildObjects() {
        if (withDebugSearchTree) {
            debugMoveSorter = new DebugMoveSorter();
        }

        if (withIterativeDeepening) {
            principalVariationMoveScorer = new PrincipalVariationMoveScorer();
        }

        if (transpositionHeadMoveSorter) {
            transpositionHeadMoveScorer = new TranspositionHeadMoveScorer();
        }

        if (transpositionTailMoveSorter) {
            transpositionTailMoveScorer = new TranspositionTailMoveScorer();
        }

        if (withRecaptureSorter) {
            recaptureScorer = new RecaptureScorer();
        }


        /*

        if (withGameEvaluatorCache) {
            evaluatorCacheComparator = new EvaluatorCacheComparator();
        }
        */
    }

    @Override
    protected void setupListeners() {
        listenerMediator.add(selNodeMoveSorter);

        if (debugMoveSorter != null) {
            listenerMediator.add(debugMoveSorter);
        }

        if (principalVariationMoveScorer != null) {
            listenerMediator.add(principalVariationMoveScorer);
        }

        if (transpositionHeadMoveScorer != null) {
            listenerMediator.add(transpositionHeadMoveScorer);
        }

        if (transpositionTailMoveScorer != null) {
            listenerMediator.add(transpositionTailMoveScorer);
        }

        if (recaptureScorer != null) {
            listenerMediator.add(recaptureScorer);
        }

        /*

        if (evaluatorCacheComparator != null) {
            listenerMediator.add(evaluatorCacheComparator);
            selNodeMoveSorter.addSortListener(evaluatorCacheComparator);
        }
         */
    }

    @Override
    protected void link() {
        if (principalVariationMoveScorer != null) {
            selNodeMoveSorter.add(principalVariationMoveScorer);
        }

        if (transpositionHeadMoveScorer != null) {
            selNodeMoveSorter.add(transpositionHeadMoveScorer);
        }

        if (transpositionTailMoveScorer != null) {
            selNodeMoveSorter.add(transpositionTailMoveScorer);
        }

        if (recaptureScorer != null) {
            selNodeMoveSorter.add(recaptureScorer);
        }

        selNodeMoveSorter.add(defaultScorer);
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
}
