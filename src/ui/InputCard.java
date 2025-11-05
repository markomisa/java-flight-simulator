package ui;

import err.InputException;
import model.Airport;
import model.Flight;
import model.World;

import java.awt.*;
import java.awt.event.ActionEvent;

public final class InputCard extends Panel {

    private final Panel cards;
    private final World world;
    private final MapCard mapCard;

    // liste 
    private final java.awt.List airportList = new java.awt.List(18);
    private final java.awt.List flightList  = new java.awt.List(18);
    
    //aerodromi
    private final TextField nameField = new TextField(14);
    private final TextField codeField = new TextField(5);
    private final TextField xField    = new TextField(7);
    private final TextField yField    = new TextField(7);

    //letovi
    private final TextField fromField = new TextField(5);
    private final TextField toField   = new TextField(5);
    private final TextField timeField = new TextField(7);  // HH:mm
    private final TextField durField  = new TextField(7);  // minutes

    private static final Color APP_BG = new Color(230, 240, 250);

    public InputCard(Panel cards, World world, MapCard mapCard) {
        super(new BorderLayout());
        this.cards = cards;
        this.world = world;
        this.mapCard = mapCard;
        setBackground(APP_BG);

        // north - unos pod.
        add(buildForms(), BorderLayout.NORTH);

        // center - liste
        add(buildCenterLists(), BorderLayout.CENTER);

        //souht dugme next
        Panel south = new Panel(new FlowLayout(FlowLayout.RIGHT, 16, 10));
        south.setBackground(APP_BG);
        Button nextBtn = new Button("Next →");
        nextBtn.addActionListener(e -> {
//            if (world.airports().isEmpty()) {
//                showError("Add at least one airport before opening the map.");	!!VRATI
//                return;
//            }
            mapCard.refreshFromWorld();
            ((CardLayout) cards.getLayout()).show(cards, "map");
            cards.revalidate();
            cards.repaint();
        });
        south.add(nextBtn);
        add(south, BorderLayout.SOUTH);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentShown(java.awt.event.ComponentEvent e) {
                refreshLists();
                revalidate();
                repaint();
            }
        });
    }

     private Component buildForms() {
        // red 0
        Panel airportRow = new Panel();
        airportRow.setBackground(APP_BG);

        airportRow.add(new Label("Airport:"));
        airportRow.add(new Label("Name:"));
        nameField.setColumns(12);
        airportRow.add(nameField);

        airportRow.add(new Label("Code:"));
        codeField.setColumns(5);
        airportRow.add(codeField);

        airportRow.add(new Label("X:"));
        xField.setColumns(7);
        airportRow.add(xField);

        airportRow.add(new Label("Y:"));
        yField.setColumns(7);
        airportRow.add(yField);

        Button addAirportBtn = new Button("Add Airport");
        addAirportBtn.addActionListener(this::onAddAirport);
        airportRow.add(addAirportBtn);

        // red 1
        Panel flightRow = new Panel();
        flightRow.setBackground(APP_BG);

        flightRow.add(new Label("Flight:"));
        flightRow.add(new Label("From:"));
        fromField.setColumns(5);
        flightRow.add(fromField);

        flightRow.add(new Label("To:"));
        toField.setColumns(5);
        flightRow.add(toField);

        flightRow.add(new Label("Time:"));
        timeField.setColumns(7);
        flightRow.add(timeField);

        flightRow.add(new Label("Dur:"));
        durField.setColumns(7);
        flightRow.add(durField);

        Button addFlightBtn = new Button("Add Flight");
        addFlightBtn.addActionListener(this::onAddFlight);
        flightRow.add(addFlightBtn);

        Panel inputPanel = new Panel(new BorderLayout());
        inputPanel.setBackground(APP_BG);
        inputPanel.add(airportRow, BorderLayout.NORTH);
        inputPanel.add(flightRow,  BorderLayout.CENTER);

        return inputPanel;
    }


    private Component buildCenterLists() {
        //airports
        Panel left = new Panel(new BorderLayout());
        left.setBackground(APP_BG);
        Label leftTitle = new Label("Airports:", Label.CENTER); 
        left.add(leftTitle, BorderLayout.NORTH);
        left.add(airportList, BorderLayout.CENTER);

        //flights
        Panel right = new Panel(new BorderLayout());
        right.setBackground(APP_BG);
        Label rightTitle = new Label("Flights:", Label.CENTER);
        right.add(rightTitle, BorderLayout.NORTH);
        right.add(flightList, BorderLayout.CENTER);

        Panel grid = new Panel(new GridLayout(1, 2, 24, 0));
        grid.setBackground(APP_BG);
        grid.add(left);
        grid.add(right);
        return grid;
    }


    //add dugmad
    private void onAddAirport(ActionEvent e) {
        try {
            String name = nameField.getText().trim();
            String code = codeField.getText().trim().toUpperCase();
            double x = Double.parseDouble(xField.getText().trim());
            double y = Double.parseDouble(yField.getText().trim());

            world.addAirport(new Airport(name, code, x, y));
            airportList.add(code + " - " + name + " (" + x + ", " + y + ")");

            nameField.setText(""); codeField.setText(""); xField.setText(""); yField.setText("");
        } catch (InputException ex) {
            showError(ex.getMessage());
        } catch (NumberFormatException ex) {
            showError("X/Y must be numbers.");
        }
    }

    private void onAddFlight(ActionEvent e) {
        try {
            String from = fromField.getText().trim().toUpperCase();
            String to   = toField.getText().trim().toUpperCase();
            String hhmm = timeField.getText().trim();
            int dur     = Integer.parseInt(durField.getText().trim());

            Airport origin = world.get(from);
            Airport dest   = world.get(to);
            if (origin == null) throw new InputException("Unknown FROM code: " + from);
            if (dest   == null) throw new InputException("Unknown TO code: " + to);

            Flight flight = new Flight(origin, dest, hhmm, dur);
            world.addFlight(flight);
            flightList.add(flight.toString());

            fromField.setText(""); toField.setText(""); timeField.setText(""); durField.setText("");
        } catch (InputException ex) {
            showError(ex.getMessage());
        } catch (NumberFormatException ex) {
            showError("Duration must be a number (minutes).");
        }
    }


    public void refreshLists() {
        airportList.removeAll();
        for (Airport a : world.airports()) {
            airportList.add(a.getId() + " - " + a.getName() + " (" + a.getX() + ", " + a.getY() + ")");
        }

        flightList.removeAll();
        for (Flight f : world.flights()) {
            flightList.add(f.toString());
        }
    }

    // error 
    private void showError(String msg) {
        Frame owner = findOwnerFrame(this);
        Dialog d = new Dialog(owner, "Error", true);
        d.setLayout(new FlowLayout());
        d.add(new Label(msg != null ? msg : "Invalid input."));
        Button ok = new Button("OK");
        ok.addActionListener(ev -> d.dispose());
        d.add(ok);
        d.setSize(380, 130);
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }
    private static Frame findOwnerFrame(Component c) {
        Component x = c;
        while (x != null && !(x instanceof Frame)) x = x.getParent();
        return (Frame) x;
    }
}