package net.chesstango.engine;

import net.chesstango.board.Color;
import net.chesstango.board.Game;
import net.chesstango.search.SearchResultByDepth;

/**
 * Allocates one twentieth of the remaining clock plus half of the increment
 * for each move, and stops searching when the next depth is unlikely to fit.
 *
 * @author Mauricio Coria
 */
class TimeFixedPerOption implements TimeMgmt {

    private static final int TIME_PER_OPTION = 35;

    @Override
    public int getTimeOut(Game game, int wTime, int wInc, int bTime, int bInc) {
        return Color.WHITE.equals(game.getPosition().getCurrentTurn()) ?
                calculateTimeOut(game, wTime, wInc) : calculateTimeOut(game, bTime, bInc);
    }

    @Override
    public boolean keepSearching(Game game, int timeOut, SearchResultByDepth searchResultByDepth) {
        // A forced move needs no deeper search; otherwise reserve twice the last depth's duration.
        if (game.getPossibleMoves().size() == 1) {
            return false;
        }
        return timeOut - searchResultByDepth.getTimeSearching() >= searchResultByDepth.getTimeSearchingLastDepth() * 2;
    }

    int calculateTimeOut(Game game, int time, int inc) {
        return game.getPossibleMoves().size() * TIME_PER_OPTION;
    }
}
