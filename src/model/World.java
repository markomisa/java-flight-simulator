package model;

import java.util.*;

import err.InputException;

public final class World {
	
    private final Map<String, Airport> idToAirport = new HashMap<>();
    private final List<Flight> flights = new ArrayList<>();
    
    public Collection<Airport> airports() { return Collections.unmodifiableCollection(idToAirport.values()); }
    public List<Flight> flights() { return Collections.unmodifiableList(flights); }
    public Airport get(String code){ return idToAirport.get(code); }

    public void addAirport(Airport a) throws InputException{
        if(idToAirport.containsKey(a.getId())) throw new InputException("Duplikat koda: "+a.getId());
        idToAirport.put(a.getId(), a);
    }
    public void addFlight(Flight f){
    	flights.add(f);
    } 
        
    public void clear(){ idToAirport.clear(); flights.clear(); }
} 