package net.chesstango.engine;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;
import net.chesstango.piazzolla.syzygy.Syzygy;
import net.chesstango.search.Search;
import net.chesstango.search.SearchResult;
import net.chesstango.search.SearchResultByDepth;
import net.chesstango.search.alphabeta.egtb.EndGameTableBase;
import net.chesstango.search.alphabeta.egtb.visitors.LinkEndGameTableBaseVisitor;
import net.chesstango.search.alphabeta.transposition.visitors.SetTTableHashSizeVisitor;
import net.chesstango.search.builders.AlphaBetaBuilder;
import net.chesstango.search.visitors.DumperVisitor;
import net.chesstango.search.visitors.SetMaxDepthVisitor;
import net.chesstango.search.visitors.SetSearchByDepthListenerVisitor;
import net.chesstango.search.visitors.SetSearchPredicateVisitor;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * @author Mauricio Coria
 */
@Slf4j
@Getter(AccessLevel.PACKAGE)
class SearchByTree implements SearchByChain {
    private final TangoFactory tangoFactory;
    private final Search search;

    /**
     * The maximum depth to search in the game tree.
     */
    @Setter
    private int depth;

    /**
     * Predicate used to determine whether to continue searching based on the current search results.
     */
    @Setter
    private Predicate<SearchResultByDepth> searchResultByDepthPredicate;


    /**
     * Consumer that processes the search results at each depth level during the search operation.
     */
    @Setter
    private Consumer<SearchResultByDepth> searchResultByDepthConsumer;


    SearchByTree(TangoFactory tangoFactory, Config config) {
        this.tangoFactory = tangoFactory;

        if (config.getSearch() != null && config.getEvaluator() != null) {
            log.warn("Search and evaluator are set. Evaluator will be ignored");
        }

        if (config.getSearch() == null) {
            AlphaBetaBuilder searchBuilder = tangoFactory.createSearchBuilder();

            searchBuilder.withGameEvaluator(config.getEvaluator());

            if (config.getHashSizeMB() != null) {
                searchBuilder.withTranspositionHashSize(config.getHashSizeMB() * 1024);
            }

            if (config.getStaleAge() != null) {
                searchBuilder.withTranspositionStaleAge(config.getStaleAge());
            }

            search = searchBuilder.build();
        } else {
            search = config.getSearch();
        }
    }

    /**
     * TODO: deberia subsribirse al listener para manipular el latcher que habilita el stop
     *
     * @param context
     * @return
     */
    @Override
    public SearchResponse search(SearchContext context) {
        Game game = Game.from(context.getGame());
        try {
            search.accept(new SetMaxDepthVisitor(depth));

            search.accept(new SetSearchPredicateVisitor(searchResultByDepthPredicate));

            search.accept(new SetSearchByDepthListenerVisitor(searchResultByDepthConsumer));

            SearchResult searchResult = search.startSearch(game);

            log.debug("Tree search move found: {}", searchResult.getBestMove().coordinateEncoding());

            long timeSearching = Duration.between(context.getStartSearchInstant(), Instant.now()).toMillis();

            return new SearchByTreeResult(searchResult.getBestMove(), searchResult, timeSearching);
        } catch (RuntimeException e) {
            String uuid = UUID.randomUUID().toString();
            log.error("RuntimeException detected. Dumping state: {}", uuid);
            search.accept(new DumperVisitor(uuid, game));
            throw e;
        }
    }

    void stopSearching() {
        search.stopSearch();
    }

    void reset() {
        search.reset();
    }

    void setSyzygy(Syzygy syzygy) {
        EndGameTableBase egtb = tangoFactory.createSyzygyTableBaseAdapter(syzygy);
        search.accept(new LinkEndGameTableBaseVisitor(egtb));
    }

    /**
     *
     * @param hashSizeMB in megabytes
     */
    void setHashSize(int hashSizeMB) {
        // Convertirlo a KB
        search.accept(new SetTTableHashSizeVisitor(hashSizeMB * 1024));
    }
}
