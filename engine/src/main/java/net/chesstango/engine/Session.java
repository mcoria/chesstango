package net.chesstango.engine;

import lombok.Getter;
import lombok.Setter;
import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author Mauricio Coria
 */
public class Session {
    private final Manager manager;

    @Getter
    private final FEN fen;

    /**
     * Resultados de busquedas efectuadas durante la session.
     */
    @Getter
    private final List<SearchResponse> searchResults = new ArrayList<>();

    @Setter
    private List<String> moves;

    Session(Manager manager, FEN fen) {
        this.manager = manager;
        this.fen = fen;
    }

    public CompletableFuture<SearchResponse> goInfinite() {
        return manager.searchInfinite(getGame())
                .thenApply(this::addSearchResult);
    }

    public CompletableFuture<SearchResponse> goDepth(int depth) {
        return manager.searchDepth(getGame(), depth)
                .thenApply(this::addSearchResult);
    }

    public CompletableFuture<SearchResponse> goTime(int timeOut) {
        return manager.searchTime(getGame(), timeOut)
                .thenApply(this::addSearchResult);
    }

    public CompletableFuture<SearchResponse> goFast(int wTime, int wInc, int bTime, int bInc) {
        return manager.searchFast(getGame(), wTime, wInc, bTime, bInc)
                .thenApply(this::addSearchResult);
    }

    public void stopSearching() {
        manager.stopSearching();
    }

    private Game getGame() {
        return Game.from(fen, moves);
    }

    private SearchResponse addSearchResult(SearchResponse response) {
        searchResults.add(response);
        return response;
    }

    public void setTangoListener(TangoListener tangoListener) {
        manager.setTangoListener(tangoListener);
    }
}
