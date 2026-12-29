package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * @author Mauricio Coria
 */
@Slf4j
class ManagerSearchingByTimeState extends ManagerSearchingState {
    private final ScheduledExecutorService timeOutExecutor;

    /**
     * Tiempo en milisegundos
     */
    private final int timeOut;

    private ScheduledFuture<?> stopTask;

    ManagerSearchingByTimeState(Manager manager,
                                Runnable stopFn,
                                TangoListener tangoListener,
                                int timeOutMs,
                                ScheduledExecutorService timeOutExecutor) {
        super(manager, stopFn, tangoListener);
        this.timeOutExecutor = timeOutExecutor;
        this.timeOut = timeOutMs;
    }

    @Override
    public void searchStarted() {
        stopTask = timeOutExecutor.schedule(this::stopSearchingImp, timeOut, TimeUnit.MILLISECONDS);
        tangoListener.searchStarted();
    }

    @Override
    public void searchFinished() {
        // En caso que searchInfo() no fué llamado, y stopTask se encuentra esperando en stopSearchingImp()
        countDownLatch.countDown();

        // Esta linea garantiza que se cancele stopTask inmediatamente termina la búsqueda
        if (!stopTask.isDone()) {
            stopTask.cancel(true);
        }

        manager.setManagerState(manager.createReadyState());

        tangoListener.searchFinished();
    }
}
