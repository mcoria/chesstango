package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * @author Mauricio Coria
 */
@Slf4j
class SearchInvokerAsync extends SearchInvokerAbstract {
    private final ExecutorService searchExecutor;

    SearchInvokerAsync(SearchByChain searchByChain, ExecutorService searchExecutor) {
        super(searchByChain);
        this.searchExecutor = searchExecutor;
    }

    @Override
    public CompletableFuture<SearchResponse> search(Game game, TangoSearchListener tangoSearchListener) {
        log.trace("Searching Async");
        return CompletableFuture.supplyAsync(() -> searchImp(game, tangoSearchListener), searchExecutor);
    }
}