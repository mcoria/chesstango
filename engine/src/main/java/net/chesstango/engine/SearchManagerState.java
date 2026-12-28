package net.chesstango.engine;

import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;

import java.util.concurrent.CompletableFuture;

/**
 * @author Mauricio Coria
 */
interface SearchManagerState extends TangoOptions {
    CompletableFuture<SearchResponse> searchDepthImp(Game game, int depth, SearchListener searchListener);

    CompletableFuture<SearchResponse> searchTimeOutImp(Game game, int timeOutMs, SearchListener searchListener);

    void stopSearchingImp();

    Session newSessionImp(FEN fen);
}
