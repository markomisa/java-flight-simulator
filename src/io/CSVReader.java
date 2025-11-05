package io;

import java.io.*;
import java.util.*;

import err.InputException;
import model.Airport;
import model.Flight;

public final class CSVReader {

    // airports.csv: id,name,x,y
    public static List<Airport> parseAirportCsv(File file) throws IOException, InputException {
        List<Airport> airports = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(file));
        br.readLine(); // skip header
        String line;
        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            if (parts.length < 4) throw new InputException("Broj kolona je invalidan");
            String id = parts[0].trim();
            String name = parts[1].trim();
            double lat = Double.parseDouble(parts[2].trim());
            double lon = Double.parseDouble(parts[3].trim());
            airports.add(new Airport(name, id, lat, lon));  
        }
        return airports;
    }

    // flights.csv: originId,destId,time,duration
    public static List<Flight> parseFlightCsv(File file, Map<String, Airport> airportMap) throws IOException, InputException {
        List<Flight> flights = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(file));
        br.readLine(); // skip header
        String line;
        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            if (parts.length < 4) throw new InputException("Broj kolona je invalidan");
            Airport origin = airportMap.get(parts[0].trim());
            Airport destination = airportMap.get(parts[1].trim());
            String depTime = parts[2].trim(); // "HH:mm"
            int duration = Integer.parseInt(parts[3].trim()); // in minutes
            if (origin != null && destination != null) {
                flights.add(new Flight(origin, destination, depTime, duration));
            }
        }
        return flights;
    }
}
