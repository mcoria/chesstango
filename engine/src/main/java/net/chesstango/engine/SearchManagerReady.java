package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;
import net.chesstango.board.representations.move.SimpleMoveEncoder;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.search.PVMove;
import net.chesstango.search.SearchResultByDepth;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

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

    private final SimpleMoveEncoder simpleMoveEncoder = SimpleMoveEncoder.INSTANCE;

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

        SearchManagerSearchingByDepth searchManagerSearchingByDepth = searchManager.createSearchingByDepthState();
        searchManager.setCurrentSearchManagerState(searchManagerSearchingByDepth);

        searchByTree.setDepth(depth);
        searchByTree.setSearchResultByDepthPredicate(_ -> true);
        searchByTree.setSearchResultByDepthConsumer(adaptEngineListener(searchManagerSearchingByDepth));

        return searchInvoker.search(game, searchManagerSearchingByDepth);
    }

    @Override
    public CompletableFuture<SearchResponse> searchTimeOutImp(Game game,
                                                              int timeOutMs) {

        log.debug("Searching by time {} ms", timeOutMs);

        SearchManagerSearchingByTime searchManagerSearchingByTime = searchManager.createSearchingByTimeState(timeOutMs);
        searchManager.setCurrentSearchManagerState(searchManagerSearchingByTime);

        searchByTree.setDepth(infiniteDepth);
        searchByTree.setSearchResultByDepthPredicate(searchInfo -> timeMgmt.keepSearching(game, timeOutMs, searchInfo));
        searchByTree.setSearchResultByDepthConsumer(adaptEngineListener(searchManagerSearchingByTime));

        return searchInvoker.search(game, searchManagerSearchingByTime);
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


    Consumer<SearchResultByDepth> adaptEngineListener(TangoSearchListener tangoSearchListener) {
        return searchResultByDepth -> {
            String pv = simpleMoveEncoder
                    .encode(searchResultByDepth
                            .getPrincipalVariation()
                            .pvMoves()
                            .stream()
                            .map(PVMove::move)
                            .toList()
                    );
            String infoStr = String.format("depth %d seldepth %d pv %s", searchResultByDepth.getDepth(), searchResultByDepth.getDepth(), pv);

            tangoSearchListener.searchInfo(infoStr);
        };
    }
}
