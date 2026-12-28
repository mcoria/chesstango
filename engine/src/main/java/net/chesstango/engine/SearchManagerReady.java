package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * @author Mauricio Coria
 */
@Slf4j
class SearchManagerReady implements SearchManagerState {
    private final SearchManager searchManager;
    private final SearchInvoker searchInvoker;
    private final SearchByTree searchByTree;
    private final TangoOptions tangoOptions;
    private final TimeMgmt timeMgmt;
    private final int infiniteDepth;

    SearchManagerReady(SearchManager searchManager,
                       SearchInvoker searchInvoker,
                       SearchByTree searchByTree,
                       TangoOptions tangoOptions,
                       TimeMgmt timeMgmt,
                       int infiniteDepth) {
        this.searchManager = searchManager;
        this.searchInvoker = searchInvoker;
        this.searchByTree = searchByTree;
        this.tangoOptions = tangoOptions;
        this.timeMgmt = timeMgmt;
        this.infiniteDepth = infiniteDepth;
    }

    @Override
    public CompletableFuture<SearchResponse> searchDepthImp(Game game,
                                                            int depth) {

        log.debug("Searching by depth {}", depth);

        searchByTree.setDepth(depth);
        searchByTree.setSearchResultByDepthPredicate(_ -> true);

        SearchManagerSearchingByDepth searchManagerSearchingByDepth = searchManager.createSearchingByDepthState();
        searchManager.setCurrentSearchManagerState(searchManagerSearchingByDepth);

        return searchInvoker.searchImp(game, searchManagerSearchingByDepth);
    }

    @Override
    public CompletableFuture<SearchResponse> searchTimeOutImp(Game game,
                                                              int timeOutMs) {

        log.debug("Searching by time {} ms", timeOutMs);

        searchByTree.setDepth(infiniteDepth);
        searchByTree.setSearchResultByDepthPredicate(searchInfo -> timeMgmt.keepSearching(game, timeOutMs, searchInfo));

        SearchManagerSearchingByTime searchManagerSearchingByTime = searchManager.createSearchingByTimeState(timeOutMs);
        searchManager.setCurrentSearchManagerState(searchManagerSearchingByTime);

        return searchInvoker.searchImp(game, searchManagerSearchingByTime);
    }

    @Override
    public void stopSearchingImp() {
        log.warn("No search in progress");
    }

    @Override
    public Session newSessionImp(FEN fen) {
        searchByTree.reset();
        return new Session(searchManager, fen);
    }

    @Override
    public void setPolyglotFile(Path polyglotFile) {
        tangoOptions.setPolyglotFile(polyglotFile);
    }

    @Override
    public void setSyzygyPath(Set<Path> syzygyDirs) {
        tangoOptions.setSyzygyPath(syzygyDirs);
    }

    @Override
    public void setHashSize(int hashSizeMB) {
        tangoOptions.setHashSize(hashSizeMB);
    }
}
