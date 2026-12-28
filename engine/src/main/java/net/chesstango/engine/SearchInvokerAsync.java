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
    public CompletableFuture<SearchResponse> searchImp(Game game, EngineListener engineListener) {
        log.trace("Searching Async");
        return CompletableFuture.supplyAsync(() -> search(game, engineListener), searchExecutor);
    }
}