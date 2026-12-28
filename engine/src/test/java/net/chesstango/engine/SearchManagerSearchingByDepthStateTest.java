package net.chesstango.engine;

import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * @author Mauricio Coria
 */
@ExtendWith(MockitoExtension.class)
public class SearchManagerSearchingByDepthStateTest {
    @Mock
    private Manager searchManager;

    @Mock
    private Runnable stopFn;

    @Mock
    private TangoListener tangoListener;

    @Mock
    private Game game;

    private ManagerSearchingByDepthState searchManagerSearchingByDepthState;

    @BeforeEach
    public void setUp() {
        searchManagerSearchingByDepthState = new ManagerSearchingByDepthState(searchManager, stopFn, tangoListener);
    }

    @Test
    public void searchAndSessionRequestsAreRejectedWhileSearching() {
        assertNull(searchManagerSearchingByDepthState.searchTimeOutImp(game, 1000));
        assertNull(searchManagerSearchingByDepthState.searchDepthImp(game, 5));
        assertNull(searchManagerSearchingByDepthState.newSessionImp(FEN.START_POSITION));

        searchManagerSearchingByDepthState.setPolyglotFile(Path.of("opening-book.bin"));
        searchManagerSearchingByDepthState.setSyzygyPath(Set.of(Path.of("tablebases")));
        searchManagerSearchingByDepthState.setHashSize(128);

        verifyNoInteractions(searchManager, stopFn, tangoListener);
    }

    @Test
    public void searchLifecycleEventsAreForwarded() {
        String searchInfo = "depth 4 seldepth 4 pv e2e4";

        searchManagerSearchingByDepthState.searchStarted();
        searchManagerSearchingByDepthState.searchInfo(searchInfo);

        verify(tangoListener).searchStarted();
        verify(tangoListener).searchInfo(searchInfo);
    }

    @Test
    public void stopWaitsUntilSearchInfoArrives() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch stopStarted = new CountDownLatch(1);
        Future<?> stopFuture = executor.submit(() -> {
            stopStarted.countDown();
            searchManagerSearchingByDepthState.stopSearchingImp();
        });
        boolean searchInfoSent = false;

        try {
            assertTrue(stopStarted.await(1, TimeUnit.SECONDS));
            assertFalse(stopFuture.isDone());
            verifyNoInteractions(stopFn);

            searchManagerSearchingByDepthState.searchInfo("depth 1");
            searchInfoSent = true;
            stopFuture.get(2, TimeUnit.SECONDS);

            verify(stopFn).run();
            verify(tangoListener).searchInfo("depth 1");
        } finally {
            if (!searchInfoSent) {
                searchManagerSearchingByDepthState.searchInfo("cleanup");
            }
            executor.shutdownNow();
        }
    }

    @Test
    public void searchFinishedReleasesStopAndReturnsManagerToReadyState() throws Exception {
        ManagerReadyState readyState = mock(ManagerReadyState.class);
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchManager.createReadyState()).thenReturn(readyState);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch stopStarted = new CountDownLatch(1);
        Future<?> stopFuture = executor.submit(() -> {
            stopStarted.countDown();
            searchManagerSearchingByDepthState.stopSearchingImp();
        });
        boolean searchFinished = false;

        try {
            assertTrue(stopStarted.await(1, TimeUnit.SECONDS));
            assertFalse(stopFuture.isDone());
            verifyNoInteractions(stopFn);

            searchManagerSearchingByDepthState.searchFinished(searchResponse);
            searchFinished = true;
            stopFuture.get(2, TimeUnit.SECONDS);

            verify(searchManager).setCurrentSearchManagerState(readyState);
            verify(searchManager).createReadyState();
            verify(tangoListener).searchFinished(searchResponse);
            verify(stopFn).run();
        } finally {
            if (!searchFinished) {
                searchManagerSearchingByDepthState.searchFinished(searchResponse);
            }
            executor.shutdownNow();
        }
    }
}