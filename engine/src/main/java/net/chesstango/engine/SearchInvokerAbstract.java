package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;
import net.chesstango.gardel.pgn.PGN;

import java.time.Instant;

/**
 * @author Mauricio Coria
 */
@Slf4j
abstract class SearchInvokerAbstract implements SearchInvoker {
    private final SearchByChain searchByChain;

    SearchInvokerAbstract(SearchByChain searchByChain) {
        this.searchByChain = searchByChain;
    }

    protected SearchResponse searchImp(Game game, TangoListener tangoListener) {
        PGN pgn = game.toPGN();

        try {
            tangoListener.searchStarted();

            SearchContext context = new SearchContext(pgn, Instant.now());

            SearchResponse searchResult = searchByChain.search(context);

            tangoListener.searchFinished(searchResult);

            return searchResult;
        } catch (RuntimeException e) {
            log.error("Error during search: {}", pgn.toString(), e);
            throw e;
        }
    }
}