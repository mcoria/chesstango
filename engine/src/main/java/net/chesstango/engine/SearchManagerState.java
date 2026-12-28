package net.chesstango.engine;

import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;

import java.util.concurrent.CompletableFuture;

/**
 * @author Mauricio Coria
 */
interface SearchManagerState extends TangoOptions {
    CompletableFuture<SearchResponse> searchDepthImp(Game game, int depth, EngineListener engineListener);

    CompletableFuture<SearchResponse> searchTimeOutImp(Game game, int timeOutMs, EngineListener engineListener);

    void stopSearchingImp();

    Session newSessionImp(FEN fen);
}
