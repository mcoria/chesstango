package net.chesstango.engine;

import net.chesstango.board.Game;
import net.chesstango.search.SearchResultByDepth;

import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

/**
 * @author Mauricio Coria
 */
@FunctionalInterface
interface SearchInvoker {
    CompletableFuture<SearchResponse> searchImp(Game game,
                                                Predicate<SearchResultByDepth> searchPredicate,
                                                SearchListener searchListener);
}
