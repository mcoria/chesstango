package net.chesstango.search.sorters.scores;

import net.chesstango.search.sorters.comparators.DefaultComparator;
import org.junit.jupiter.api.BeforeEach;

/**
 * @author Mauricio Coria
 */
public class DefaultScorerIntegrationTest {

    private DefaultComparator defaultComparator;

    @BeforeEach
    public void setUp() {
        defaultComparator = new DefaultComparator();
    }
}
