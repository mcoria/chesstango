package net.chesstango.uci.engine;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.chesstango.engine.SearchResponse;
import net.chesstango.gardel.fen.FEN;
import net.chesstango.goyeneche.UCIEngine;
import net.chesstango.goyeneche.requests.*;
import net.chesstango.goyeneche.responses.UCIResponse;

/**
 * The WaitCmdGoState class represents a specific state in the State design pattern implementation for the UCI engine workflow in a chess engine.
 * It handles the "go" command and transitions the UCI engine to the SearchingState after processing the command.
 *
 * @author Mauricio Coria
 */
@Slf4j
class WaitCmdGoState implements UCIEngine {
    private final ReqGoExecutor cmdGoExecutor;

    private final UciTango uciTango;

    @Setter
    private WaitCmdPositionState waitCmdPositionState;

    @Setter
    private SearchingState searchingState;


    WaitCmdGoState(UciTango uciTango) {
        this.cmdGoExecutor = new ReqGoExecutor() {
            @Override
            public void go(ReqGoInfinite cmdGoInfinite) {
                goInfinite();
            }

            @Override
            public void go(ReqGoDepth cmdGoDepth) {
                goDepth(cmdGoDepth.getDepth());
            }

            @Override
            public void go(ReqGoTime cmdGoTime) {
                goTime(cmdGoTime.getTimeOut());
            }

            @Override
            public void go(ReqGoFast cmdGoFast) {
                goFast(cmdGoFast.getWTime(), cmdGoFast.getBTime(), cmdGoFast.getWInc(), cmdGoFast.getBInc());
            }
        };

        this.uciTango = uciTango;
    }

    @Override
    public void do_go(ReqGo cmdGo) {
        uciTango.setEngineListener(searchingState);

        uciTango.changeState(searchingState);

        cmdGo.execute(cmdGoExecutor);
    }

    @Override
    public void do_isReady(ReqIsReady cmdIsReady) {
        uciTango.reply(this, UCIResponse.readyok());
    }

    @Override
    public void do_position(ReqPosition cmdPosition) {
        FEN startPosition = ReqPosition.CmdType.STARTPOS == cmdPosition.getType()
                ? FEN.START_POSITION
                : FEN.from(cmdPosition.getFen());

        if (!uciTango.isSession(startPosition)) {
            uciTango.newSession(startPosition);
        }

        uciTango.setSessionMoves(cmdPosition.getMoves());
    }

    @Override
    public void do_newGame(ReqUciNewGame reqUciNewGame) {
        uciTango.clearSession();
        uciTango.changeState(waitCmdPositionState);
    }

    @Override
    public void do_quit(ReqQuit cmdQuit) {
        uciTango.changeState(new EndState());
    }


    void goInfinite() {
        uciTango
                .getSession()
                .goInfinite()
                .thenApply(this::reply)
                .exceptionally(e -> handleGoException("goInfinite", e));
    }


    void goDepth(int depth) {
        uciTango.getSession()
                .goDepth(depth)
                .thenApply(this::reply)
                .exceptionally(e -> handleGoException("goDepth", e));
    }

    void goTime(int timeOut) {
        uciTango.getSession()
                .goTime(timeOut)
                .thenApply(this::reply)
                .exceptionally(e -> handleGoException("goTime", e));
    }

    void goFast(int wTime, int bTime, int wInc, int bInc) {
        uciTango.getSession()
                .goFast(wTime, wInc, bTime, bInc)
                .thenApply(this::reply)
                .exceptionally(e -> handleGoException("goFast", e));
    }

    Void handleGoException(String goName, Throwable e) {
        log.error("Error during {}", goName, e);
        System.exit(-1);
        return null;
    }

    Void reply(SearchResponse response) {
        String selectedMoveStr = response.move().coordinateEncoding();

        uciTango.reply(waitCmdPositionState, UCIResponse.bestMove(selectedMoveStr));

        return null;
    }
}
