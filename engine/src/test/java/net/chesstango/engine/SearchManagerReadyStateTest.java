package net.chesstango.engine;

import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.search.PrincipalVariation;
import net.chesstango.search.SearchResultByDepth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * @author Mauricio Coria
 */
@ExtendWith(MockitoExtension.class)
public class SearchManagerReadyStateTest {
    private static final int INFINITE_DEPTH = 10;

    @Mock
    private Manager searchManager;

    @Mock
    private SearchInvoker searchInvoker;

    @Mock
    private SearchByTree searchByTree;

    @Mock
    private TangoOptions tangoOptions;

    @Mock
    private TimeMgmt timeMgmt;

    @Mock
    private ManagerSearchingByDepthState searchManagerSearchingByDepthState;

    @Mock
    private ManagerSearchingByTimeState searchManagerSearchingByTimeState;

    @Mock
    private Game game;

    @Captor
    private ArgumentCaptor<Predicate<SearchResultByDepth>> predicateCaptor;

    @Captor
    private ArgumentCaptor<Consumer<SearchResultByDepth>> consumerCaptor;

    private ManagerReadyState searchManagerReadyState;

    @BeforeEach
    public void setUp() {
        searchManagerReadyState = new ManagerReadyState(searchManager, searchInvoker, searchByTree, tangoOptions, timeMgmt, INFINITE_DEPTH);
    }

    @Test
    public void searchDepthImp_configuresAndDelegatesSearch() {
        int depth = 5;
        SearchResultByDepth searchResultByDepth = searchResultAtDepth(depth);
        SearchResponse expectedResponse = mock(SearchResponse.class);
        CompletableFuture<SearchResponse> expectedFuture = CompletableFuture.completedFuture(expectedResponse);

        when(searchManager.createSearchingByDepthState()).thenReturn(searchManagerSearchingByDepthState);
        when(searchInvoker.search(game, searchManagerSearchingByDepthState)).thenReturn(expectedFuture);

        CompletableFuture<SearchResponse> actualFuture = searchManagerReadyState.searchDepthImp(game, depth);

        assertSame(expectedFuture, actualFuture);
        verify(searchManager).setCurrentSearchManagerState(searchManagerSearchingByDepthState);
        verify(searchByTree).setDepth(depth);
        verify(searchByTree).setSearchResultByDepthPredicate(predicateCaptor.capture());
        verify(searchByTree).setSearchResultByDepthConsumer(consumerCaptor.capture());
        verify(searchInvoker).search(game, searchManagerSearchingByDepthState);

        assertTrue(predicateCaptor.getValue().test(searchResultByDepth));
        consumerCaptor.getValue().accept(searchResultByDepth);
        verify(searchManagerSearchingByDepthState).searchInfo("depth 5 seldepth 5 pv ");
    }

    @Test
    public void searchTimeOutImp_configuresAndDelegatesSearch() {
        int timeOutMs = 2500;
        SearchResultByDepth searchResultByDepth = searchResultAtDepth(3);
        SearchResponse expectedResponse = mock(SearchResponse.class);
        CompletableFuture<SearchResponse> expectedFuture = CompletableFuture.completedFuture(expectedResponse);

        when(searchManager.createSearchingByTimeState(timeOutMs)).thenReturn(searchManagerSearchingByTimeState);
        when(searchInvoker.search(game, searchManagerSearchingByTimeState)).thenReturn(expectedFuture);
        when(timeMgmt.keepSearching(game, timeOutMs, searchResultByDepth)).thenReturn(false);

        CompletableFuture<SearchResponse> actualFuture = searchManagerReadyState.searchTimeOutImp(game, timeOutMs);

        assertSame(expectedFuture, actualFuture);
        verify(searchManager).setCurrentSearchManagerState(searchManagerSearchingByTimeState);
        verify(searchByTree).setDepth(INFINITE_DEPTH);
        verify(searchByTree).setSearchResultByDepthPredicate(predicateCaptor.capture());
        verify(searchByTree).setSearchResultByDepthConsumer(consumerCaptor.capture());
        verify(searchInvoker).search(game, searchManagerSearchingByTimeState);

        assertFalse(predicateCaptor.getValue().test(searchResultByDepth));
        verify(timeMgmt).keepSearching(game, timeOutMs, searchResultByDepth);
        consumerCaptor.getValue().accept(searchResultByDepth);
        verify(searchManagerSearchingByTimeState).searchInfo("depth 3 seldepth 3 pv ");
    }

    @Test
    public void stopSearchingImp_doesNothingWhenReady() {
        searchManagerReadyState.stopSearchingImp();

        verifyNoInteractions(searchManager, searchInvoker, searchByTree, tangoOptions, timeMgmt,
                searchManagerSearchingByDepthState, searchManagerSearchingByTimeState);
    }

    @Test
    public void newSessionImp_resetsSearchTreeAndUsesRequestedFen() {
        Session session = searchManagerReadyState.newSessionImp(FEN.START_POSITION);

        verify(searchByTree).reset();
        assertSame(FEN.START_POSITION, session.getFen());
    }

    @Test
    public void optionsAreForwardedToTangoOptions() {
        Path polyglotFile = Path.of("opening-book.bin");
        Set<Path> syzygyDirs = Set.of(Path.of("tablebases"));
        int hashSizeMb = 128;

        searchManagerReadyState.setPolyglotFile(polyglotFile);
        searchManagerReadyState.setSyzygyPath(syzygyDirs);
        searchManagerReadyState.setHashSize(hashSizeMb);

        verify(tangoOptions).setPolyglotFile(polyglotFile);
        verify(tangoOptions).setSyzygyPath(syzygyDirs);
        verify(tangoOptions).setHashSize(hashSizeMb);
    }

    private SearchResultByDepth searchResultAtDepth(int depth) {
        SearchResultByDepth searchResultByDepth = mock(SearchResultByDepth.class);
        when(searchResultByDepth.getDepth()).thenReturn(depth);
        when(searchResultByDepth.getPrincipalVariation()).thenReturn(new PrincipalVariation(List.of(), true));
        return searchResultByDepth;
    }
}