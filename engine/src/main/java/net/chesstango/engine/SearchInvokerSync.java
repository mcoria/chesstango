package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;

import java.util.concurrent.CompletableFuture;

/**
 * @author Mauricio Coria
 */
@Slf4j
class SearchInvokerSync extends SearchInvokerAbstract {
    SearchInvokerSync(SearchByChain searchByChain) {
        super(searchByChain);
    }

    @Override
    public CompletableFuture<SearchResponse> searchImp(Game game, SearchListener searchListener) {

        SearchResponse searchResponse = search(game, searchListener);

        return CompletableFuture.completedFuture(searchResponse);
    }

}