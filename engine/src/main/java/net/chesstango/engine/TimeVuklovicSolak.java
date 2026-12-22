package net.chesstango.engine;

import net.chesstango.board.Color;
import net.chesstango.board.Game;
import net.chesstango.board.position.PositionReader;
import net.chesstango.search.SearchResultByDepth;

/**
 *
 * @author Mauricio Coria
 */
class TimeVuklovicSolak implements TimeMgmt {

    static final float COEFFICIENT = 1.5f;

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
        int movesLeft = Math.max(1, expectedHalfMovesLeft(game) / 2);
        return (int) (COEFFICIENT * time / movesLeft);
    }

    int expectedHalfMovesLeft(Game game) {
        int material = material(game);
        return expectedHalfMovesLeft(material);
    }

    int expectedHalfMovesLeft(int material) {
        if (material < 20) {
            return material + 10;
        } else if (material <= 60) {
            return (material * 3 + 22 * 8) / 8;
        }

        return (material * 5 - 30 * 4) / 4;
    }

    int material(Game game) {
        int material = 0;

        PositionReader positionReader = game.getPosition();

        material += Long.bitCount(positionReader.getPawnPositions());
        material += Long.bitCount(positionReader.getKnightPositions()) * 3;
        material += Long.bitCount(positionReader.getBishopPositions()) * 3;
        material += Long.bitCount(positionReader.getRookPositions()) * 5;
        material += Long.bitCount(positionReader.getQueenPositions()) * 9;

        return material;
    }
}
