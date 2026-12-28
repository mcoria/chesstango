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
    public CompletableFuture<SearchResponse> search(Game game, TangoSearchListener tangoSearchListener) {
        log.trace("Searching Sync");

        SearchResponse searchResponse = searchImp(game, tangoSearchListener);

        return CompletableFuture.completedFuture(searchResponse);
    }

}