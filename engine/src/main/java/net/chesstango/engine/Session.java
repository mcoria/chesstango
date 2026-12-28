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
    private final SearchManager searchManager;

    @Getter
    private final FEN fen;

    /**
     * Resultados de busquedas efectuadas durante la session.
     */
    @Getter
    private final List<SearchResponse> searchResults = new ArrayList<>();

    @Setter
    private TangoListener tangoListener;

    @Setter
    private List<String> moves;

    Session(SearchManager searchManager, FEN fen) {
        this.searchManager = searchManager;
        this.fen = fen;
        this.searchManager.setTangoListener(new TangoListener() {
            @Override
            public void searchStarted() {
                if (tangoListener != null) {
                    tangoListener.searchStarted();
                }
            }

            @Override
            public void searchInfo(String searchByDepthResult) {
                if (tangoListener != null) {
                    tangoListener.searchInfo(searchByDepthResult);
                }
            }

            @Override
            public void searchFinished(SearchResponse searchMoveResult) {
                if (tangoListener != null) {
                    tangoListener.searchFinished(searchMoveResult);
                }
                searchResults.add(searchMoveResult);
            }
        });
    }

    public CompletableFuture<SearchResponse> goInfinite() {
        return searchManager.searchInfinite(getGame());
    }

    public CompletableFuture<SearchResponse> goDepth(int depth) {
        return searchManager.searchDepth(getGame(), depth);
    }

    public CompletableFuture<SearchResponse> goTime(int timeOut) {
        return searchManager.searchTime(getGame(), timeOut);
    }

    public CompletableFuture<SearchResponse> goFast(int wTime, int wInc, int bTime, int bInc) {
        return searchManager.searchFast(getGame(), wTime, wInc, bTime, bInc);
    }

    public void stopSearching() {
        searchManager.stopSearching();
    }

    private Game getGame() {
        return Game.from(fen, moves);
    }
}
