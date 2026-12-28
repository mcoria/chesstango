package net.chesstango.engine;

import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;

import java.util.concurrent.CompletableFuture;

/**
 * @author Mauricio Coria
 */
interface ManagerState extends TangoOptions {
    CompletableFuture<SearchResponse> searchDepthImp(Game game, int depth);

    CompletableFuture<SearchResponse> searchTimeOutImp(Game game, int timeOutMs);

    void stopSearchingImp();

    Session newSessionImp(FEN fen);
}
