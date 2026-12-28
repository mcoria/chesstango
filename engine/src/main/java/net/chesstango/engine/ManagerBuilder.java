package net.chesstango.engine;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ScheduledExecutorService;

/**
 * @author Mauricio Coria
 */
@Slf4j
class ManagerBuilder {
    private final TangoFactory tangoFactory;

    private Config config;


    ManagerBuilder(TangoFactory tangoFactory) {
        this.tangoFactory = tangoFactory;
    }

    public ManagerBuilder withConfig(Config config) {
        this.config = config;
        return this;
    }

    public Manager build() {
        log.info("Building Manager");

        if (config.getAsyncSearch() == null) {
            throw new IllegalArgumentException("Async search must be set");
        }

        if (config.getInfiniteDepth() <= 0) {
            throw new IllegalArgumentException("Infinite depth must be greater than 0");
        }

        SearchByTree searchByTree = tangoFactory.createSearchByTree(config);

        SearchByAggregator searchByAggregator = tangoFactory.createSearchByAggregator(config, searchByTree);

        SearchInvoker searchInvoker = config.getAsyncSearch()
                ? tangoFactory.createSearchInvokerAsync(searchByAggregator, tangoFactory.createExecutorService())
                : tangoFactory.createSearchInvokerSync(searchByAggregator);

        TimeMgmt timeMgmt = tangoFactory.createTimeMgmt();

        ScheduledExecutorService timeOutExecutor = tangoFactory.createScheduledExecutorService();

        return tangoFactory.createSearchManager(config.getInfiniteDepth(), searchByTree, searchByAggregator, timeMgmt, searchInvoker, timeOutExecutor);
    }


}
