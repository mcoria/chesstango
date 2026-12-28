package net.chesstango.engine;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ScheduledExecutorService;

import static net.chesstango.board.Color.BLACK;
import static net.chesstango.board.Color.WHITE;

/**
 * @author Mauricio Coria
 */
@Slf4j
class Manager implements TangoOptions {
    private final int infiniteDepth;
    private final SearchByTree searchByTree;
    private final TangoOptions tangoOptions;
    private final TimeMgmt timeMgmt;
    private final SearchInvoker searchInvoker;
    private final ScheduledExecutorService timeOutExecutor;

    private volatile ManagerState managerState;

    @Setter
    private volatile TangoListener tangoListener;

    Manager(int infiniteDepth,
            SearchByTree searchByTree,
            TangoOptions tangoOptions,
            TimeMgmt timeMgmt,
            SearchInvoker searchInvoker,
            ScheduledExecutorService timeOutExecutor) {
        this.infiniteDepth = infiniteDepth;
        this.searchByTree = searchByTree;
        this.tangoOptions = tangoOptions;
        this.timeMgmt = timeMgmt;
        this.searchInvoker = searchInvoker;
        this.timeOutExecutor = timeOutExecutor;
        setManagerState(createReadyState());
    }

    @Override
    public void setPolyglotFile(Path polyglotFile) {
        managerState.setPolyglotFile(polyglotFile);
    }

    @Override
    public void setSyzygyPath(Set<Path> syzygyDirs) {
        managerState.setSyzygyPath(syzygyDirs);
    }

    @Override
    public void setHashSize(int hashSizeMB) {
        managerState.setHashSize(hashSizeMB);
    }

    synchronized CompletableFuture<SearchResponse> searchInfinite(Game game) {
        return managerState.searchDepthImp(game, infiniteDepth);
    }

    synchronized CompletableFuture<SearchResponse> searchDepth(Game game, int depth) {
        return managerState.searchDepthImp(game, depth);
    }

    synchronized CompletableFuture<SearchResponse> searchTime(Game game, int timeOut) {
        if (timeOut <= 0) {
            return searchInfinite(game);
        }
        return managerState.searchTimeOutImp(game, timeOut);
    }

    synchronized CompletableFuture<SearchResponse> searchFast(Game game, int wTime, int wInc, int bTime, int bInc) {
        if (WHITE.equals(game.getPosition().getCurrentTurn()) && (wTime <= 0 || wInc < 0)) {
            return searchInfinite(game);
        } else if (BLACK.equals(game.getPosition().getCurrentTurn()) && (bTime <= 0 || bInc < 0)) {
            return searchInfinite(game);
        }

        int timeOut = timeMgmt.getTimeOut(game, wTime, wInc, bTime, bInc);

        return managerState.searchTimeOutImp(game, timeOut);
    }

    synchronized void stopSearching() {
        managerState.stopSearchingImp();
    }

    synchronized Session newSession(FEN fen) {
        return managerState.newSessionImp(fen);
    }

    synchronized void setManagerState(ManagerState currentSearchManagerState) {
        log.trace("Changing state from {} to {}", this.managerState != null ? this.managerState.getClass().getSimpleName() : "-", currentSearchManagerState.getClass().getSimpleName());
        this.managerState = currentSearchManagerState;
    }

    ManagerReadyState createReadyState() {
        return new ManagerReadyState(this, searchInvoker, searchByTree, tangoOptions, timeMgmt, infiniteDepth);
    }

    ManagerSearchingByTimeState createSearchingByTimeState(int timeOut) {
        return new ManagerSearchingByTimeState(this, searchByTree::stopSearching, tangoListener, timeOut, timeOutExecutor);
    }

    ManagerSearchingByDepthState createSearchingByDepthState() {
        return new ManagerSearchingByDepthState(this, searchByTree::stopSearching, tangoListener);
    }
}