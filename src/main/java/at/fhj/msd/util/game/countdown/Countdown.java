package at.fhj.msd.util.game.countdown;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class Countdown {

    private Thread countdownThread;
    private volatile boolean stopTimer = false;
    private CountdownListener listener;

    @FXML
    Label lblTimer;

    public Countdown(CountdownListener listener, Label lblTimer) {
        this.listener = listener;
        this.lblTimer = lblTimer;
    }

    /**
     * Starts a countdown timer from 10 to 0, updating the UI label every second.
     * <p>
     * The timer runs on a separate thread to avoid blocking the JavaFX Application
     * Thread, ensuring the UI remains responsive during the countdown.
     * </p>
     * <p>
     * A volatile boolean member variable {@code stopTimer} is used to safely
     * communicate between threads whether the timer should stop prematurely. The
     * {@code volatile} keyword guarantees that changes to this variable are
     * immediately visible to all threads, preventing cached or stale values being
     * used.
     * </p>
     * <p>
     * Inside the timer thread, a for-loop counts down from 10 to 0.
     * Each iteration first checks if the thread was interrupted or if
     * {@code stopTimer} was set to true, in which case the timer stops early by
     * returning from the method.
     * </p>
     * <p>
     * To update the UI safely from the background thread,
     * {@code Platform.runLater()} is used.
     * Because the lambda expression captures the loop variable, a final copy
     * {@code current} is created to avoid issues with variable mutation in the
     * lambda's closure.
     * </p>
     * <p>
     * When the countdown reaches 0, the {@code update(null)} method is called,
     * which can be used to handle the case where the current player failed to make
     * a move before time ran out.
     * </p>
     * <p>
     * After updating the UI, the thread sleeps for 1 second (1000 ms) to create the
     * delay between each countdown step.
     * </p>
     * <p>
     * If the sleep is interrupted, the exception is caught, logged, and the thread
     * exits, stopping the timer.
     * </p>
     * <p>
     * This timer can be cleanly stopped at any time by calling
     * {@link #cancelTime()},
     * which uses both a volatile stop flag and thread interruption to stop
     * promptly and safely.
     * </p>
     */
    public void timer() {

        stopTimer = false;
        countdownThread = new Thread(() -> {
            for (int i = 10; i >= 0; i--) {
                if (Thread.currentThread().isInterrupted() || stopTimer) {
                    return;
                }
                final int current = i;
                Platform.runLater(() -> {

                    lblTimer.setText(Integer.toString(current));

                    if (current == 0) {
                        listener.update(null);
                    }
                });
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });
        countdownThread.start();

    }

    /**
     * Stops the running countdown timer.
     * 
     * This is done in two steps:
     * 1. The volatile boolean flag {@code stopTimer} is set to true.
     * This acts as a "stop signal" or "flag" to notify the timer thread
     * that it should stop running. Because the variable is volatile,
     * any change to it is immediately visible to all threads, ensuring
     * that the timer thread reads the updated value from main memory
     * rather than from a cached copy.
     * 
     * Note: Setting this flag alone does not wake the thread if it is currently
     * sleeping (e.g., inside {@code Thread.sleep()}). The thread will only
     * stop after waking up naturally and checking the flag.
     * 
     * 2. If the timer thread (countdownThread) is still running, it is also
     * interrupted using {@code interrupt()}. This is important because
     * the timer thread spends most of its time sleeping (via
     * {@code Thread.sleep()}).
     * When a thread is sleeping, it is blocked and cannot immediately check
     * the stop flag. By calling {@code interrupt()}, the sleeping thread is
     * "woken up" prematurely by causing {@code Thread.sleep()} to throw
     * an {@code InterruptedException}. This allows the timer thread to quickly
     * exit its sleep, check the stop flag, and terminate without waiting
     * for the sleep duration to finish naturally.
     * 
     * Together, setting the volatile flag and interrupting the thread ensure
     * that the timer stops both reliably and promptly.
     */
    public void cancelTime() {
        stopTimer = true;
        if (countdownThread != null) {
            countdownThread.interrupt();
        }
    }
}
