package net.chesstango.search.builders.sorters;

import net.chesstango.search.alphabeta.evalcache.comparators.EvaluatorCacheComparator;
import net.chesstango.search.alphabeta.killermoves.comparators.KillerMoveComparator;
import net.chesstango.search.alphabeta.pv.comparators.PrincipalVariationComparator;
import net.chesstango.search.alphabeta.transposition.comparators.TranspositionHeadMoveComparator;
import net.chesstango.search.alphabeta.transposition.comparators.TranspositionTailMoveComparator;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.NodeMoveSorter;
import net.chesstango.search.sorters.comparators.*;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveSorterInteriorBuilder extends AbstractMoveSorterBuilder {
    private final NodeMoveSorter nodeMoveSorter;
    private final QuietComparator quietComparator;
    private final DefaultMoveComparator defaultMoveComparator;
    private TranspositionHeadMoveComparator transpositionHeadMoveComparator;
    private TranspositionTailMoveComparator transpositionTailMoveComparator;
    private DebugMoveSorter debugMoveSorter;
    private EvaluatorCacheComparator evaluatorCacheComparator;
    private RecaptureMoveComparator recaptureMoveComparator;
    private KillerMoveComparator killerMoveComparator;
    private MvvLvaComparator mvvLvaComparator;
    private PromotionComparator promotionComparator;
    private PrincipalVariationComparator principalVariationComparator;

    private boolean withIterativeDeepening;
    private boolean withTranspositionTable;
    private boolean withDebugSearchTree;
    private boolean withKillerMove;
    private boolean withRecaptureSorter;
    private boolean withMvvLvaSorter;
    private boolean withPromotionSorter;
    private boolean withGameEvaluatorCache;

    public MoveSorterInteriorBuilder() {
        this.nodeMoveSorter = new NodeMoveSorter();
        this.quietComparator = new QuietComparator();
        this.defaultMoveComparator = new DefaultMoveComparator();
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

        if (withKillerMove) {
            killerMoveComparator = new KillerMoveComparator();
        }

        if (withRecaptureSorter) {
            recaptureMoveComparator = new RecaptureMoveComparator();
        }

        if (withMvvLvaSorter) {
            mvvLvaComparator = new MvvLvaComparator();
        }

        if (withPromotionSorter) {
            promotionComparator = new PromotionComparator();
        }
    }

    @Override
    protected void setupListeners() {
        listenerMediator.add(nodeMoveSorter);
        listenerMediator.add(quietComparator);

        if (transpositionHeadMoveComparator != null) {
            listenerMediator.add(transpositionHeadMoveComparator);
            nodeMoveSorter.addSortListener(transpositionHeadMoveComparator);
        }

        if (transpositionTailMoveComparator != null) {
            listenerMediator.add(transpositionTailMoveComparator);
        }

        if (principalVariationComparator != null) {
            listenerMediator.add(principalVariationComparator);
            nodeMoveSorter.addSortListener(principalVariationComparator);
        }

        if (recaptureMoveComparator != null) {
            listenerMediator.add(recaptureMoveComparator);
            nodeMoveSorter.addSortListener(recaptureMoveComparator);
        }

        if (evaluatorCacheComparator != null) {
            listenerMediator.add(evaluatorCacheComparator);
            nodeMoveSorter.addSortListener(evaluatorCacheComparator);
        }

        if (debugMoveSorter != null) {
            listenerMediator.add(debugMoveSorter);
        }

        if (killerMoveComparator != null) {
            listenerMediator.add(killerMoveComparator);
            nodeMoveSorter.addSortListener(killerMoveComparator);
        }

        if (promotionComparator != null) {
            listenerMediator.add(promotionComparator);
        }
    }

    @Override
    protected void link() {
        nodeMoveSorter.setMoveComparator(createComparatorChain());
    }

    @Override
    protected MoveSorter buildSorterChain() {
        List<MoveSorter> chain = new LinkedList<>();

        if (debugMoveSorter != null) {
            chain.add(debugMoveSorter);
        }

        chain.add(nodeMoveSorter);

        return linkMoveSorterChain(chain);
    }


    private MoveComparator createComparatorChain() {
        List<MoveComparator> chain = new LinkedList<>();

        if (principalVariationComparator != null) {
            chain.add(principalVariationComparator);
        }

        if (withTranspositionTable) {
            chain.add(transpositionHeadMoveComparator);
            chain.add(transpositionTailMoveComparator);
        }

        MoveComparator chainTail = buildChainTail();
        quietComparator.setNoQuietNext(buildNoQuietNext(chainTail));
        quietComparator.setQuietNext(buildQuietNext(chainTail));

        chain.add(quietComparator);

        return linkMoveComparatorChain(chain);
    }


    private MoveComparator buildNoQuietNext(MoveComparator chainTail) {
        List<MoveComparator> chain = new LinkedList<>();

        if (promotionComparator != null) {
            chain.add(promotionComparator);
        }

        if (recaptureMoveComparator != null) {
            chain.add(recaptureMoveComparator);
        }

        if (mvvLvaComparator != null) {
            chain.add(mvvLvaComparator);
        }

        chain.add(chainTail);

        return linkMoveComparatorChain(chain);
    }

    private MoveComparator buildQuietNext(MoveComparator chainTail) {
        List<MoveComparator> chain = new LinkedList<>();

        if (killerMoveComparator != null) {
            chain.add(killerMoveComparator);
        }

        chain.add(chainTail);

        return linkMoveComparatorChain(chain);
    }

    private MoveComparator buildChainTail() {
        List<MoveComparator> chain = new LinkedList<>();

        if (evaluatorCacheComparator != null) {
            chain.add(evaluatorCacheComparator);
        }

        chain.add(defaultMoveComparator);

        return linkMoveComparatorChain(chain);
    }
}
