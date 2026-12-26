package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.search.SearchResultByDepth;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.*;
import java.util.function.Predicate;

/**
 * @author Mauricio Coria
 */
@Slf4j
class SearchManagerSearchingByTime implements SearchManagerState, SearchListener {
    private final SearchManager searchManager;

    private final Runnable stopFn;

    private final ScheduledExecutorService timeOutExecutor;

    private final CountDownLatch countDownLatch;

    private final SearchListener searchListener;

    /**
     * Tiempo en milisegundos
     */
    private final int timeOut;

    private ScheduledFuture<?> stopTask;


    SearchManagerSearchingByTime(SearchManager searchManager,
                                 Runnable stopFn,
                                 ScheduledExecutorService timeOutExecutor,
                                 SearchListener searchListener,
                                 int timeOutMs) {
        this.searchManager = searchManager;
        this.stopFn = stopFn;
        this.timeOutExecutor = timeOutExecutor;
        this.searchListener = searchListener;
        this.timeOut = timeOutMs;
        this.countDownLatch = new CountDownLatch(1);
    }


    @Override
    public CompletableFuture<SearchResponse> searchTimeOutImp(Game game, int timeOutMs, Predicate<SearchResultByDepth> searchPredicate, SearchListener searchListener) {
        log.warn("Search is in progress");
        return null;
    }

    @Override
    public CompletableFuture<SearchResponse> searchDepthImp(Game game, int depth, Predicate<SearchResultByDepth> searchPredicate, SearchListener searchListener) {
        log.warn("Search is in progress");
        return null;
    }

    @Override
    public void stopSearchingImp() {
        log.debug("Stopping search");
        try {
            // Espera que al menos se complete un ciclo
            // Aca se puede dar la interrupcion
            countDownLatch.await();

            stopFn.run();
        } catch (InterruptedException e) {
            // Si ocurre la excepcion quiere decir que terminó normalmente y el thread fué interrumpido, por lo tanto no es necesario triggerStopSearching()
            log.warn("Stopping interrupted");
        }
    }

    @Override
    public Session newSessionImp(FEN fen) {
        log.warn("Search is in progress");
        return null;
    }

    @Override
    public void searchStarted() {
        stopTask = timeOutExecutor.schedule(this::stopSearchingImp, timeOut, TimeUnit.MILLISECONDS);
        searchListener.searchStarted();
    }

    @Override
    public void searchInfo(String searchInfo) {
        // Este metodo no se llama cuando la busqueda se completa por book o tablebase
        countDownLatch.countDown();
        searchListener.searchInfo(searchInfo);
    }

    @Override
    public void searchFinished(SearchResponse searchResult) {
        // En caso que searchInfo() no fué llamado, y stopTask se encuentra esperando en stopSearchingImp()
        countDownLatch.countDown();

        // Esta linea garantiza que se cancele stopTask inmediatamente termina la búsqueda
        if (!stopTask.isDone()) {
            stopTask.cancel(true);
        }

        searchManager.setCurrentSearchManagerState(searchManager.createReadyState());
        searchListener.searchFinished(searchResult);
    }

    @Override
    public void setPolyglotFile(Path polyglotFile) {
        log.warn("Search is in progress");
    }

    @Override
    public void setSyzygyPath(Set<Path> syzygyDirs) {
        log.warn("Search is in progress");
    }

    @Override
    public void setHashSize(int hashSizeMB) {
        log.warn("Search is in progress");
    }
}
