package net.chesstango.engine;

import net.chesstango.board.Game;

import java.util.concurrent.CompletableFuture;

/**
 * @author Mauricio Coria
 */
@FunctionalInterface
interface SearchInvoker {
    CompletableFuture<SearchResponse> search(Game game,
                                             TangoSearchListener tangoSearchListener);
}
