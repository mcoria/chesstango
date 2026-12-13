package net.chesstango.search.sorters;

import net.chesstango.board.Game;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.containers.MoveToHashMap;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.search.alphabeta.evalcache.visitors.LinkEvaluatorCacheComparatorVisitor;
import net.chesstango.search.alphabeta.transposition.visitors.LinkTTableHeadComparatorVisitor;
import net.chesstango.search.alphabeta.transposition.visitors.LinkTTableTailComparatorVisitor;
import net.chesstango.search.sorters.visitors.LinkMoveToHashMap;
import net.chesstango.search.visitors.SetDepthVisitor;
import net.chesstango.search.visitors.SetGameVisitor;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static net.chesstango.search.Bound.UPPER_BOUND;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mauricio Coria
 */
public class NodeSorter01Test extends AbstractNodeSorterTest {


    @Test
    public void test01() {
        saveEntry(tTable, 0xF91593D0EB65C164L, UPPER_BOUND, 1, 3147906084927624L);

        moveSorterBuilder
                .withTranspositionHeadMoveSorter()
                .withTranspositionTailMoveSorter()
                .withGameEvaluatorCache();

        MoveSorter moveSorter = moveSorterBuilder.build();

        listenerMediator.accept(new SetGameVisitor(game));
        listenerMediator.accept(new LinkTTableHeadComparatorVisitor(tTable));
        listenerMediator.accept(new LinkTTableTailComparatorVisitor(tTable));
        listenerMediator.accept(new LinkEvaluatorCacheComparatorVisitor(loadEvaluationCache()));
        listenerMediator.accept(new LinkMoveToHashMap(new MoveToHashMap()));

        listenerMediator.triggerBeforeSearch();

        listenerMediator.accept(new SetDepthVisitor(3));
        listenerMediator.triggerBeforeSearchByDepth();

        Iterable<Move> orderedMoves = moveSorter.getOrderedMoves(2);

        List<String> orderedMovesStr = convertMoveListToStringList(orderedMoves);

        assertEquals("[e6h6, e6g4, f3d3, e6e1, e6e2, e6e5, e6d5, e6a2, e6b3, e6f5, e6e4, e6c4, e6e3, e6g6, e6f6, e6d6, e6c6, e6b6, e6a6, e6f7, e6e7, e6d7, e6g8, e6e8, e6c8, f3f1, f3f2, f3h3, f3g3, f3e3, f3f4, f3f5, f3f6, f3f7, h7h5, h7h6, g7g5, g7g6, c7c5, c7c6, h8g8]",
                orderedMovesStr.toString());
    }

    @Override
    protected Game createGame() {
        return Game.from(FEN.from("1R3b1k/2p3pp/4qr2/Q7/3p2P1/3P3K/6NP/8 b - - 0 1"))
                .executeMove(Square.f6, Square.f3)
                .executeMove(Square.h3, Square.h4);

    }

    protected EvaluatorCacheMock loadEvaluationCache() {
        Map<Long, Integer> cacheEvaluation = new HashMap<>();

        // Movimientos NO QUIET van primero
        cacheEvaluation.put(0xA9370C554A4AB059L, -432325); //e6=QUEEN_BLACK g4=PAWN_WHITE - MoveImp
        cacheEvaluation.put(0x2F1F32B49441E175L, -180480); //f3=ROOK_BLACK d3=PAWN_WHITE - MoveImp

        // Movimientos QUIET van despues
        cacheEvaluation.put(0x95A2106CBE16BE2FL, -348845); //e6=QUEEN_BLACK e1=null - MoveImp
        cacheEvaluation.put(0x1E8AE0EB11C1EF3AL, -109320); //e6=QUEEN_BLACK e2=null - MoveImp
        cacheEvaluation.put(0x474641DC0C14FB79L, -107530); //e6=QUEEN_BLACK e5=null - MoveImp
        cacheEvaluation.put(0x9FDE36217453B78AL, -105285); //e6=QUEEN_BLACK d5=null - MoveImp
        cacheEvaluation.put(0x071B2DBC56B401C6L, -104495); //e6=QUEEN_BLACK a2=null - MoveImp
        cacheEvaluation.put(0x594189B86097D249L, -99690);  //e6=QUEEN_BLACK b3=null - MoveImp
        cacheEvaluation.put(0x9976C1E4920C1531L, -96725);  //e6=QUEEN_BLACK f5=null - MoveImp
        cacheEvaluation.put(0x8F51DDCCAB7A56E2L, -96320);  //e6=QUEEN_BLACK e4=null - MoveImp
        cacheEvaluation.put(0xC916C33B2FA45612L, -94345);  //e6=QUEEN_BLACK c4=null - MoveImp
        cacheEvaluation.put(0x45ACAF1C4E505F0DL, -93450);  //e6=QUEEN_BLACK e3=null - MoveImp


        return new EvaluatorCacheMock().setCache(cacheEvaluation);
    }

}
