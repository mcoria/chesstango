package net.chesstango.search.builders.sorters;

import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.DebugMoveSorter;
import net.chesstango.search.sorters.RootMoveSorter;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveSorterRootBuilder extends AbstractSelMoveSorterBuilder {
    private final RootMoveSorter rootMoveSorter;

    private DebugMoveSorter debugMoveSorter;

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
            debugMoveSorter = new DebugMoveSorter();
        }
    }

    @Override
    protected void setupListeners() {
        if (debugMoveSorter != null) {
            listenerMediator.add(debugMoveSorter);
        }

        listenerMediator.add(rootMoveSorter);
    }

    @Override
    protected void link() {
    }

    @Override
    protected MoveSorter buildSorterChain() {
        List<MoveSorter> chain = new LinkedList<>();

        if (debugMoveSorter != null) {
            chain.add(debugMoveSorter);
        }

        chain.add(rootMoveSorter);

        return linkMoveSorterChain(chain);
    }

}
