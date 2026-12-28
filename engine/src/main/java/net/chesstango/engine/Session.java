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
    @Getter
    private final FEN fen;

    /**
     * Resultado de las busquedas efectuadas durante el juego.
     */
    @Getter
    private final List<SearchResponse> searchResults = new ArrayList<>();

    private final SearchManager searchManager;

    private final EngineListener sessionEngineListener;

    @Setter
    private EngineListener engineListener;

    @Setter
    private List<String> moves;

    Session(SearchManager searchManager, FEN fen) {
        this.searchManager = searchManager;
        this.fen = fen;

        this.sessionEngineListener = new EngineListener() {
            @Override
            public void searchStarted() {
                if (engineListener != null) {
                    engineListener.searchStarted();
                }
            }

            @Override
            public void searchInfo(String searchByDepthResult) {
                if (engineListener != null) {
                    engineListener.searchInfo(searchByDepthResult);
                }
            }

            @Override
            public void searchFinished(SearchResponse searchMoveResult) {
                if (engineListener != null) {
                    engineListener.searchFinished(searchMoveResult);
                }
                searchResults.add(searchMoveResult);
            }
        };

        searchManager.setEngineListener(sessionEngineListener);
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
