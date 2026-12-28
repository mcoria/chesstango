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
public class SearchManagerSearchingByDepthTest {
    @Mock
    private SearchManager searchManager;

    @Mock
    private Runnable stopFn;

    @Mock
    private TangoSearchListener tangoSearchListener;

    @Mock
    private Game game;

    private SearchManagerSearchingByDepth searchManagerSearchingByDepth;

    @BeforeEach
    public void setUp() {
        searchManagerSearchingByDepth = new SearchManagerSearchingByDepth(searchManager, stopFn, tangoSearchListener);
    }

    @Test
    public void searchAndSessionRequestsAreRejectedWhileSearching() {
        assertNull(searchManagerSearchingByDepth.searchTimeOutImp(game, 1000));
        assertNull(searchManagerSearchingByDepth.searchDepthImp(game, 5));
        assertNull(searchManagerSearchingByDepth.newSessionImp(FEN.START_POSITION));

        searchManagerSearchingByDepth.setPolyglotFile(Path.of("opening-book.bin"));
        searchManagerSearchingByDepth.setSyzygyPath(Set.of(Path.of("tablebases")));
        searchManagerSearchingByDepth.setHashSize(128);

        verifyNoInteractions(searchManager, stopFn, tangoSearchListener);
    }

    @Test
    public void searchLifecycleEventsAreForwarded() {
        String searchInfo = "depth 4 seldepth 4 pv e2e4";

        searchManagerSearchingByDepth.searchStarted();
        searchManagerSearchingByDepth.searchInfo(searchInfo);

        verify(tangoSearchListener).searchStarted();
        verify(tangoSearchListener).searchInfo(searchInfo);
    }

    @Test
    public void stopWaitsUntilSearchInfoArrives() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch stopStarted = new CountDownLatch(1);
        Future<?> stopFuture = executor.submit(() -> {
            stopStarted.countDown();
            searchManagerSearchingByDepth.stopSearchingImp();
        });
        boolean searchInfoSent = false;

        try {
            assertTrue(stopStarted.await(1, TimeUnit.SECONDS));
            assertFalse(stopFuture.isDone());
            verifyNoInteractions(stopFn);

            searchManagerSearchingByDepth.searchInfo("depth 1");
            searchInfoSent = true;
            stopFuture.get(2, TimeUnit.SECONDS);

            verify(stopFn).run();
            verify(tangoSearchListener).searchInfo("depth 1");
        } finally {
            if (!searchInfoSent) {
                searchManagerSearchingByDepth.searchInfo("cleanup");
            }
            executor.shutdownNow();
        }
    }

    @Test
    public void searchFinishedReleasesStopAndReturnsManagerToReadyState() throws Exception {
        SearchManagerReady readyState = mock(SearchManagerReady.class);
        SearchResponse searchResponse = mock(SearchResponse.class);
        when(searchManager.createReadyState()).thenReturn(readyState);

        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch stopStarted = new CountDownLatch(1);
        Future<?> stopFuture = executor.submit(() -> {
            stopStarted.countDown();
            searchManagerSearchingByDepth.stopSearchingImp();
        });
        boolean searchFinished = false;

        try {
            assertTrue(stopStarted.await(1, TimeUnit.SECONDS));
            assertFalse(stopFuture.isDone());
            verifyNoInteractions(stopFn);

            searchManagerSearchingByDepth.searchFinished(searchResponse);
            searchFinished = true;
            stopFuture.get(2, TimeUnit.SECONDS);

            verify(searchManager).setCurrentSearchManagerState(readyState);
            verify(searchManager).createReadyState();
            verify(tangoSearchListener).searchFinished(searchResponse);
            verify(stopFn).run();
        } finally {
            if (!searchFinished) {
                searchManagerSearchingByDepth.searchFinished(searchResponse);
            }
            executor.shutdownNow();
        }
    }
}