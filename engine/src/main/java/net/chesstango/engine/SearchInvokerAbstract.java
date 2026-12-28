package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;
import net.chesstango.board.representations.move.SimpleMoveEncoder;
import net.chesstango.gardel.pgn.PGN;
import net.chesstango.search.PVMove;
import net.chesstango.search.SearchResultByDepth;

import java.time.Instant;
import java.util.function.Consumer;

/**
 * @author Mauricio Coria
 */
@Slf4j
abstract class SearchInvokerAbstract implements SearchInvoker {
    private final SearchByChain searchByChain;

    SearchInvokerAbstract(SearchByChain searchByChain) {
        this.searchByChain = searchByChain;
    }

    SearchResponse search(Game game, EngineListener engineListener) {
        PGN pgn = game.toPGN();

        try {
            engineListener.searchStarted();

            SearchContext context = new SearchContext()
                    .setGame(pgn)
                    .setStartSearchInstant(Instant.now());

            SearchResponse searchResult = searchByChain.search(context);

            engineListener.searchFinished(searchResult);

            return searchResult;
        } catch (RuntimeException e) {
            log.error("Error during search: {}", pgn.toString(), e);
            throw e;
        }
    }
}