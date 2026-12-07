package net.chesstango.search.sorters;

import net.chesstango.board.moves.Move;

/**
 * @author Mauricio Coria
 */
public record MoveScore(Move move, Integer score) {
}
