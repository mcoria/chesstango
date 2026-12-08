package net.chesstango.search.builders.sorters;

import net.chesstango.search.alphabeta.pv.score.PrincipalMoveScore;
import net.chesstango.search.alphabeta.transposition.score.TranspositionHeadMoveScorer;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.SelNodeMoveSorter;
import net.chesstango.search.sorters.score.*;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveSorterInteriorBuilder extends AbstractSelMoveSorterBuilder {
    private final SelNodeMoveSorter selNodeMoveSorter;
    private DebugMoveSorter debugMoveSorter;


    private final NullMoveScorer nullMoveScorer;
    private PrincipalMoveScore principalMoveScore;
    private TranspositionHeadMoveScorer transpositionHeadMoveScorer;
    private PromotionScorer promotionScorer;
    private RecaptureScorer recaptureScorer;
    private MvvLvaScorer mvvLvaScorer;

    private boolean withIterativeDeepening;
    private boolean withTranspositionTable;
    private boolean withDebugSearchTree;
    private boolean withKillerMove;
    private boolean withRecaptureSorter;
    private boolean withMvvLvaSorter;
    private boolean withPromotionSorter;
    private boolean withGameEvaluatorCache;

    public MoveSorterInteriorBuilder() {
        this.selNodeMoveSorter = new SelNodeMoveSorter();
        this.nullMoveScorer = new NullMoveScorer();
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

    public MoveSorterInteriorBuilder withTranspositionTable() {
        this.withTranspositionTable = true;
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
            principalMoveScore = new PrincipalMoveScore();
        }

        if (withTranspositionTable) {
            transpositionHeadMoveScorer = new TranspositionHeadMoveScorer();
            //transpositionTailMoveComparator = new TranspositionTailMoveComparator();
        }

        if (withPromotionSorter) {
            promotionScorer = new PromotionScorer();
        }

        if (withRecaptureSorter) {
            recaptureScorer = new RecaptureScorer();
        }

        if (withMvvLvaSorter) {
            mvvLvaScorer = new MvvLvaScorer();
        }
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

        if (transpositionHeadMoveScorer != null) {
            listenerMediator.add(transpositionHeadMoveScorer);
            selNodeMoveSorter.addSortListener(transpositionHeadMoveScorer);
        }

        if (promotionScorer != null) {
            listenerMediator.add(promotionScorer);
        }

        if (recaptureScorer != null) {
            listenerMediator.add(recaptureScorer);
            selNodeMoveSorter.addSortListener(recaptureScorer);
        }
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

        if (transpositionHeadMoveScorer != null) {
            chain.add(transpositionHeadMoveScorer);
        }

        if (promotionScorer != null) {
            chain.add(promotionScorer);
        }

        if (recaptureScorer != null) {
            chain.add(recaptureScorer);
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

        if (evaluatorCacheComparator != null) {
            chain.add(evaluatorCacheComparator);
        }
         */

        chain.add(nullMoveScorer);

        return linkMoveScorerChain(chain);
    }
}
