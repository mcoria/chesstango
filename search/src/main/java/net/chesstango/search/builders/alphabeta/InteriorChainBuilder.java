package net.chesstango.search.builders.alphabeta;


import net.chesstango.search.ListenerMediator;
import net.chesstango.search.builders.sorters.MoveSorterInteriorBuilder;
import net.chesstango.search.alphabeta.AlphaBetaFilter;
import net.chesstango.search.alphabeta.core.filters.AlphaBeta;
import net.chesstango.search.alphabeta.core.filters.AlphaBetaFlowControl;
import net.chesstango.search.alphabeta.debug.filters.DebugFilter;
import net.chesstango.search.alphabeta.debug.model.NodeTopology;
import net.chesstango.search.alphabeta.killermoves.filters.KillerMoveTracker;
import net.chesstango.search.alphabeta.pv.filters.ExtendPV;
import net.chesstango.search.alphabeta.pv.filters.PropagatePV;
import net.chesstango.search.alphabeta.statistics.node.filters.InteriorNodeExpected;
import net.chesstango.search.alphabeta.statistics.node.filters.InteriorNodeVisited;
import net.chesstango.search.alphabeta.statistics.sorter.SorterCounters;
import net.chesstango.search.alphabeta.statistics.sorter.filters.InteriorNodeSorterPost;
import net.chesstango.search.alphabeta.statistics.sorter.filters.InteriorNodeSorterPre;
import net.chesstango.search.alphabeta.transposition.filters.TranspositionTableInterior;
import net.chesstango.search.alphabeta.zobrist.filters.ZobristTracker;
import net.chesstango.search.sorters.MoveSorter;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class InteriorChainBuilder extends AbstractChainBuilder {
    private final AlphaBeta alphaBeta;
    private final MoveSorterInteriorBuilder moveSorterBuilder;
    private TranspositionTableInterior transpositionTableInterior;
    private ZobristTracker zobristTracker;
    private AlphaBetaFlowControl alphaBetaFlowControl;
    private DebugFilter debugFilter;
    private ExtendPV extendPV;
    private PropagatePV propagatePV;
    private KillerMoveTracker killerMoveTracker;
    private MoveSorter moveSorter;

    /**
     * Statistics
     */
    private InteriorNodeVisited interiorNodeVisited;
    private InteriorNodeExpected interiorNodeExpected;
    private InteriorNodeSorterPre interiorNodeSorterPre;
    private InteriorNodeSorterPost interiorNodeSorterPost;
    private SorterCounters sorterCounters;


    private boolean withStatistics;
    private boolean withZobristTracker;
    private boolean withTranspositionTable;
    private boolean withDebugSearchTree;
    private boolean withKillerMoveSorter;

    public InteriorChainBuilder() {
        alphaBeta = new AlphaBeta();
        moveSorterBuilder = new MoveSorterInteriorBuilder();
    }

    public InteriorChainBuilder withIterativeDeepening() {
        moveSorterBuilder.withIterativeDeepening();
        return this;
    }

    public InteriorChainBuilder withAlphaBetaFlowControl(AlphaBetaFlowControl alphaBetaFlowControl) {
        this.alphaBetaFlowControl = alphaBetaFlowControl;
        return this;
    }

    public InteriorChainBuilder withSmartListenerMediator(ListenerMediator listenerMediator) {
        this.moveSorterBuilder.withSmartListenerMediator(listenerMediator);
        this.listenerMediator = listenerMediator;
        return this;
    }

    public InteriorChainBuilder withStatistics() {
        this.withStatistics = true;
        return this;
    }

    public InteriorChainBuilder withTranspositionTable() {
        this.withTranspositionTable = true;
        return this;
    }

    public InteriorChainBuilder transpositionHeadMoveSorter() {
        if (!withTranspositionTable) {
            throw new RuntimeException("You must enable TranspositionTable first");
        }
        moveSorterBuilder.transpositionHeadMoveSorter();
        return this;
    }

    public InteriorChainBuilder transpositionTailMoveSorter() {
        if (!withTranspositionTable) {
            throw new RuntimeException("You must enable TranspositionTable first");
        }
        moveSorterBuilder.transpositionTailMoveSorter();
        return this;
    }

    public InteriorChainBuilder withZobristTracker() {
        this.withZobristTracker = true;
        return this;
    }

    public InteriorChainBuilder withDebugSearchTree() {
        moveSorterBuilder.withDebugSearchTree();
        this.withDebugSearchTree = true;
        return this;
    }

    public InteriorChainBuilder withGameEvaluatorCacheSorter() {
        moveSorterBuilder.withGameEvaluatorCache();
        return this;
    }

    public InteriorChainBuilder withKillerMoveSorter() {
        withKillerMoveSorter = true;
        moveSorterBuilder.withKillerMove();
        return this;
    }

    public InteriorChainBuilder withRecaptureSorter() {
        moveSorterBuilder.withRecaptureSorter();
        return this;
    }

    public InteriorChainBuilder withMvvLvaSorter() {
        moveSorterBuilder.withMvvLvaSorter();
        return this;
    }

    public InteriorChainBuilder withPromotionSorter() {
        moveSorterBuilder.withPromotionSorter();
        return this;
    }

    @Override
    protected void buildObjects() {
        extendPV = new ExtendPV();
        propagatePV = new PropagatePV();

        if (withStatistics) {
            interiorNodeVisited = new InteriorNodeVisited();
            interiorNodeExpected = new InteriorNodeExpected();
            interiorNodeSorterPre = new InteriorNodeSorterPre();
            interiorNodeSorterPost = new InteriorNodeSorterPost();
            sorterCounters = new SorterCounters();
        }

        if (withTranspositionTable) {
            transpositionTableInterior = new TranspositionTableInterior();
        }

        if (withZobristTracker) {
            zobristTracker = new ZobristTracker();
        }

        if (withDebugSearchTree) {
            debugFilter = new DebugFilter(NodeTopology.INTERIOR);
        }

        if (withKillerMoveSorter) {
            killerMoveTracker = new KillerMoveTracker();
        }

        moveSorter = moveSorterBuilder.build();
    }

    @Override
    protected void setupListenerMediator() {
        listenerMediator.add(alphaBeta);

        if (interiorNodeVisited != null) {
            listenerMediator.add(interiorNodeVisited);
        }

        if (interiorNodeExpected != null) {
            listenerMediator.add(interiorNodeExpected);
        }

        if (interiorNodeSorterPre != null) {
            listenerMediator.add(interiorNodeSorterPre);
        }

        if (interiorNodeSorterPost != null) {
            listenerMediator.add(interiorNodeSorterPost);
        }

        if (sorterCounters != null) {
            listenerMediator.add(sorterCounters);
        }

        if (zobristTracker != null) {
            listenerMediator.add(zobristTracker);
        }

        if (transpositionTableInterior != null) {
            listenerMediator.add(transpositionTableInterior);
        }

        if (debugFilter != null) {
            listenerMediator.add(debugFilter);
        }

        if (extendPV != null) {
            listenerMediator.add(extendPV);
        }

        if (propagatePV != null) {
            listenerMediator.add(propagatePV);
        }

        if (killerMoveTracker != null) {
            listenerMediator.add(killerMoveTracker);
        }
    }

    @Override
    public void link() {
        alphaBeta.setMoveSorter(moveSorter);

        if (withStatistics) {
            interiorNodeSorterPre.setSorterCounters(sorterCounters);
            interiorNodeSorterPost.setSorterCounters(sorterCounters);
        }
    }

    @Override
    protected AlphaBetaFilter buildAlphaBetaChain() {
        List<AlphaBetaFilter> chain = new LinkedList<>();

        if (debugFilter != null) {
            chain.add(debugFilter);
        }

        if (extendPV != null) {
            chain.add(extendPV);
        }

        if (zobristTracker != null) {
            chain.add(zobristTracker);
        }

        if (interiorNodeVisited != null) {
            chain.add(interiorNodeVisited);
        }

        if (transpositionTableInterior != null) {
            chain.add(transpositionTableInterior);
        }

        // Debe ir despues de TT para que contabilice expected correctamente
        if (interiorNodeExpected != null) {
            chain.add(interiorNodeExpected);
        }

        if (interiorNodeSorterPre != null) {
            chain.add(interiorNodeSorterPre);
        }

        chain.add(alphaBeta);

        if (interiorNodeSorterPost != null) {
            chain.add(interiorNodeSorterPost);
        }

        if (propagatePV != null) {
            chain.add(propagatePV);
        }

        if (killerMoveTracker != null) {
            chain.add(killerMoveTracker);
        }

        chain.add(alphaBetaFlowControl);

        return createChain(chain);
    }
}
