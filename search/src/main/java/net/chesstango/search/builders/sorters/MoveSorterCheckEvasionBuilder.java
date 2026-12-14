package net.chesstango.search.builders.sorters;

import net.chesstango.search.alphabeta.pv.scores.PrincipalVariationMoveScorer;
import net.chesstango.search.alphabeta.transposition.score.TranspositionHeadMoveScorer;
import net.chesstango.search.alphabeta.transposition.score.TranspositionTailMoveScorer;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.SelNodeMoveSorter;
import net.chesstango.search.sorters.scores.DefaultScorer;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveSorterCheckEvasionBuilder extends AbstractSelMoveSorterBuilder {
    private final SelNodeMoveSorter selNodeMoveSorter;
    private DebugMoveSorter debugMoveSorter;

    private final DefaultScorer defaultScorer;
    private PrincipalVariationMoveScorer principalVariationMoveScorer;
    private TranspositionHeadMoveScorer transpositionHeadMoveScorer;
    private TranspositionTailMoveScorer transpositionTailMoveScorer;

    private boolean withIterativeDeepening;
    private boolean withDebugSearchTree;
    private boolean withTranspositionHeadMoveSorter;
    private boolean withTranspositionTailMoveSorter;

    public MoveSorterCheckEvasionBuilder() {
        this.selNodeMoveSorter = new SelNodeMoveSorter();
        this.defaultScorer = new DefaultScorer();
    }

    @Override
    public MoveSorterCheckEvasionBuilder withIterativeDeepening() {
        this.withIterativeDeepening = true;
        return this;
    }

    @Override
    public MoveSorterCheckEvasionBuilder withDebugSearchTree() {
        this.withDebugSearchTree = true;
        return this;
    }

    public MoveSorterCheckEvasionBuilder withTranspositionHeadMoveSorter() {
        this.withTranspositionHeadMoveSorter = true;
        return this;
    }

    public MoveSorterCheckEvasionBuilder withTranspositionTailMoveSorter() {
        this.withTranspositionTailMoveSorter = true;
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

        if (withTranspositionHeadMoveSorter) {
            transpositionHeadMoveScorer = new TranspositionHeadMoveScorer();
        }

        if (withTranspositionTailMoveSorter) {
            transpositionTailMoveScorer = new TranspositionTailMoveScorer();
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
