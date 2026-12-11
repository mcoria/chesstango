package net.chesstango.search.builders.sorters;

import net.chesstango.search.alphabeta.pv.score.PrincipalVariationMoveScorer;
import net.chesstango.search.alphabeta.transposition.score.TranspositionHeadMoveScorer;
import net.chesstango.search.alphabeta.transposition.score.TranspositionTailMoveScorer;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.SelNodeMoveSorter;
import net.chesstango.search.sorters.scores.DefaultScorer;
import net.chesstango.search.sorters.scores.MvvLvaScorer;
import net.chesstango.search.sorters.scores.PromotionScorer;
import net.chesstango.search.sorters.scores.RecaptureScorer;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveSorterInteriorBuilder extends AbstractSelMoveSorterBuilder {
    private final SelNodeMoveSorter selNodeMoveSorter;
    private DebugMoveSorter debugMoveSorter;


    private final DefaultScorer defaultScorer;
    private PrincipalVariationMoveScorer principalVariationMoveScorer;
    private TranspositionHeadMoveScorer transpositionHeadMoveScorer;
    private TranspositionTailMoveScorer transpositionTailMoveScorer;
    private PromotionScorer promotionScorer;
    private RecaptureScorer recaptureScorer;
    private MvvLvaScorer mvvLvaScorer;

    private boolean withIterativeDeepening;
    private boolean withDebugSearchTree;
    private boolean withKillerMove;
    private boolean transpositionHeadMoveSorter;
    private boolean transpositionTailMoveSorter;
    private boolean withRecaptureSorter;
    private boolean withMvvLvaSorter;
    private boolean withPromotionSorter;
    private boolean withGameEvaluatorCache;

    public MoveSorterInteriorBuilder() {
        this.selNodeMoveSorter = new SelNodeMoveSorter();
        this.defaultScorer = new DefaultScorer();
    }

    @Override
    public MoveSorterInteriorBuilder withIterativeDeepening() {
        this.withIterativeDeepening = true;
        return this;
    }

    @Override
    public MoveSorterInteriorBuilder withDebugSearchTree() {
        this.withDebugSearchTree = true;
        return this;
    }

    public MoveSorterInteriorBuilder withGameEvaluatorCache() {
        this.withGameEvaluatorCache = true;
        return this;
    }

    public MoveSorterInteriorBuilder transpositionHeadMoveSorter() {
        this.transpositionHeadMoveSorter = true;
        return this;
    }

    public MoveSorterInteriorBuilder transpositionTailMoveSorter() {
        this.transpositionTailMoveSorter = true;
        return this;
    }

    public MoveSorterInteriorBuilder withKillerMove() {
        this.withKillerMove = true;
        return this;
    }

    public MoveSorterInteriorBuilder withRecaptureSorter() {
        this.withRecaptureSorter = true;
        return this;
    }

    public MoveSorterInteriorBuilder withMvvLvaSorter() {
        this.withMvvLvaSorter = true;
        return this;
    }

    public MoveSorterInteriorBuilder withPromotionSorter() {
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
