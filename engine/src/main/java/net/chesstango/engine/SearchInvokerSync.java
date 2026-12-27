package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;
import net.chesstango.search.SearchResultByDepth;

import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

/**
 * @author Mauricio Coria
 */
@Slf4j
class SearchInvokerSync extends SearchInvokerAbstract {
    SearchInvokerSync(SearchByChain searchByChain) {
        super(searchByChain);
    }

    @Override
    public CompletableFuture<SearchResponse> searchImp(Game game, Predicate<SearchResultByDepth> searchPredicate, SearchListener searchListener) {

        SearchResponse searchResponse = search(game, searchPredicate, searchListener);

        return CompletableFuture.completedFuture(searchResponse);
    }

}