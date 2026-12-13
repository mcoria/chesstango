package net.chesstango.search;

import net.chesstango.search.alphabeta.evalcache.EvaluatorCacheArrayTest;
import net.chesstango.search.alphabeta.evalcache.EvaluatorCacheDebugTest;
import net.chesstango.search.alphabeta.killermoves.scores.KillerMoveScorerTest;
import net.chesstango.search.alphabeta.pv.scores.PrincipalVariationMoveScorerTest;
import net.chesstango.search.alphabeta.root.RootMoveEvaluationComparatorTest;
import net.chesstango.search.alphabeta.transposition.TTableComparatorHeadDebugTest;
import net.chesstango.search.alphabeta.transposition.TTableComparatorTailDebugTest;
import net.chesstango.search.alphabeta.transposition.TTableStatisticsCollectorTest;
import net.chesstango.search.alphabeta.transposition.comparators.TranspositionHeadMoveComparatorTest;
import net.chesstango.search.alphabeta.transposition.comparators.TranspositionTailMoveComparatorTest;
import net.chesstango.search.alphabeta.transposition.score.TranspositionHeadMoveScorerTest;
import net.chesstango.search.sorters.*;
import net.chesstango.search.sorters.comparators.DefaultComparatorTest;
import net.chesstango.search.sorters.scores.*;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

/**
 * @author Mauricio Coria
 */
@Suite
@SelectClasses({
        /**
         * Debug
         */
        DebugMoveSorterTest.class,
        TTableComparatorHeadDebugTest.class,
        TTableComparatorTailDebugTest.class,
        EvaluatorCacheDebugTest.class,
        EvaluatorCacheArrayTest.class,

        /**
         * Comparators
         */
        DefaultComparatorTest.class,
        TranspositionHeadMoveComparatorTest.class,
        TranspositionTailMoveComparatorTest.class,
        RootMoveEvaluationComparatorTest.class,

        /**
         * Sorters
         */
        NodeMoveSorterTest.class,
        NodeSorter01Test.class,
        NodeSorter02Test.class,
        NodeSorter03Test.class,
        NodeMoveSorterInteriorTest.class,

        /**
         * Collectors
         */
        TTableStatisticsCollectorTest.class,

        /**
         * Scorers
         */
        PrincipalVariationMoveScorerTest.class,
        TranspositionHeadMoveScorerTest.class,
        PromotionScorerTest.class,
        RecaptureScorer.class,
        KillerMoveScorerTest.class,
        MvvLvaScorerTest.class,
        JumpScorerTest.class,
        DefaultScorerTest.class,
        SelNodeMoveSorterTest.class
})
public class SorterTestSuite {

}
