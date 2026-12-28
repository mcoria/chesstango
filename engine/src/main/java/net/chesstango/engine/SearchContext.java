package net.chesstango.engine;

import net.chesstango.gardel.pgn.PGN;

import java.time.Instant;

/**
 * Holds the context information for a chess game search operation.
 *
 * @author Mauricio Coria
 */
record SearchContext(
        /**
         * The chess game instance representing the current game state to be analyzed.
         */
        PGN game,


        /**
         * Instant representing the start time of the search operation.
         */
        Instant startSearchInstant) {
}
