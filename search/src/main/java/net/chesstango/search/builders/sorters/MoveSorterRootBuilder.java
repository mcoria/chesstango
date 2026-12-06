package net.chesstango.search.builders.sorters;

import net.chesstango.search.sorters.MoveSorter;
import net.chesstango.search.sorters.DegubMoveSorter;
import net.chesstango.search.sorters.RootMoveSorter;

import java.util.LinkedList;
import java.util.List;

/**
 * @author Mauricio Coria
 */
public class MoveSorterRootBuilder extends AbstractMoveSorterBuilder {
    private final RootMoveSorter rootMoveSorter;

    private DegubMoveSorter degubMoveSorter;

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
            degubMoveSorter = new DegubMoveSorter();
        }
    }

    @Override
    protected void setupListeners() {
        if (degubMoveSorter != null) {
            listenerMediator.add(degubMoveSorter);
        }

        listenerMediator.add(rootMoveSorter);
    }

    @Override
    protected void link() {
    }

    @Override
    protected MoveSorter buildSorterChain() {
        List<MoveSorter> chain = new LinkedList<>();

        if (degubMoveSorter != null) {
            chain.add(degubMoveSorter);
        }

        chain.add(rootMoveSorter);

        return linkMoveSorterChain(chain);
    }

}
