package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;

/**
 * @author Mauricio Coria
 */
@Slf4j
class ManagerSearchingByDepthState extends ManagerSearchingState {
    ManagerSearchingByDepthState(Manager manager, Runnable stopFn, TangoListener tangoListener) {
        super(manager, stopFn, tangoListener);
    }

    @Override
    public void searchStarted() {
        tangoListener.searchStarted();
    }

    @Override
    public void searchFinished() {
        // En caso que searchInfo() no fué llamado, y stopTask se encuentra esperando en stopSearchingImp()
        countDownLatch.countDown();

        manager.setManagerState(manager.createReadyState());

        tangoListener.searchFinished();
    }
}
