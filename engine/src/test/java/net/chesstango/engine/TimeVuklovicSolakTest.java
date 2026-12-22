package net.chesstango.engine;

import net.chesstango.board.Game;
import net.chesstango.gardel.fen.FEN;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author Mauricio Coria
 */
public class TimeVuklovicSolakTest {
    private final static int TIME_OUT = 1000; // Cuando resta 1 segundo lo considero como time-out

    private TimeVuklovicSolak timeVuklovicSolak;

    @BeforeEach
    public void setup() {
        timeVuklovicSolak = new TimeVuklovicSolak();
    }


    @Test
    public void materialTest() {
        Game game = Game.from(FEN.START_POSITION);

        int material = timeVuklovicSolak.material(game);

        assertEquals(78, material);
    }

    @Test
    @Disabled
    public void expectedHalfMovesLeftTest() {
        System.out.printf("Material,\texpectedHalfMovesLeft%n");
        for (int i = 78; i >= 0; i--) {
            System.out.printf("%d, \t %d%n", i, timeVuklovicSolak.expectedHalfMovesLeft(i));
        }
    }
}
