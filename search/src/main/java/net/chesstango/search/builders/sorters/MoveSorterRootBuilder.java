package net.chesstango.search.builders.sorters;

import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.MoveSorterDebug;
import net.chesstango.search.sorters.NodeMoveSorter;
import net.chesstango.search.sorters.RootMoveSorter;
import net.chesstango.search.sorters.comparators.DefaultMoveComparator;
import net.chesstango.search.sorters.groupsorters.CatchAllSortGroup;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveSorterRootBuilder extends AbstractMoveSorterBuilder {
    private final RootMoveSorter rootMoveSorter;

    private MoveSorterDebug moveSorterDebug;

    private boolean withDebugSearchTree;

    public MoveSorterRootBuilder() {
        this.rootMoveSorter = new RootMoveSorter();
    }

    @Override
    public MoveSorterBuilder withIterativeDeepening() {
        return this;
    }

    @Override
    public MoveSorterRootBuilder withDebugSearchTree() {
        this.withDebugSearchTree = true;
        return this;
    }

    @Override
    protected void buildObjects() {
        if (withDebugSearchTree) {
            moveSorterDebug = new MoveSorterDebug();
        }
    }

    @Override
    protected void setupListeners() {
        if (moveSorterDebug != null) {
            listenerMediator.add(moveSorterDebug);
        }

        listenerMediator.add(rootMoveSorter);
    }

    @Override
    protected void link() {
    }

    @Override
    protected MoveSorter buildSorterChain() {
        List<MoveSorter> chain = new LinkedList<>();

        if (moveSorterDebug != null) {
            chain.add(moveSorterDebug);
        }

        chain.add(rootMoveSorter);

        return linkMoveSorterChain(chain);
    }

}
