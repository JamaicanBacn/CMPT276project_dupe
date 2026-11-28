package game.engine;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;

public class TimerTest {
    private Timer timer;

    @BeforeEach
    void setUpTimer() {
        timer = new Timer();
    }

    @Test
    void TimerStart() {
        timer.start();
        assertTrue(timer.isRunning());
    }

    @Test
    void testTimerValue() {
        timer.start();

        timer.tick(1.5f);
        timer.tick(2.0f);

        assertEquals(3.5f, timer.getElapsed());
    }

    @Test
    void testTimerStop() {
        timer.start();
        timer.tick(5.0f);

        timer.stop();
        timer.tick(5.0f);

        assertFalse(timer.isRunning());
        assertEquals(5.0f, timer.getElapsed());
    }

    @Test
    void testTimerResume() {
        timer.start();
        timer.tick(2.0f);

        timer.stop();

        timer.start();
        timer.tick(1.5f);

        assertEquals(3.5f, timer.getElapsed());
        assertTrue(timer.isRunning());
    }

    @Test
    void testTimerReset() {
        timer.start();
        timer.tick(5.0f);

        timer.reset();

        assertEquals(0.0f, timer.getElapsed());
        assertFalse(timer.isRunning());
    }

}