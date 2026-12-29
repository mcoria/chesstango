package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;
import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;

/**
 * @author Mauricio Coria
 */
@Slf4j
class ManagerSearchingState implements ManagerState, TangoListener {
    protected final Manager manager;

    protected final Runnable stopFn;

    protected final CountDownLatch countDownLatch;

    protected final TangoListener tangoListener;

    ManagerSearchingState(Manager manager, Runnable stopFn, TangoListener tangoListener) {
        this.manager = manager;
        this.stopFn = stopFn;
        this.tangoListener = tangoListener;
        this.countDownLatch = new CountDownLatch(1);
    }

    @Override
    public CompletableFuture<SearchResponse> searchTimeOutImp(Game game, int timeOutMs) {
        log.warn("Search is in progress");
        return null;
    }

    @Override
    public CompletableFuture<SearchResponse> searchDepthImp(Game game, int depth) {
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
    public void searchInfo(String searchInfo) {
        // Este metodo no se llama cuando la busqueda se completa por book o tablebase
        countDownLatch.countDown();

        tangoListener.searchInfo(searchInfo);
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
