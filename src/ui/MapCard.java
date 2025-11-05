package ui;
import model.*;
import util.IdleKiller;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.util.HashSet;
import java.util.Set;

public final class MapCard extends Panel {
    private final Panel cards;
    private final World world;
    private final IdleKiller idleKiller;

    private final Panel checkPanel = new Panel(new GridLayout(0,1));
    private final ScrollPane checkScroll = new ScrollPane();
    private final MyMapCanvas mapCanvas;

    private final Button backBtn  = new Button("← Back");
    private final Button startBtn = new Button("Start");
    private final Button pauseBtn = new Button("Pause");
    private final Button resetBtn = new Button("Reset");
    private final Label  simLbl   = new Label("Sim time: 00:00");
    
    private final Set<String> visibleCodes = new HashSet<String>();
    private static final Color APP_BG = new Color(230,240,250);

    public MapCard(Panel cards, World world, IdleKiller idleKiller) {
        super(new BorderLayout());
        this.cards = cards;
        this.world = world;
        this.idleKiller = idleKiller;
        setBackground(APP_BG);

        this.mapCanvas = new MyMapCanvas(idleKiller);
        mapCanvas.setSimTimeLabel(simLbl);
        
        populateMapCard();

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentShown(java.awt.event.ComponentEvent e) {
                refreshFromWorld();
                validate();
                repaint();
            }
        });
    }

    private void populateMapCard() {
    	// west - checklist
        checkScroll.add(checkPanel);
        checkScroll.setPreferredSize(new Dimension(240,1));
        Panel left = new Panel(new BorderLayout());
        left.setBackground(APP_BG);
        Label vis = new Label("Visibility:");
        left.add(vis, BorderLayout.NORTH);
        left.add(checkScroll, BorderLayout.CENTER);
        add(left, BorderLayout.WEST);
     
        // center - mapa
        add(mapCanvas, BorderLayout.CENTER);

        // south - kontrole
        Panel buttonPanel = new Panel();
        buttonPanel.setBackground(APP_BG);
        
        buttonPanel.add(backBtn);
        buttonPanel.add(startBtn);
        buttonPanel.add(pauseBtn); 
        buttonPanel.add(resetBtn);
        buttonPanel.add(simLbl);

        add(buttonPanel, BorderLayout.SOUTH);

        // dugmad
        backBtn.addActionListener(e -> {
            mapCanvas.pauseSim();
            mapCanvas.clearSelection();
            ((CardLayout) cards.getLayout()).show(cards, "input");
            cards.revalidate(); cards.repaint();
        });
        startBtn.addActionListener(e -> mapCanvas.startSim());
        pauseBtn.addActionListener(e -> mapCanvas.pauseSim());
        resetBtn.addActionListener(e -> mapCanvas.resetSim());
    }
    

    public void refreshFromWorld() {
	    visibleCodes.clear();
	    checkPanel.removeAll();

	    for (Airport a : world.airports()) {
	        final String code = a.getId();
	        visibleCodes.add(code); // sve uključeno po difoltu

	        Checkbox cb = new Checkbox(code + " - " + a.getName(), true);
	        cb.addItemListener(e -> {
	            if (e.getStateChange() == ItemEvent.SELECTED) visibleCodes.add(code);
	            else visibleCodes.remove(code);
	            mapCanvas.setData(world.airports(), visibleCodes);
	        });
	        checkPanel.add(cb);
	    }
	    checkPanel.validate();
	    checkPanel.repaint();

	    mapCanvas.setData(world.airports(), visibleCodes);
	    mapCanvas.setFlights(world.flights());
	    mapCanvas.resetSim();
	}

}