package ui;

import java.awt.*;
import model.World;
import util.IdleKiller;

public final class MainFrame extends Frame {

    private World myWorld = new World();
	private IdleKiller myIdleKiller = new IdleKiller(this);
    private InputCard inputCard;
    private MapCard   mapCard;  

    public MainFrame() {
        setTitle("Flight Simulator");
        setBounds(300, 200, 900, 600);

        populateWindow();

        setResizable(false);
        setVisible(true);

        this.myIdleKiller = new IdleKiller(this);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                System.exit(0);
            }
        });
    }

    
    public IdleKiller getIdleKiller() {
    	return myIdleKiller;
    }
    
    private void populateWindow() {
        setLayout(new BorderLayout());

        Panel cards = new Panel(new CardLayout());
        add(cards, BorderLayout.CENTER);

        mapCard     = new MapCard(cards, myWorld, myIdleKiller); 
        inputCard   = new InputCard(cards, myWorld, mapCard);


        setMenuBar(new CsvMenuBar(this, myWorld, inputCard));
        
        cards.add("input",   inputCard);
        cards.add("map",     mapCard); 

        ((CardLayout) cards.getLayout()).show(cards, "welcome");
        mapCard.refreshFromWorld();
    }

    public static void main(String[] args) {
        new MainFrame();
    }
}