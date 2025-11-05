package ui;

import io.CSVReader;
import model.Airport;
import model.World;

import java.awt.*;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CsvMenuBar extends MenuBar {
    private final Frame owner;
    private final World world;
    private final InputCard inputCard;

    public CsvMenuBar(Frame owner, World world, InputCard inputCard) {
        this.owner = owner;
        this.world = world;
        this.inputCard = inputCard;

        Menu file = new Menu("File");

        MenuItem loadAirports = new MenuItem("Load Airports CSV…");
        loadAirports.addActionListener(e -> onLoadAirports());

        MenuItem loadFlights = new MenuItem("Load Flights CSV…");
        loadFlights.addActionListener(e -> onLoadFlights());

        
        try {
        	int x = 5;
        }
        finally {
        	
        }
        file.add(loadAirports);
        file.add(loadFlights);
        add(file);
    }

    private void onLoadAirports() {
        File f = pickFile("Open airports.csv");
        if (f == null) return;
        try {
            List<Airport> list = CSVReader.parseAirportCsv(f);
            for (Airport a : list) {
                world.addAirport(a);
            }
            inputCard.refreshLists();
            showInfo("Airports loaded: " + f.getName());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private void onLoadFlights() {
        File f = pickFile("Open flights.csv");
        if (f == null) return;
        try {
            Map<String, Airport> airportMap = new HashMap<String, Airport>();
            for (Airport a : world.airports()) {
                airportMap.put(a.getId(), a);
            }

            List<model.Flight> list = CSVReader.parseFlightCsv(f, airportMap);
            for (model.Flight fl : list) {
                world.addFlight(fl);
            }
            inputCard.refreshLists();
            showInfo("Flights loaded: " + f.getName());
        } catch (Exception ex) {
            showError(ex.getMessage());
        }
    }

    private File pickFile(String title) {
        FileDialog fd = new FileDialog(owner, title, FileDialog.LOAD);
        fd.setVisible(true);
        if (fd.getFile() == null) return null;
        return new File(fd.getDirectory(), fd.getFile());
    }

    private void showError(String msg) {
        Dialog d = new Dialog(owner, "Error", true);
        d.setLayout(new FlowLayout());
        d.add(new Label(msg != null ? msg : "Unknown error."));
        Button ok = new Button("OK");
        ok.addActionListener(ev -> d.dispose());
        d.add(ok);
        d.setSize(400, 130);
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    private void showInfo(String msg) {
        Dialog d = new Dialog(owner, "Info", true);
        d.setLayout(new FlowLayout());
        d.add(new Label(msg));
        Button ok = new Button("OK");
        ok.addActionListener(ev -> d.dispose());
        d.add(ok);
        d.setSize(360, 120);
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }
}