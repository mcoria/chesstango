package net.chesstango.search.sorters;

import net.chesstango.board.Game;
import net.chesstango.board.Square;
import net.chesstango.board.moves.Move;
import net.chesstango.board.moves.containers.MoveToHashMap;
import net.chesstango.evaluation.Evaluator;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.search.Bound;
import net.chesstango.search.ListenerMediator;
import net.chesstango.search.alphabeta.AlphaBetaHelper;
import net.chesstango.search.alphabeta.evalcache.EvaluatorCacheArray;
import net.chesstango.search.alphabeta.killermoves.KillerMoves;
import net.chesstango.search.alphabeta.transposition.TTable;
import net.chesstango.search.alphabeta.transposition.TranspositionEntry;
import net.chesstango.search.builders.EvaluationBuilder;
import net.chesstango.search.builders.EvaluationCacheBuilder;
import net.chesstango.search.builders.KillerMoveBuilder;
import net.chesstango.search.builders.TranspositionTableBuilder;
import net.chesstango.search.builders.sorters.MoveSorterBuilder;
import net.chesstango.search.builders.sorters.MoveSorterInteriorBuilder;
import net.chesstango.search.sorters.visitors.LinkMoveToHashMap;
import net.chesstango.search.visitors.SetDepthVisitor;
import net.chesstango.search.visitors.SetGameVisitor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static net.chesstango.search.Bound.*;
import static net.chesstango.search.alphabeta.Constants.DEFAULT_TT_STALE_AGE;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mauricio Coria
 */
public class NodeMoveSorterInteriorTest {

    private MoveSorter moveSorterInterior;

    private ListenerMediator listenerMediator;

    private TTable tTable;
    private TranspositionEntry transpositionEntry;

    private KillerMoves killerMoves;

    //private EvaluatorCacheArray evaluatorCacheArray;

    @BeforeEach
    public void setUp() {
        listenerMediator = new ListenerMediator();

        MoveSorterBuilder moveSorterBuilder = new MoveSorterInteriorBuilder()
                .withIterativeDeepening()
                //.withGameEvaluatorCache()
                .withTranspositionHeadMoveSorter()
                .withTranspositionTailMoveSorter()
                .withKillerMoveSorter()
                .withRecaptureSorter()
                .withSmartListenerMediator(listenerMediator);

        TranspositionTableBuilder transpositionTableBuilder = new TranspositionTableBuilder()
                .withHashSize(16)
                .withStaleAge(DEFAULT_TT_STALE_AGE)
                .withSmartListenerMediator(listenerMediator);

        KillerMoveBuilder killerMoveBuilder = new KillerMoveBuilder()
                .withSmartListenerMediator(listenerMediator);

        EvaluationBuilder evaluationBuilder = new EvaluationBuilder()
                .withGameEvaluator(Evaluator.createInstance())
                .withSmartListenerMediator(listenerMediator);

        EvaluationCacheBuilder evaluationCacheBuilder = new EvaluationCacheBuilder()
                .withHashSize(1)
                .withSmartListenerMediator(listenerMediator);

        moveSorterInterior = moveSorterBuilder.build();
        transpositionTableBuilder.build();
        killerMoveBuilder.build();
        evaluationBuilder.build();
        //evaluationCacheBuilder.build();

        transpositionTableBuilder.link();
        killerMoveBuilder.link();
        evaluationBuilder.link();
        //evaluationCacheBuilder.link();

        listenerMediator.accept(new LinkMoveToHashMap(new MoveToHashMap()));

        tTable = transpositionTableBuilder.getTTableImp();
        transpositionEntry = new TranspositionEntry();

        killerMoves = killerMoveBuilder.getKillerMovesTableImp();

        //evaluatorCacheArray = evaluationCacheBuilder.getEvaluatorCacheArray();
    }


    @Test
    public void test01() {
        Game game = Game.from(FEN.from("3k4/p2r4/1pR4p/4Q3/8/5P2/q5P1/6K1 w - - 0 1"))
                .executeMove(Square.e5, Square.g3);

        listenerMediator.accept(new SetGameVisitor(game));

        /**
         * Settup
         */
        ttWrite(0x13A63803694AEEE9L, (byte) 2, (short) 513, 1, LOWER_BOUND); // a2b1 // Transposition Head
        ttWrite(0x0AC497FAE0E135CEL, (byte) 0, (short) 1422, 7, EXACT);      // a2g2 // Transposition Tail

        killerMoves.trackKillerMove(getMove(game, "a2a1"), 1);
        killerMoves.trackKillerMove(getMove(game, "a2d2"), 1);

        /**
         * Execute
         */

        List<String> actualSort = toMoveStrList(moveSorterInterior.getOrderedMoves(1));

        /**
         * Assertions
         */
        assertEquals(List.of("a2b1", "a2g2", "a2a1", "a2d2", "a2f2", "a2e2", "a2c2", "a2b2", "a2b3", "a2a3", "a2c4", "a2a4", "a2d5", "a2a5", "a2e6", "a2a6", "a2f7", "a2g8", "d7d1", "d7d2", "d7d3", "d7d4", "d7d5", "d7d6", "d7h7", "d7g7", "d7f7", "d7e7", "d7c7", "d7b7", "h6h5", "b6b5", "a7a5", "a7a6", "d8e7", "d8e8"), actualSort);
    }


    @Test
    @Disabled
    public void test02() {
        Game game = Game.from(FEN.from("3k4/p2r4/1pR4p/4Q3/8/5P2/q5P1/6K1 w - - 0 1"))
                .executeMove(Square.e5, Square.f6)
                .executeMove(Square.d8, Square.e8);

        listenerMediator.accept(new SetGameVisitor(game));

        ttWrite(0xF672025378084819L, (byte) 3, (short) 2746, 2147483646, LOWER_BOUND); // c6c8
        ttWrite(0xD7D72C3F2D3A8E1DL, (byte) 2, (short) 3316, -124724, LOWER_BOUND); // g1f1
        ttWrite(0xC7D931F998EEEA56L, (byte) 2, (short) 513, 3443, LOWER_BOUND); // g1h1
        ttWrite(0xE2B5A1755910C7F7L, (byte) 2, (short) 513, -81786, LOWER_BOUND); // g1h2
        ttWrite(0x9D03BFC56E741FE8L, (byte) 2, (short) 513, -4306, LOWER_BOUND); // f3f4
        ttWrite(0xC69D35DAB50FE988L, (byte) 2, (short) 3307, -8295, LOWER_BOUND); // c6d6
        ttWrite(0x00754B791A4192D4L, (byte) 2, (short) 556, -350216, EXACT); // c6e6
        ttWrite(0x78810BCFF6D424AEL, (byte) 2, (short) 3113, 301454, LOWER_BOUND); // c6b6
        ttWrite(0x630E3AD0E0EB0E1CL, (byte) 2, (short) 3314, 382022, LOWER_BOUND); // c6c7
        ttWrite(0x0AE771D5299F2276L, (byte) 2, (short) 2658, 377260, LOWER_BOUND); // c6c5
        ttWrite(0x1CBC5F0856F20134L, (byte) 2, (short) 538, 430534, LOWER_BOUND); // c6c4
        ttWrite(0x485F144FA1EE80F9L, (byte) 2, (short) 513, 17021, LOWER_BOUND); // c6c3
        ttWrite(0xB28AB9925FE72602L, (byte) 2, (short) 522, 441911, LOWER_BOUND); // c6c2
        ttWrite(0x735D9044DD254E65L, (byte) 2, (short) 3316, -82414, LOWER_BOUND); // c6c1
        ttWrite(0x03D300D95B90DBC9L, (byte) 2, (short) 3318, 732946, LOWER_BOUND); // f6g7
        ttWrite(0xEAC0FE9B669134C7L, (byte) 2, (short) 3046, 762667, LOWER_BOUND); // f6g5
        ttWrite(0x4889AF0D9FD8E2D5L, (byte) 2, (short) 3893, -72234, LOWER_BOUND); // f6h4
        ttWrite(0xA0831ADEA11C4501L, (byte) 2, (short) 3899, -95776, LOWER_BOUND); // f6d4
        ttWrite(0x63EB003929B31BC2L, (byte) 2, (short) 3893, -61786, LOWER_BOUND); // f6c3
        ttWrite(0x70F313D26A1F8B22L, (byte) 2, (short) 521, 776726, LOWER_BOUND); // f6b2
        ttWrite(0x5B3204D62B4BE504L, (byte) 2, (short) 512, 825514, LOWER_BOUND); // f6a1
        ttWrite(0xCF864A477AB21A65L, (byte) 2, (short) 3316, 736499, LOWER_BOUND); // f6e7
        ttWrite(0x3056087F363204D7L, (byte) 2, (short) 3323, 750081, LOWER_BOUND); // f6d8
        ttWrite(0xAFC570E996785066L, (byte) 2, (short) 513, -54226, LOWER_BOUND); // f6h6
        ttWrite(0x066779E5594F9964L, (byte) 2, (short) 556, 56891, LOWER_BOUND); // f6e6
        ttWrite(0xDA5B836DC04F0B5AL, (byte) 2, (short) 3316, -95198, LOWER_BOUND); // f6d6
        ttWrite(0x019CB50C2FFE8A2BL, (byte) 2, (short) 3317, 740279, LOWER_BOUND); // f6f7
        ttWrite(0x3C12FD2247BF402CL, (byte) 2, (short) 3901, 747364, LOWER_BOUND); // f6f8
        ttWrite(0xE52CBBEC6B915BDEL, (byte) 2, (short) 3892, -90510, LOWER_BOUND); // f6f5
        ttWrite(0x5E1C30FA0089BBB3L, (byte) 2, (short) 3892, -95776, LOWER_BOUND); // f6f4

        /*
        evaluatorCacheArray.write(0xDA94B91298DF9021L, 36919); // g2g3
        evaluatorCacheArray.write(0x553F0385907DA504L, 31216); // g2g4
        evaluatorCacheArray.write(0x817870238FEFA0D1L, 23653); // f6h8
        evaluatorCacheArray.write(0x5FDBC51A8AFE2590L, 38434); // f6e5
        evaluatorCacheArray.write(0x054A2BD3510869CAL, 23560); // f6g6
        evaluatorCacheArray.write(0xA0831ADEA11C4501L, 25759); // f6d4
        evaluatorCacheArray.write(0x5E1C30FA0089BBB3L, 16450); // f6f4
         */

        List<String> actualSort = toMoveStrList(moveSorterInterior.getOrderedMoves(2));
        assertEquals(List.of("c6c8", "c6e6", "g1f1", "f6d4", "f6f4", "f6d6", "f6f5", "c6c1", "g1h2", "f6h4", "f6c3", "f6h6", "c6d6", "f3f4", "g1h1", "c6c3", "f6e6", "c6b6", "c6c5", "c6c7", "c6c4", "c6c2", "f6g7", "f6e7", "f6f7", "f6f8", "f6d8", "f6g5", "f6b2", "f6a1", "f6e5", "g2g3", "g2g4", "f6h8", "f6g6"), actualSort);

    }


    @Test
    @Disabled
    public void test03() {
        saveEntry(0xF91593D0EB65C164L, UPPER_BOUND, 1, 3147906084927624L);

        Game game = Game.from(FEN.from("1R3b1k/2p3pp/4qr2/Q7/3p2P1/3P3K/6NP/8 b - - 0 1"))
                .executeMove(Square.f6, Square.f3)
                .executeMove(Square.h3, Square.h4);

        listenerMediator.accept(new SetGameVisitor(game));

        /*
        // Movimientos NO QUIET van primero
        evaluatorCacheArray.write(0xA9370C554A4AB059L, -432325); //e6=QUEEN_BLACK g4=PAWN_WHITE - MoveImp
        evaluatorCacheArray.write(0x2F1F32B49441E175L, -180480); //f3=ROOK_BLACK d3=PAWN_WHITE - MoveImp

        // Movimientos QUIET van despues
        evaluatorCacheArray.write(0x95A2106CBE16BE2FL, -348845); //e6=QUEEN_BLACK e1=null - MoveImp
        evaluatorCacheArray.write(0x1E8AE0EB11C1EF3AL, -109320); //e6=QUEEN_BLACK e2=null - MoveImp
        evaluatorCacheArray.write(0x474641DC0C14FB79L, -107530); //e6=QUEEN_BLACK e5=null - MoveImp
        evaluatorCacheArray.write(0x9FDE36217453B78AL, -105285); //e6=QUEEN_BLACK d5=null - MoveImp
        evaluatorCacheArray.write(0x071B2DBC56B401C6L, -104495); //e6=QUEEN_BLACK a2=null - MoveImp
        evaluatorCacheArray.write(0x594189B86097D249L, -99690);  //e6=QUEEN_BLACK b3=null - MoveImp
        evaluatorCacheArray.write(0x9976C1E4920C1531L, -96725);  //e6=QUEEN_BLACK f5=null - MoveImp
        evaluatorCacheArray.write(0x8F51DDCCAB7A56E2L, -96320);  //e6=QUEEN_BLACK e4=null - MoveImp
        evaluatorCacheArray.write(0xC916C33B2FA45612L, -94345);  //e6=QUEEN_BLACK c4=null - MoveImp
        evaluatorCacheArray.write(0x45ACAF1C4E505F0DL, -93450);  //e6=QUEEN_BLACK e3=null - MoveImp
         */


        listenerMediator.accept(new SetDepthVisitor(3));

        listenerMediator.triggerBeforeSearch();

        listenerMediator.triggerBeforeSearchByDepth();

        List<String> actualSort = toMoveStrList(moveSorterInterior.getOrderedMoves(2));

        assertEquals("[e6h6, e6g4, f3d3, e6e1, e6e2, e6e5, e6d5, e6a2, e6b3, e6f5, e6e4, e6c4, e6e3, e6g6, e6f6, e6d6, e6c6, e6b6, e6a6, e6f7, e6e7, e6d7, e6g8, e6e8, e6c8, f3f1, f3f2, f3h3, f3g3, f3e3, f3f4, f3f5, f3f6, f3f7, h7h5, h7h6, g7g5, g7g6, c7c5, c7c6, h8g8]", actualSort.toString());
    }

    @Test
    public void kmDisabledTest() {
        Game game = Game.from(FEN.from("1R3b1k/2p3pp/4qr2/Q7/3p2P1/3P3K/6NP/8 b - - 0 1"))
                .executeMove(Square.e6, Square.e2);

        listenerMediator.accept(new SetGameVisitor(game));

        //evaluatorCacheArray.write(0x8814FB171AC56D0BL, -26460); // a5c7

        listenerMediator.accept(new SetDepthVisitor(2));

        listenerMediator.triggerBeforeSearchByDepth();

        List<String> actualSort = toMoveStrList(moveSorterInterior.getOrderedMoves(1));

        assertEquals("[b8f8, a5c7, a5a8, a5a7, a5b6, a5a6, a5h5, a5g5, a5f5, a5e5, a5d5, a5c5, a5b5, a5b4, a5a4, a5c3, a5a3, a5d2, a5a2, a5e1, a5a1, g2h4, g2f4, g2e3, g2e1, b8e8, b8d8, b8c8, b8a8, b8b7, b8b6, b8b5, b8b4, b8b3, b8b2, b8b1, g4g5, h3h4, h3g3]",
                actualSort.toString());
    }

    @Test
    public void kmEnabledTest() {
        Game game = Game.from(FEN.from("1R3b1k/2p3pp/4qr2/Q7/3p2P1/3P3K/6NP/8 b - - 0 1"))
                .executeMove(Square.e6, Square.e2);

        listenerMediator.accept(new SetGameVisitor(game));

        //evaluatorCacheArray.write(0x8814FB171AC56D0BL, -26460); // a5c7
        saveEntry(0x337D4750B1C4CD1AL, LOWER_BOUND, 1, 4078092922146620L);
        killerMoves.trackKillerMove(game.getMove(Square.g2, Square.h4), 1);

        listenerMediator.triggerBeforeSearchByDepth();

        List<String> actualSort = toMoveStrList(moveSorterInterior.getOrderedMoves(1));

        assertEquals("[b8f8, a5c7, g2h4, a5a8, a5a7, a5b6, a5a6, a5h5, a5g5, a5f5, a5e5, a5d5, a5c5, a5b5, a5b4, a5a4, a5c3, a5a3, a5d2, a5a2, a5e1, a5a1, g2f4, g2e3, g2e1, b8e8, b8d8, b8c8, b8a8, b8b7, b8b6, b8b5, b8b4, b8b3, b8b2, b8b1, g4g5, h3h4, h3g3]",
                actualSort.toString());
    }

    private void ttWrite(long hash, byte draft, short move, int value, Bound bound) {
        transpositionEntry.setHash(hash);
        transpositionEntry.setDraft(draft);
        transpositionEntry.setMove(move);
        transpositionEntry.setValue(value);
        transpositionEntry.setBound(bound);
        tTable.save(transpositionEntry);
    }

    protected void saveEntry(long hash, Bound bound, int draft, long moveAndValue) {
        short move = AlphaBetaHelper.decodeMove(moveAndValue);
        int value = AlphaBetaHelper.decodeValue(moveAndValue);

        TranspositionEntry entry = new TranspositionEntry()
                .setHash(hash)
                .setBound(bound)
                .setDraft((byte) draft)
                .setMove(move)
                .setValue(value);

        tTable.save(entry);
    }

    private Move getMove(Game game, String moveStr) {
        for (Move move : game.getPossibleMoves()) {
            if (moveStr.equals(move.coordinateEncoding())) {
                return move;
            }
        }
        throw new RuntimeException("No se encontro el movimiento " + moveStr);
    }

    private List<String> toMoveStrList(Iterable<Move> orderedMoves) {
        List<String> result = new ArrayList<>();
        for (Move move : orderedMoves) {
            result.add(move.coordinateEncoding());
        }
        return result;
    }

}
