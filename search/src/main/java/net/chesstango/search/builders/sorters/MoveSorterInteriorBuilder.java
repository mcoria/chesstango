package net.chesstango.search.builders.sorters;

import net.chesstango.search.alphabeta.evalcache.scores.EvaluatorCacheScorer;
import net.chesstango.search.alphabeta.killermoves.scores.KillerMoveScorer;
import net.chesstango.search.alphabeta.pv.scores.PrincipalVariationMoveScorer;
import net.chesstango.search.alphabeta.transposition.score.TranspositionHeadMoveScorer;
import net.chesstango.search.alphabeta.transposition.score.TranspositionTailMoveScorer;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.SelNodeMoveSorter;
import net.chesstango.search.sorters.scores.DefaultScorer;
import net.chesstango.search.sorters.scores.NoQuietScorer;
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
    private final NoQuietScorer noQuietScorer;
    private PrincipalVariationMoveScorer principalVariationMoveScorer;
    private TranspositionHeadMoveScorer transpositionHeadMoveScorer;
    private TranspositionTailMoveScorer transpositionTailMoveScorer;
    private EvaluatorCacheScorer evaluatorCacheScorer;
    private RecaptureScorer recaptureScorer;
    private KillerMoveScorer killerMoveScorer;

    private boolean withIterativeDeepening;
    private boolean withDebugSearchTree;
    private boolean withKillerMoveSorter;
    private boolean withTranspositionHeadMoveSorter;
    private boolean withTranspositionTailMoveSorter;
    private boolean withRecaptureSorter;
    private boolean withGameEvaluatorCache;

    public MoveSorterInteriorBuilder() {
        this.selNodeMoveSorter = new SelNodeMoveSorter();
        this.defaultScorer = new DefaultScorer();
        this.noQuietScorer = new NoQuietScorer();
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

    public MoveSorterInteriorBuilder withTranspositionHeadMoveSorter() {
        this.withTranspositionHeadMoveSorter = true;
        return this;
    }

    public MoveSorterInteriorBuilder withTranspositionTailMoveSorter() {
        this.withTranspositionTailMoveSorter = true;
        return this;
    }

    public MoveSorterInteriorBuilder withKillerMoveSorter() {
        this.withKillerMoveSorter = true;
        return this;
    }

    public MoveSorterInteriorBuilder withRecaptureSorter() {
        this.withRecaptureSorter = true;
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

        if (withTranspositionHeadMoveSorter) {
            transpositionHeadMoveScorer = new TranspositionHeadMoveScorer();
        }

        if (withTranspositionTailMoveSorter) {
            transpositionTailMoveScorer = new TranspositionTailMoveScorer();
        }

        if (withGameEvaluatorCache) {
            evaluatorCacheScorer = new EvaluatorCacheScorer();
        }

        if (withRecaptureSorter) {
            recaptureScorer = new RecaptureScorer();
        }

        if (withKillerMoveSorter) {
            killerMoveScorer = new KillerMoveScorer();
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

        if (evaluatorCacheScorer != null) {
            listenerMediator.add(evaluatorCacheScorer);
        }

        if (recaptureScorer != null) {
            listenerMediator.add(recaptureScorer);
        }

        if (killerMoveScorer != null) {
            listenerMediator.add(killerMoveScorer);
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

        selNodeMoveSorter.add(noQuietScorer);

        if (recaptureScorer != null) {
            selNodeMoveSorter.add(recaptureScorer);
        }

        if (killerMoveScorer != null) {
            selNodeMoveSorter.add(killerMoveScorer);
        }

        if (evaluatorCacheScorer != null) {
            selNodeMoveSorter.add(evaluatorCacheScorer);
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
