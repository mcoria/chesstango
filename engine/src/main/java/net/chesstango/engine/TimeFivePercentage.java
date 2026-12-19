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
class TimeFivePercentage implements TimeMgmt {
    @Override
    public int getTimeOut(Game game, int wTime, int wInc, int bTime, int bInc) {
        return Color.WHITE.equals(game.getPosition().getCurrentTurn()) ?
                calculateTimeOut(wTime, wInc) : calculateTimeOut(bTime, bInc);
    }

    @Override
    public boolean keepSearching(Game game, int timeOut, SearchResultByDepth searchResultByDepth) {
        // A forced move needs no deeper search; otherwise reserve twice the last depth's duration.
        if (game.getPossibleMoves().size() == 1) {
            return false;
        }
        return timeOut - searchResultByDepth.getTimeSearching() >= searchResultByDepth.getTimeSearchingLastDepth() * 2;
    }

    protected int calculateTimeOut(int time, int inc) {
        // Avoid allocating more than the remaining clock when the increment is unusually large.
        int allocatedTime = time / 20 + inc / 2;
        if (allocatedTime > time) {
            return time / 20;
        }
        return allocatedTime;
    }
}
