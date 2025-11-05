package util;

import java.awt.*;
import java.awt.event.AWTEventListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.Timer;
import java.util.TimerTask;

public final class IdleKiller {
    private final Frame owner;
    private volatile long lastAction = System.currentTimeMillis();

    private volatile boolean paused = false;
    private volatile long pauseStartedAt = 0L;

    private final Timer timer = new Timer(true);
    
    private Dialog countdownDialog = null;
    private Label countdownLabel = null;

    public IdleKiller(Frame owner) {
        this.owner = owner;

        Toolkit.getDefaultToolkit().addAWTEventListener((AWTEvent e) -> {
            if (e instanceof MouseEvent || e instanceof KeyEvent) signalUserActivity();
        }, AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.KEY_EVENT_MASK);

        timer.scheduleAtFixedRate(new TimerTask() {
            @Override public void run() {
                if (paused) return;

                long idleMs = System.currentTimeMillis() - lastAction;
                if (idleMs >= 60_000) {
                	owner.dispose();
                    System.exit(0);
                } else if (idleMs >= 55_000) {
                    int left = (int)((60_000 - idleMs) / 1000);
                    EventQueue.invokeLater(() -> showOrUpdateCountdown(left));
                } else {
                    EventQueue.invokeLater(() -> hideCountdown());
                }
            }
        }, 1000, 1000);
    }

    public void signalUserActivity() { 
        lastAction = System.currentTimeMillis();
        hideCountdown(); 
    }

    public void setPaused(boolean on) {
        if (on && !paused) {
            paused = true;
            pauseStartedAt = System.currentTimeMillis();
        } else if (!on && paused) {
            long pausedMs = Math.max(0, System.currentTimeMillis() - pauseStartedAt);
            lastAction += pausedMs;
            paused = false;
        }
    }

    public void pauseWhile(Runnable r) {
        setPaused(true);
        try { r.run(); } finally { setPaused(false); }
    }

    // countdown
    private void showOrUpdateCountdown(int secondsLeft) {
        if (countdownDialog == null) {
            countdownDialog = new Dialog(owner, "Inactivity", true);
            countdownDialog.setLayout(new FlowLayout());
            countdownLabel = new Label();
            countdownDialog.add(countdownLabel);

            Button cont = new Button("Nastavi");
            cont.addActionListener(ae -> { signalUserActivity(); countdownDialog.setVisible(false); });
            countdownDialog.add(cont);

            countdownDialog.setSize(360,120);
            countdownDialog.setLocationRelativeTo(owner);

            new Thread(() -> countdownDialog.setVisible(true)).start();
        }
        if (countdownLabel != null) {
            countdownLabel.setText("Closing in... " + (secondsLeft+1) + " s. Continue?");
        }
    }

    private void hideCountdown() {
        if (countdownDialog != null) {
            countdownDialog.setVisible(false);
            countdownDialog.dispose();
            countdownDialog = null;
            countdownLabel = null;
        }
    }
}