package net.chesstango.engine;

import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * @author Mauricio Coria
 */
@ExtendWith(MockitoExtension.class)
public class SearchManagerSearchingByTimeStateTest {
    private static final int TIMEOUT_MS = 250;

    @Mock
    private Manager searchManager;

    @Mock
    private Runnable stopFn;

    @Mock
    private ScheduledExecutorService timeOutExecutor;

    @Mock
    private ScheduledFuture<?> stopTask;

    @Mock
    private TangoListener tangoListener;

    @Mock
    private Game game;

    private ManagerSearchingByTimeState searchManagerSearchingByTimeState;

    @BeforeEach
    public void setUp() {
        searchManagerSearchingByTimeState = new ManagerSearchingByTimeState(
                searchManager, stopFn, tangoListener, TIMEOUT_MS, timeOutExecutor);
    }

    @Test
    public void searchAndSessionRequestsAreRejectedWhileSearching() {
        assertNull(searchManagerSearchingByTimeState.searchTimeOutImp(game, 1000));
        assertNull(searchManagerSearchingByTimeState.searchDepthImp(game, 5));
        assertNull(searchManagerSearchingByTimeState.newSessionImp(FEN.START_POSITION));

        searchManagerSearchingByTimeState.setPolyglotFile(Path.of("opening-book.bin"));
        searchManagerSearchingByTimeState.setSyzygyPath(Set.of(Path.of("tablebases")));
        searchManagerSearchingByTimeState.setHashSize(128);

        verifyNoInteractions(searchManager, stopFn, timeOutExecutor, tangoListener);
    }

    @Test
    public void searchStartedSchedulesTimeoutAndForwardsEvent() {
        startSearch();

        verify(tangoListener).searchStarted();
    }

    @Test
    public void stopWaitsUntilSearchInfoArrives() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch stopStarted = new CountDownLatch(1);
        Future<?> stopFuture = executor.submit(() -> {
            stopStarted.countDown();
            searchManagerSearchingByTimeState.stopSearchingImp();
        });
        boolean searchInfoSent = false;

        try {
            assertTrue(stopStarted.await(1, TimeUnit.SECONDS));
            assertFalse(stopFuture.isDone());
            verifyNoInteractions(stopFn);

            searchManagerSearchingByTimeState.searchInfo("depth 1");
            searchInfoSent = true;
            stopFuture.get(2, TimeUnit.SECONDS);

            verify(stopFn).run();
            verify(tangoListener).searchInfo("depth 1");
        } finally {
            if (!searchInfoSent) {
                searchManagerSearchingByTimeState.searchInfo("cleanup");
            }
            executor.shutdownNow();
        }
    }

    @Test
    public void scheduledTimeoutStopsSearchAfterSearchInfo() {
        Runnable timeoutTask = startSearch();

        searchManagerSearchingByTimeState.searchInfo("depth 1");
        timeoutTask.run();

        verify(stopFn).run();
        verify(tangoListener).searchStarted();
        verify(tangoListener).searchInfo("depth 1");
    }

    @Test
    public void searchFinishedCancelsTimeoutReleasesStopAndReturnsManagerToReadyState() throws Exception {
        startSearch();
        ManagerReadyState readyState = mock(ManagerReadyState.class);
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchManager.createReadyState()).thenReturn(readyState);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch stopStarted = new CountDownLatch(1);
        Future<?> stopFuture = executor.submit(() -> {
            stopStarted.countDown();
            searchManagerSearchingByTimeState.stopSearchingImp();
        });
        boolean searchFinished = false;

        try {
            assertTrue(stopStarted.await(1, TimeUnit.SECONDS));
            assertFalse(stopFuture.isDone());
            verifyNoInteractions(stopFn);

            searchManagerSearchingByTimeState.searchFinished(searchResponse);
            searchFinished = true;
            stopFuture.get(2, TimeUnit.SECONDS);

            verify(stopTask).cancel(true);
            verify(searchManager).setCurrentSearchManagerState(readyState);
            verify(searchManager).createReadyState();
            verify(tangoListener).searchStarted();
            verify(tangoListener).searchFinished(searchResponse);
            verify(stopFn).run();
        } finally {
            if (!searchFinished) {
                searchManagerSearchingByTimeState.searchFinished(searchResponse);
            }
            executor.shutdownNow();
        }
    }

    private Runnable startSearch() {
        doReturn(stopTask).when(timeOutExecutor)
                .schedule(any(Runnable.class), anyLong(), eq(TimeUnit.MILLISECONDS));

        searchManagerSearchingByTimeState.searchStarted();

        ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(timeOutExecutor).schedule(taskCaptor.capture(), eq((long) TIMEOUT_MS), eq(TimeUnit.MILLISECONDS));
        return taskCaptor.getValue();
    }
}