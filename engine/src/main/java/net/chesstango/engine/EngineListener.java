package net.chesstango.engine;

/**
 * Receives notifications about the lifecycle and progress of an engine search.
 *
 * @author Mauricio Coria
 */
public interface EngineListener {
    /**
     * Invoked when the engine starts a search.
     */
    default void searchStarted(){
    }

    /**
     * Invoked when the engine produces intermediate search information.
     *
     * @param searchInfo the information produced during the search
     */
    default void searchInfo(String searchInfo){
    }

    /**
     * Invoked when the engine finishes a search.
     *
     * @param searchResponse the result of the completed search
     */
    default void searchFinished(SearchResponse searchResponse) {
    }
}
