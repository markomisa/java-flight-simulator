package ui;

import model.Airport;
import model.Flight;
import util.IdleKiller;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import static java.lang.Math.*;

public final class MyMapCanvas extends Canvas {
    // podaci
    private Collection<Airport> airports = Collections.<Airport>emptyList();
    private Collection<Flight>  flights  = Collections.<Flight>emptyList();
    private Set<String> visibleCodes     = new HashSet<String>();

    // selekcija
    private final Set<String> selected = new HashSet<String>();

    // simulacija
    private volatile boolean simRunning = false;
    private volatile int simMinutes = 0;          
    private int minutesPerTick = 2;               
    private static final int STEP_MS = 200;       // nit tick

    
    private final Map<Flight,Integer> effStart = new HashMap<>();

    private static int floor10(int m){ return (m/10)*10; }
    private static int next10(int m){ return (m+10) % 1440; }
    
    // treperenje selekcije
    private boolean blinkOn = false;
    private int blinkAccumMs = 0;
    private static final int BLINK_MS = 350;


    private final IdleKiller idleKiller;
    private Label simTimeLabel;

    // dimenzije
    private static final int PAD        = 10;
    private static final int PLANE_SIZE = 8;
    private static final int PICK_R     = 8;   // poluprečnik za detekciju
    
    // nit petlje
    private final Thread loopThread;

    public MyMapCanvas(IdleKiller idleKiller) {
        this.idleKiller = idleKiller;
        setBackground(Color.white);

        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleClick(e.getPoint()); }
        });

        // glavna nit
        loopThread = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    while (true) {
                        Thread.sleep(STEP_MS);

                        // vreme
                        if (simRunning) {
                            simMinutes = (simMinutes + minutesPerTick) % (24*60);
                        }

                        // blinkovanje
                        if (!selected.isEmpty()) {
                            blinkAccumMs += STEP_MS;
                            if (blinkAccumMs >= BLINK_MS) {
                                blinkAccumMs = 0;
                                blinkOn = !blinkOn;
                            }
                        } else {
                            blinkOn = false;
                            blinkAccumMs = 0;
                        }

                        if (simTimeLabel != null) {
                            simTimeLabel.setText(formatTime(simMinutes));
                        }
                        repaint();
                    }
                } catch (InterruptedException ie) {}
            }
        });
        loopThread.setDaemon(true);
        loopThread.start();
    }

    
    // data funkcije 
    
    public void setData(Collection<Airport> airports, Set<String> visible) {
        this.airports = (airports != null) ? airports : Collections.<Airport>emptyList();
        this.visibleCodes = (visible != null) ? new HashSet<String>(visible) : new HashSet<String>();
        // skini selekcije koje više nisu vidljive
        for (Iterator<String> it = selected.iterator(); it.hasNext();) {
            if (!this.visibleCodes.contains(it.next())) it.remove();
        }
        updateIdlePause();
        repaint();
    }

    public void setFlights(Collection<Flight> flights) {
        this.flights = (flights != null) ? flights : Collections.<Flight>emptyList();
        recomputeEffStarts();   // <<< novo
        repaint();
    }


    public void setSimTimeLabel(Label lbl) { this.simTimeLabel = lbl; }

    public void startSim()  { recomputeEffStarts(); simRunning = true; if (idleKiller != null) idleKiller.setPaused(true); }
    public void pauseSim()  { simRunning = false;  if (idleKiller != null) idleKiller.setPaused(false); }
    public void resetSim()  { simMinutes = 0; repaint(); if (simTimeLabel != null) simTimeLabel.setText(formatTime(0)); }

    public int  getSimMinutes(){ return simMinutes; }

    public void clearSelection() {
        if (!selected.isEmpty()) {
            selected.clear();
            updateIdlePause();
            repaint();
        }
    }

    // selekcija 
    private void handleClick(Point p) {
        String hit = hitTest(p);
        if (hit == null) { clearSelection(); return; }
        if (selected.contains(hit)) selected.remove(hit);
        else selected.add(hit);
        updateIdlePause();
        repaint();
    }

    private String hitTest(Point p) {
        Dimension sz = getSize();
        int size = min(sz.width, sz.height) - 2 * PAD;
        if (size < 40) return null;

        int ox = (sz.width - size) / 2;
        int oy = (sz.height - size) / 2;

        int half = max(PICK_R, 12 / 2);
        for (Airport a : airports) {
            if (!visibleCodes.contains(a.getId())) continue;
            Point sp = toScreen(a.getX(), a.getY(), ox, oy, size);
            Rectangle box = new Rectangle(sp.x - half, sp.y - half, half*2, half*2);
            if (box.contains(p)) return a.getId();
        }
        return null;
    }

    private void updateIdlePause() {
        if (idleKiller != null) idleKiller.setPaused(!selected.isEmpty());
    }

    //crtanje
    
    @Override
    public void paint(Graphics g0) {
    	
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      
        Dimension d = getSize();
        g.setColor(Color.white);
        g.fillRect(0, 0, d.width, d.height);

        int size = min(d.width, d.height) - 2 * PAD;
        if (size < 40) return;
        int ox = (d.width - size) / 2;
        int oy = (d.height - size) / 2;

        // ploča + okvir
        g.setColor(new Color(230,230,230));
        g.fillRect(ox, oy, size, size);
        g.setColor(new Color(80,80,80));
        g.drawRect(ox, oy, size, size);

        // mreža 
        g.setColor(new Color(210,210,210));
        for (int deg = -60; deg <= 60; deg += 60) {
            int sx = degToScreenX(deg, ox, size);
            int sy = degToScreenY(deg, oy, size);
            g.drawLine(sx, oy, sx, oy + size);
            g.drawLine(ox, sy, ox + size, sy);
        }

        //  letovi
        drawFlights(g, ox, oy, size);

        //  aerodromi
        drawAirports(g, ox, oy, size);
    }

    private void drawFlights(Graphics2D g, int ox, int oy, int size) {
        for (Flight f : flights) {
            Airport A = f.getOrigin(), B = f.getDestination();
            if (A == null || B == null) continue;
            if (!visibleCodes.contains(A.getId()) || !visibleCodes.contains(B.getId())) continue;

            Point pA = toScreen(A.getX(), A.getY(), ox, oy, size);
            Point pB = toScreen(B.getX(), B.getY(), ox, oy, size);

            // ruta uvek siva
            g.setColor(new Color(160,160,160));
            g.drawLine(pA.x, pA.y, pB.x, pB.y);

            int start = effStart.getOrDefault(f, f.getDepTimeMins());
            int dur   = f.getDuration();
            int end   = (start + dur) % 1440;

            boolean active = (start <= end)
                    ? (simMinutes >= start && simMinutes <= end)
                    : (simMinutes >= start || simMinutes <= end);

            if (active) {
                // linija leta
                g.setColor(new Color(60,120,215));
                g.drawLine(pA.x, pA.y, pB.x, pB.y);

                // procenat leta 0 do 1
                double t;
                if (start <= end) {
                    t = (simMinutes - start) / (double) dur;
                } else {
                    int dt = (simMinutes >= start) ? (simMinutes - start) : (simMinutes + 1440 - start);
                    t = dt / (double) dur;
                }
                t = max(0.0, min(1.0, t));

                int x = (int) round(pA.x + (pB.x - pA.x) * t);
                int y = (int) round(pA.y + (pB.y - pA.y) * t);

                // avion
                int s = 8, hs = s/2;
                g.setColor(Color.blue);
                g.fillOval(x - hs, y - hs, s, s);
            }
        }
    }

    private void drawAirports(Graphics2D g, int ox, int oy, int size) {
        for (Airport a : airports) {
            if (!visibleCodes.contains(a.getId())) continue;
            Point p = toScreen(a.getX(), a.getY(), ox, oy, size);

            int s = 12, hs = s/2;
            boolean sel = selected.contains(a.getId());

            if (sel && blinkOn) {
                g.setColor(Color.red);
                g.fillRect(p.x - hs - 1, p.y - hs - 1, s + 1, s + 1);
                
            }else {
            	g.setColor(Color.gray);
                g.fillRect(p.x - hs, p.y - hs, s, s);
            }
            
            g.setColor(Color.black);
            g.drawString(a.getId(), p.x + hs + 4, p.y - hs - 2);
        }
    }

    private void recomputeEffStarts() {
        effStart.clear();
        Map<String, Set<Integer>> used = new HashMap<>();
        java.util.List<Flight> sorted = new ArrayList<>(flights);
        sorted.sort(Comparator.comparingInt(Flight::getDepTimeMins)); 

        for (Flight f : sorted) {
            if (f.getOrigin() == null) continue;
            String from = f.getOrigin().getId();
            used.putIfAbsent(from, new HashSet<>());
            Set<Integer> slots = used.get(from);

            int want = floor10(f.getDepTimeMins());
            int actual = want;
            int guard = 0;
            while (slots.contains(actual) && guard++ < 200) actual = next10(actual);

            slots.add(actual);
            effStart.put(f, actual);
        }
    }

    
    // koordinate
    private static Point toScreen(double xDeg, double yDeg, int ox, int oy, int size) {
        double k = size / 180.0;
        int sx = ox + (int) round((xDeg + 90.0) * k);
        int sy = oy + (int) round((90.0 - yDeg) * k);
        return new Point(sx, sy);
    }
    private static int degToScreenX(int deg, int ox, int size) {
        double k = size / 180.0;
        return ox + (int) round((deg + 90.0) * k);
    }
    private static int degToScreenY(int deg, int oy, int size) {
        double k = size / 180.0;
        return oy + (int) round((90.0 - deg) * k);
    }

    private static String formatTime(int mins) {
        int h = (mins / 60) % 24, m = mins % 60;
        return String.format("Sim time: %02d:%02d", h, m);
    }
}