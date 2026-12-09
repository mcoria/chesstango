package net.chesstango.search.builders;


import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.containers.MoveToHashMap;
import net.chesstango.evaluation.Evaluator;
import net.chesstango.search.IterativeDeepening;
import net.chesstango.search.ListenerMediator;
import net.chesstango.search.NoIterativeDeepening;
import net.chesstango.search.Search;
import net.chesstango.search.alphabeta.AlphaBetaFilter;
import net.chesstango.search.alphabeta.SearchByDepthImp;
import net.chesstango.search.alphabeta.core.filters.AlphaBetaFlowControl;
import net.chesstango.search.alphabeta.core.listeners.SetSearchTimers;
import net.chesstango.search.alphabeta.core.visitors.LinkBestMovesArray;
import net.chesstango.search.alphabeta.debug.DebugNodeTracker;
import net.chesstango.search.alphabeta.debug.DebugNodeTrap;
import net.chesstango.search.alphabeta.debug.iterators.PrintHtmlDebugHandler;
import net.chesstango.search.alphabeta.debug.visitors.LinkDebugNodeTrapVisitor;
import net.chesstango.search.alphabeta.debug.visitors.LinkSearchTrackerVisitor;
import net.chesstango.search.alphabeta.egtb.EndGameTableBaseNull;
import net.chesstango.search.alphabeta.egtb.liteners.SetGameToEndGameTableBase;
import net.chesstango.search.alphabeta.egtb.visitors.LinkEndGameTableBaseVisitor;
import net.chesstango.search.alphabeta.pv.model.PVTable;
import net.chesstango.search.alphabeta.pv.visitors.LinkTrianglePVVisitor;
import net.chesstango.search.alphabeta.statistics.game.DepthCollector;
import net.chesstango.search.alphabeta.statistics.game.GameCountersCollector;
import net.chesstango.search.alphabeta.statistics.node.NodeCounters;
import net.chesstango.search.alphabeta.statistics.node.visitors.LinkNodeCountersVisitor;
import net.chesstango.search.alphabeta.zobrist.listeners.SetZobristMemory;
import net.chesstango.search.builders.alphabeta.*;
import net.chesstango.search.sorters.visitors.LinkMoveToHashMap;

import static net.chesstango.search.alphabeta.Constants.*;

/**
 * @author Mauricio Corias
 */
public class AlphaBetaBuilder {

    private final SetSearchTimers setSearchTimers;
    private final RootChainBuilder rootChainBuilder;
    private final InteriorChainBuilder interiorChainBuilder;
    private final TerminalChainBuilder terminalChainBuilder;

    private final LoopChainBuilder loopChainBuilder;
    private final QuiescenceChainBuilder quiescenceChainBuilder;
    private final LeafChainBuilder leafChainBuilder;
    private final CheckEvasionChainBuilder checkEvasionChainBuilder;
    private final TranspositionTableBuilder transpositionTableBuilder;
    private final KillerMoveBuilder killerMoveBuilder;
    private final EvaluationBuilder evaluationBuilder;
    private final EgtbChainBuilder egtbChainBuilder;
    private final EvaluationCacheBuilder evaluatorCacheBuilder;

    private final SetGameToEndGameTableBase setGameToEndGameTableBase;

    private final SearchByDepthImp searchByDepthImp;
    private final ListenerMediator listenerMediator;
    private final AlphaBetaFlowControl alphaBetaFlowControl;

    private NodeCounters nodeCounters;
    private GameCountersCollector gameCounters;
    private DepthCollector depthCollector;
    private SetZobristMemory setZobristMemory;
    private PrintHtmlDebugHandler printHtmlDebugHandler;

    private DebugNodeTrap debugNodeTrap;
    private DebugNodeTracker debugNodeTracker;

    private boolean withIterativeDeepening;
    private boolean withStatistics;
    private boolean withTranspositionTable;
    private boolean withZobristTracker;
    private boolean withQuiescence;
    private boolean withCheckEvasion;
    private boolean withDebugSearchTree;
    private boolean withKillerMoveSorter;
    private boolean withGameEvaluatorCache;

    private Search search;

    public AlphaBetaBuilder() {
        rootChainBuilder = new RootChainBuilder();
        interiorChainBuilder = new InteriorChainBuilder();

        quiescenceChainBuilder = new QuiescenceChainBuilder();
        checkEvasionChainBuilder = new CheckEvasionChainBuilder();
        transpositionTableBuilder = new TranspositionTableBuilder();
        killerMoveBuilder = new KillerMoveBuilder();
        evaluationBuilder = new EvaluationBuilder();
        evaluatorCacheBuilder = new EvaluationCacheBuilder();

        searchByDepthImp = new SearchByDepthImp();
        listenerMediator = new ListenerMediator();
        alphaBetaFlowControl = new AlphaBetaFlowControl();

        setSearchTimers = new SetSearchTimers();

        terminalChainBuilder = new TerminalChainBuilder();

        leafChainBuilder = new LeafChainBuilder();

        loopChainBuilder = new LoopChainBuilder();

        egtbChainBuilder = new EgtbChainBuilder();

        setGameToEndGameTableBase = new SetGameToEndGameTableBase();
    }

    public AlphaBetaBuilder withIterativeDeepening() {
        withIterativeDeepening = true;
        rootChainBuilder.withIterativeDeepening();
        interiorChainBuilder.withIterativeDeepening();
        quiescenceChainBuilder.withIterativeDeepening();
        return this;
    }


    public AlphaBetaBuilder withGameEvaluator(Evaluator evaluator) {
        evaluationBuilder.withGameEvaluator(evaluator);
        return this;
    }

    public AlphaBetaBuilder withGameEvaluatorCache() {
        evaluationBuilder.withGameEvaluatorCache();
        withGameEvaluatorCache = true;
        return this;
    }

    public AlphaBetaBuilder withGameEvaluatorCacheHashSize(int hashSizeKB) {
        if (!withGameEvaluatorCache) {
            throw new RuntimeException("You must enable GameEvaluatorCache first");
        }
        evaluatorCacheBuilder.withHashSize(hashSizeKB);
        return this;
    }

    public AlphaBetaBuilder withGameEvaluatorCacheSorter() {
        if (!withGameEvaluatorCache) {
            throw new RuntimeException("You must enable GameEvaluatorCache first");
        }
        interiorChainBuilder.withGameEvaluatorCacheSorter();
        quiescenceChainBuilder.withGameEvaluatorCacheSorter();
        return this;
    }


    public AlphaBetaBuilder withQuiescence() {
        withQuiescence = true;
        return this;
    }

    public AlphaBetaBuilder withDeltaPruning() {
        if (!withQuiescence) {
            throw new RuntimeException("You must enable Quiescence first");
        }
        quiescenceChainBuilder.withDeltaPruning();
        return this;
    }

    public AlphaBetaBuilder withCheckEvasion() {
        withCheckEvasion = true;
        return this;
    }

    public AlphaBetaBuilder withStatistics() {
        withStatistics = true;
        rootChainBuilder.withStatistics();
        interiorChainBuilder.withStatistics();
        quiescenceChainBuilder.withStatistics();
        checkEvasionChainBuilder.withStatistics();
        transpositionTableBuilder.withStatistics();
        evaluationBuilder.withStatistics();
        evaluatorCacheBuilder.withStatistics();
        terminalChainBuilder.withStatistics();
        leafChainBuilder.withStatistics();
        loopChainBuilder.withStatistics();
        egtbChainBuilder.withStatistics();
        return this;
    }

    public AlphaBetaBuilder withTranspositionTable() {
        rootChainBuilder.withTranspositionTable();
        interiorChainBuilder.withTranspositionTable();

        quiescenceChainBuilder.withTranspositionTable();
        checkEvasionChainBuilder.withTranspositionTable();

        withTranspositionTable = true;
        return this;
    }

    public AlphaBetaBuilder withTranspositionHashSize(int hashSizeKB) {
        if (!withTranspositionTable) {
            throw new RuntimeException("You must enable TranspositionTable first");
        }
        transpositionTableBuilder.withHashSize(hashSizeKB);
        return this;
    }


    public AlphaBetaBuilder withTranspositionStaleAge(int staleAge) {
        if (!withTranspositionTable) {
            throw new RuntimeException("You must enable TranspositionTable first");
        }
        transpositionTableBuilder.withStaleAge(staleAge);
        return this;
    }


    public AlphaBetaBuilder transpositionHeadMoveSorter() {
        if (!withTranspositionTable) {
            throw new RuntimeException("You must enable TranspositionTable first");
        }
        interiorChainBuilder.transpositionHeadMoveSorter();
        quiescenceChainBuilder.transpositionHeadMoveSorter();
        return this;
    }

    public AlphaBetaBuilder transpositionTailMoveSorter() {
        if (!withTranspositionTable) {
            throw new RuntimeException("You must enable TranspositionTable first");
        }
        interiorChainBuilder.transpositionTailMoveSorter();
        quiescenceChainBuilder.transpositionTailMoveSorter();
        return this;
    }

    public AlphaBetaBuilder withStopProcessingCatch() {
        rootChainBuilder.withStopProcessingCatch();
        return this;
    }

    public AlphaBetaBuilder withTrackEvaluations() {
        evaluationBuilder.withTrackEvaluations();
        return this;
    }

    public AlphaBetaBuilder withZobristTracker() {
        withZobristTracker = true;

        rootChainBuilder.withZobristTracker();
        interiorChainBuilder.withZobristTracker();
        terminalChainBuilder.withZobristTracker();
        loopChainBuilder.withZobristTracker();

        quiescenceChainBuilder.withZobristTracker();
        //checkEvasionChainBuilder.withZobristTracker();
        return this;
    }

    public AlphaBetaBuilder withAspirationWindows() {
        rootChainBuilder.withAspirationWindows();
        return this;
    }

    public AlphaBetaBuilder withKillerMoveSorter() {
        interiorChainBuilder.withKillerMoveSorter();
        withKillerMoveSorter = true;
        return this;
    }

    public AlphaBetaBuilder withRecaptureSorter() {
        interiorChainBuilder.withRecaptureSorter();
        quiescenceChainBuilder.withRecaptureSorter();
        return this;
    }

    public AlphaBetaBuilder withMvvLvaSorter() {
        interiorChainBuilder.withMvvLvaSorter();
        quiescenceChainBuilder.withMvvLvaSorter();
        return this;
    }

    public AlphaBetaBuilder withPromotionSorter() {
        interiorChainBuilder.withPromotionSorter();
        quiescenceChainBuilder.withPromotionSorter();
        return this;
    }

    public AlphaBetaBuilder withDebugNodeTrap(DebugNodeTrap debugNodeTrap) {
        if (!withDebugSearchTree) {
            throw new RuntimeException("You must enable DebugSearchTree first");
        }
        this.debugNodeTrap = debugNodeTrap;
        return this;
    }

    public AlphaBetaBuilder withDebugSearchTree() {
        rootChainBuilder.withDebugSearchTree();
        interiorChainBuilder.withDebugSearchTree();
        terminalChainBuilder.withDebugSearchTree();
        loopChainBuilder.withDebugSearchTree();
        leafChainBuilder.withDebugSearchTree();
        egtbChainBuilder.withDebugSearchTree();
        transpositionTableBuilder.withDebugSearchTree();
        killerMoveBuilder.withDebugSearchTree();

        quiescenceChainBuilder.withDebugSearchTree();
        checkEvasionChainBuilder.withDebugSearchTree();

        evaluationBuilder.withDebugSearchTree();
        evaluatorCacheBuilder.withDebugSearchTree();

        this.withDebugSearchTree = true;
        return this;
    }

    public Search build() {
        buildObjects();

        setupListenerMediator();

        link();

        return search;
    }

    private void buildObjects() {
        evaluationBuilder
                .withSmartListenerMediator(listenerMediator)
                .build();


        if (withIterativeDeepening) {
            search = new IterativeDeepening(searchByDepthImp, listenerMediator);
        } else {
            search = new NoIterativeDeepening(searchByDepthImp, listenerMediator);
        }

        if (withTranspositionTable) {
            transpositionTableBuilder.withSmartListenerMediator(listenerMediator);
            transpositionTableBuilder.build();
        }

        if (withKillerMoveSorter) {
            killerMoveBuilder.withSmartListenerMediator(listenerMediator);
            killerMoveBuilder.build();
        }

        if (withStatistics) {
            nodeCounters = new NodeCounters();
            gameCounters = new GameCountersCollector();

            depthCollector = new DepthCollector();
        }

        if (withZobristTracker) {
            setZobristMemory = new SetZobristMemory();
        }

        if (withDebugSearchTree) {
            debugNodeTracker = new DebugNodeTracker();

            printHtmlDebugHandler = new PrintHtmlDebugHandler();
        }

        if (withGameEvaluatorCache) {
            evaluatorCacheBuilder.withSmartListenerMediator(listenerMediator);
            evaluatorCacheBuilder.build();
        }
    }


    private void setupListenerMediator() {
        listenerMediator.add(setGameToEndGameTableBase);

        listenerMediator.add(searchByDepthImp);

        listenerMediator.add(setSearchTimers);

        listenerMediator.add(alphaBetaFlowControl);

        if (setZobristMemory != null) {
            listenerMediator.add(setZobristMemory);
        }

        if (nodeCounters != null) {
            listenerMediator.add(nodeCounters);
        }

        if (gameCounters != null) {
            listenerMediator.add(gameCounters);
        }

        if (depthCollector != null) {
            listenerMediator.add(depthCollector);
        }

        if (debugNodeTracker != null) {
            listenerMediator.add(debugNodeTracker);
        }

        if (debugNodeTrap != null) {
            listenerMediator.add(debugNodeTrap);
        }

        if (printHtmlDebugHandler != null) {
            listenerMediator.add(printHtmlDebugHandler);
        }
    }

    private void link() {
        searchByDepthImp.setNext(createChain());
        searchByDepthImp.setListenerMediator(listenerMediator);

        if (withTranspositionTable) {
            transpositionTableBuilder.link();
        }

        if (withKillerMoveSorter) {
            killerMoveBuilder.link();
        }

        if (withGameEvaluatorCache) {
            evaluatorCacheBuilder.link();
        }

        if (withStatistics) {
            listenerMediator.accept(new LinkNodeCountersVisitor(nodeCounters));
        }

        if (withDebugSearchTree) {
            if (debugNodeTrap != null) {
                listenerMediator.accept(new LinkDebugNodeTrapVisitor(debugNodeTrap));
            }
            listenerMediator.accept(new LinkSearchTrackerVisitor(debugNodeTracker));
        }

        /**
         * Link Builders
         */
        evaluationBuilder.link();

        terminalChainBuilder.link();
        leafChainBuilder.link();
        interiorChainBuilder.link();
        loopChainBuilder.link();
        egtbChainBuilder.link();
        rootChainBuilder.link();
        if (withQuiescence) {
            quiescenceChainBuilder.link();
        }
        if (withCheckEvasion) {
            checkEvasionChainBuilder.link();
        }

        /**
         * Link through the mediator
         */

        listenerMediator.accept(new LinkMoveToHashMap(new MoveToHashMap()));

        listenerMediator.accept(new LinkBestMovesArray(new Move[MAX_DEPTH]));

        listenerMediator.accept(new LinkEndGameTableBaseVisitor(new EndGameTableBaseNull()));

        listenerMediator.accept(new LinkTrianglePVVisitor(new PVTable()));
    }

    private AlphaBetaFilter createChain() {
        terminalChainBuilder.withSmartListenerMediator(listenerMediator);
        AlphaBetaFilter terminalChain = terminalChainBuilder.build();

        leafChainBuilder.withSmartListenerMediator(listenerMediator);
        AlphaBetaFilter leafChain = leafChainBuilder.build();

        interiorChainBuilder.withSmartListenerMediator(listenerMediator);
        interiorChainBuilder.withAlphaBetaFlowControl(alphaBetaFlowControl);
        AlphaBetaFilter interiorChain = interiorChainBuilder.build();

        loopChainBuilder.withSmartListenerMediator(listenerMediator);
        AlphaBetaFilter loopChain = loopChainBuilder.build();

        egtbChainBuilder.withSmartListenerMediator(listenerMediator);
        AlphaBetaFilter egtbChain = egtbChainBuilder.build();

        quiescenceChainBuilder.withAlphaBetaFlowControl(alphaBetaFlowControl);
        quiescenceChainBuilder.withSmartListenerMediator(listenerMediator);
        AlphaBetaFilter quiescenceChain = withQuiescence ? quiescenceChainBuilder.build() : null;

        checkEvasionChainBuilder.withAlphaBetaFlowControl(alphaBetaFlowControl);
        checkEvasionChainBuilder.withSmartListenerMediator(listenerMediator);
        AlphaBetaFilter checkEvasionChain = withCheckEvasion ? checkEvasionChainBuilder.build() : null;

        alphaBetaFlowControl.setQuiescenceNode(quiescenceChain);
        alphaBetaFlowControl.setInteriorNode(interiorChain);
        alphaBetaFlowControl.setTerminalNode(terminalChain);
        alphaBetaFlowControl.setLoopNode(loopChain);
        alphaBetaFlowControl.setLeafNode(leafChain);
        alphaBetaFlowControl.setEgtbNode(egtbChain);
        alphaBetaFlowControl.setCheckEvasionNode(checkEvasionChain);

        rootChainBuilder.withSmartListenerMediator(listenerMediator);
        rootChainBuilder.withAlphaBetaFlowControl(alphaBetaFlowControl);

        return rootChainBuilder.build();
    }


    public static AlphaBetaBuilder createDefaultBuilderInstance() {
        return new AlphaBetaBuilder()
                // Game evaluator cache feature
                .withGameEvaluatorCache()
                .withGameEvaluatorCacheHashSize(DEFAULT_TT_HASH_SIZE_KB / 4)
                .withGameEvaluatorCacheSorter()

                // Transposition table feature
                .withTranspositionTable()
                .withTranspositionHashSize(DEFAULT_TT_HASH_SIZE_KB)
                .withTranspositionStaleAge(DEFAULT_TT_STALE_AGE)

                // Quiescence feature
                .withQuiescence()
                .withDeltaPruning()

                // Sorter features
                .transpositionHeadMoveSorter()
                .transpositionTailMoveSorter()
                .withKillerMoveSorter()
                .withRecaptureSorter()
                .withMvvLvaSorter()
                .withPromotionSorter()

                // Additional features
                .withCheckEvasion()
                .withAspirationWindows()
                .withIterativeDeepening()
                .withStopProcessingCatch();
    }
}

