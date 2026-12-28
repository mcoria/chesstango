package net.chesstango.uci.engine;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.chesstango.engine.Config;
import net.chesstango.engine.TangoSearchListener;
import net.chesstango.engine.Session;
import net.chesstango.engine.Tango;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.goyeneche.AbstractUCIEngine;
import net.chesstango.goyeneche.UCICommand;
import net.chesstango.goyeneche.UCIEngine;
import net.chesstango.goyeneche.requests.*;
import net.chesstango.goyeneche.responses.UCIResponse;
import net.chesstango.goyeneche.stream.UCIOutputStreamEngineExecutor;

import java.io.File;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The UciTango class operates as a context within the state design pattern, encapsulating the state-dependent behavior
 * of a UCI-based chess engine. Each state (e.g., WaitCmdUciState, ReadyState) represents specific engine behavior
 * and transitions dynamically at runtime, allowing for flexible and extensible state management.
 * <p>
 * This design ensures each state manages its own behavior and transitions, decoupling the logic for each stage
 * of the engine's lifecycle while maintaining a centralized context within the UciTango class.
 *
 * @author Mauricio Coria
 */
@Slf4j
public class UciTango extends AbstractUCIEngine {
    private final UCIOutputStreamEngineExecutor engineExecutor;

    private final Tango tango;

    // Represents the current state of the engine. This is the key variable where the state pattern is applied,
    // allowing behavior to change dynamically at runtime based on the current state.
    @Getter(AccessLevel.PACKAGE)
    private volatile UCIEngine currentState;

    @Getter
    private volatile Session session;

    public UciTango() {
        this(Config.create().setAsyncSearch(true), Tango::open);
    }

    public UciTango(Config config) {
        this(config, Tango::open);
    }

    UciTango(Config config, Function<Config, Tango> tangoFactory) {
        UCIEngine messageExecutor = new UCIEngine() {
            @Override
            public void do_uci(ReqUci cmdUci) {
                currentState.do_uci(cmdUci);
            }

            @Override
            public void do_isReady(ReqIsReady cmdIsReady) {
                currentState.do_isReady(cmdIsReady);
            }

            @Override
            public void do_setOption(ReqSetOption cmdSetOption) {
                currentState.do_setOption(cmdSetOption);
            }

            @Override
            public void do_newGame(ReqUciNewGame cmdUciNewGame) {
                currentState.do_newGame(cmdUciNewGame);
            }

            @Override
            public void do_position(ReqPosition cmdPosition) {
                currentState.do_position(cmdPosition);
            }

            @Override
            public void do_go(ReqGo cmdGo) {
                currentState.do_go(cmdGo);
            }

            @Override
            public void do_stop(ReqStop cmdStop) {
                currentState.do_stop(cmdStop);
            }

            @Override
            public void do_quit(ReqQuit cmdQuit) {
                currentState.do_quit(cmdQuit);
            }
        };

        this.engineExecutor = new UCIOutputStreamEngineExecutor(messageExecutor);

        this.tango = tangoFactory.apply(config);

        // State pattern initialization: different state instances are created and linked with one another to
        // represent the allowable transitions within the state lifecycle of the engine.
        WaitCmdUciState waitCmdUciState = new WaitCmdUciState(this, config);
        WaitCmdPositionState waitCmdPositionState = new WaitCmdPositionState(this);
        WaitCmdGoState waitCmdGoState = new WaitCmdGoState(this);
        SearchingState searchingState = new SearchingState(this);

        waitCmdUciState.setWaitCmdPositionState(waitCmdPositionState);

        waitCmdPositionState.setWaitCmdGoState(waitCmdGoState);

        waitCmdGoState.setSearchingState(searchingState);
        waitCmdGoState.setWaitCmdPositionState(waitCmdPositionState);

        searchingState.setWaitCmdPositionState(waitCmdPositionState);

        // set the initial state to wait for the UCI command
        changeState(waitCmdUciState);
    }


    @Override
    public void close() {
        try {
            if (tango != null) {
                tango.close();
            }
        } catch (Exception e) {
            log.error("Failed to close tango", e);
        }
    }

    @Override
    public synchronized void accept(UCICommand command) {
        log.debug("tango << {}", command);
        engineExecutor.accept(command);
    }

    // Package visibility is used here because this method is intended to be accessed only by other engine-state classes
    // within the same package (e.g., state classes like ReadyState or EndState) to enable state transitions and responses.
    synchronized void reply(UCIEngine newState, UCICommand command) {
        log.debug("tango >> {}", command);
        changeState(newState);
        reply(command);
    }


    /**
     * This method has package visibility to allow specific state classes within the same package to modify the
     * engine's current state in a controlled manner. For example:
     * <p>
     * ReadyState readyState = new ReadyState(this, tango);
     * readyState.setWaitCmdGoState(waitCmdGoState);
     * uciTango.changeState(readyState);
     * <p>
     * External classes cannot call this method, ensuring the state transitions are limited to valid contexts
     * within the same package.
     */
    synchronized void changeState(UCIEngine newState) {
        log.trace("Changing state from {} to {}", currentState != null ? currentState.getClass().getSimpleName() : "-", newState.getClass().getSimpleName());
        currentState = newState;
    }

    void clearSession() {
        session = null;
    }

    void newSession(FEN fen) {
        session = tango.newSession(fen);
    }

    boolean isSession(FEN fen) {
        return session != null && Objects.equals(session.getFen(), fen);
    }

    void setSessionMoves(List<String> moves) {
        session.setMoves(moves);
    }

    void stopSearching() {
        session.stopSearching();
    }

    void goInfinite() {
        session.goInfinite().exceptionally(e -> {
            log.error("Error during goInfinite", e);
            System.exit(-1);
            return null;
        });
    }

    void goDepth(int depth) {
        session.goDepth(depth).exceptionally(e -> {
            log.error("Error during goDepth", e);
            System.exit(-1);
            return null;
        });
    }

    void goTime(int timeOut) {
        session.goTime(timeOut).exceptionally(e -> {
            log.error("Error during goTime", e);
            System.exit(-1);
            return null;
        });
    }

    void goFast(int wTime, int bTime, int wInc, int bInc) {
        session.goFast(wTime, wInc, bTime, bInc).exceptionally(e -> {
            log.error("Error during goTime", e);
            System.exit(-1);
            return null;
        });
    }

    void setEngineListener(TangoSearchListener tangoSearchListener) {
        session.setTangoSearchListener(tangoSearchListener);
    }

    void setPolyglotFile(String polyglotFileStr) {
        try {
            Path polyglotFile = Path.of(polyglotFileStr);
            tango.setPolyglotFile(polyglotFile);
        } catch (InvalidPathException e) {
            log.error("Invalid PolyglotFile value: " + polyglotFileStr, e);
            reply(UCIResponse.info(String.format("string Invalid PolyglotFile value '%s'. %s", polyglotFileStr, e.getMessage())));
        }
    }

    void setSyzygyPath(String syzygyPathStr) {
        if (syzygyPathStr != null && !syzygyPathStr.isEmpty()) {
            try {
                Set<Path> syzygyDirs = Arrays
                        .stream(syzygyPathStr.split(File.pathSeparator))
                        .filter(dir -> !dir.isEmpty())
                        .map(Paths::get)
                        .collect(Collectors.toSet());

                tango.setSyzygyPath(syzygyDirs);
            } catch (InvalidPathException e) {
                log.error("Invalid SyzygyPath value: " + syzygyPathStr, e);
                reply(UCIResponse.info(String.format("string Invalid SyzygyPath value '%s'. %s", syzygyPathStr, e.getMessage())));
            }
        }
    }

    void setHashSize(String hashSizeStr) {
        try {
            int hashSize = Integer.parseInt(hashSizeStr);
            if (hashSize < 1 || hashSize > 1024) {
                throw new NumberFormatException("Hash size must be between 1 and 1024");
            }
            tango.setHashSize(hashSize);
        } catch (NumberFormatException e) {
            log.error("Invalid Hash value: " + hashSizeStr, e);
            reply(UCIResponse.info(String.format("string Invalid Hash value '%s'. %s", hashSizeStr, e.getMessage())));
        }
    }
}
