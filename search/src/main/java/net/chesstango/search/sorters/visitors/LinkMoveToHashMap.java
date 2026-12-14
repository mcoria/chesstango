package net.chesstango.search.sorters.visitors;

import net.chesstango.board.moves.containers.MoveToHashMap;
import net.chesstango.search.Visitor;

/**
 * @author Mauricio Coria
 */
public class LinkMoveToHashMap implements Visitor {
    private final MoveToHashMap moveToZobrist;

    public LinkMoveToHashMap(MoveToHashMap moveToZobrist) {
        this.moveToZobrist = moveToZobrist;
    }


}
