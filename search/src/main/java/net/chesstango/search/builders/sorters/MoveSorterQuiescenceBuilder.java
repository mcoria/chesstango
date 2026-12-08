package net.chesstango.search.builders.sorters;

import net.chesstango.search.alphabeta.pv.score.PrincipalMoveScore;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.SelNodeMoveSorter;
import net.chesstango.search.sorters.score.MoveScorer;
import net.chesstango.search.sorters.score.MvvLvaScorer;
import net.chesstango.search.sorters.score.NullMoveScore;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveSorterQuiescenceBuilder extends AbstractSelMoveSorterBuilder {
    private final SelNodeMoveSorter selNodeMoveSorter;

    private DebugMoveSorter debugMoveSorter;

    private final NullMoveScore nullMoveScore;
    private PrincipalMoveScore principalMoveScore;
    private MvvLvaScorer mvvLvaScorer;

    private boolean withIterativeDeepening;
    private boolean withTranspositionTable;
    private boolean withDebugSearchTree;
    private boolean withRecaptureSorter;
    private boolean withMvvLva;
    private boolean withGameEvaluatorCache;

    public MoveSorterQuiescenceBuilder() {
        this.selNodeMoveSorter = new SelNodeMoveSorter(move -> !move.isQuiet());
        this.nullMoveScore = new NullMoveScore();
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
        if (withDebugSearchTree) {
            debugMoveSorter = new DebugMoveSorter();
        }

        if (withIterativeDeepening) {
            principalMoveScore = new PrincipalMoveScore();
        }

        if (withMvvLva) {
            mvvLvaScorer = new MvvLvaScorer();
        }

        /*
        defaultMoveComparator = new DefaultMoveComparator();

        if (withTranspositionTable) {
            transpositionHeadMoveComparator = new TranspositionHeadMoveComparator();
            transpositionTailMoveComparator = new TranspositionTailMoveComparator();
        }

        if (withGameEvaluatorCache) {
            evaluatorCacheComparator = new EvaluatorCacheComparator();
        }

        if (withRecaptureSorter) {
            recaptureMoveComparator = new RecaptureMoveComparator();
        }

        promotionComparator = new PromotionComparator();
        */
    }

    @Override
    protected void setupListeners() {
        listenerMediator.add(selNodeMoveSorter);

        if (debugMoveSorter != null) {
            listenerMediator.add(debugMoveSorter);
        }

        if (principalMoveScore != null) {
            listenerMediator.add(principalMoveScore);
            selNodeMoveSorter.addSortListener(principalMoveScore);
        }

        /*
        if (transpositionHeadMoveComparator != null) {
            listenerMediator.add(transpositionHeadMoveComparator);
            selNodeMoveSorter.addSortListener(transpositionHeadMoveComparator);
        }

        if (transpositionTailMoveComparator != null) {
            listenerMediator.add(transpositionTailMoveComparator);
        }

        if (recaptureMoveComparator != null) {
            listenerMediator.add(recaptureMoveComparator);
            selNodeMoveSorter.addSortListener(recaptureMoveComparator);
        }

        if (evaluatorCacheComparator != null) {
            listenerMediator.add(evaluatorCacheComparator);
            selNodeMoveSorter.addSortListener(evaluatorCacheComparator);
        }

         */
    }

    @Override
    protected void link() {
        selNodeMoveSorter.setMoveScorer(createMoveScorerChain());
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


        if (principalMoveScore != null) {
            chain.add(principalMoveScore);
        }

        if (mvvLvaScorer != null) {
            chain.add(mvvLvaScorer);
        }

        /*

        if (withTranspositionTable) {
            chain.add(transpositionHeadMoveComparator);
            chain.add(transpositionTailMoveComparator);
        }

        chain.add(promotionComparator);

        if (recaptureMoveComparator != null) {
            chain.add(recaptureMoveComparator);
        }

        if (evaluatorCacheComparator != null) {
            chain.add(evaluatorCacheComparator);
        }
         */

        chain.add(nullMoveScore);

        return linkMoveScorerChain(chain);
    }
}
