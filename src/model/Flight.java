package model;

import err.InputException;

public final class Flight {
	
	private Airport origin;
	private Airport destination;
	private String departureTime;
	private int depTimeMins;
	private int flightDuration;

	public Flight(Airport o, Airport d, String dTime, int dur) throws InputException {
		
		if(o == null || d == null) throw new InputException("Invalid airports");
		this.origin = o;
		this.destination = d;
		
		this.depTimeMins = parseFlightTime(dTime);
		this.departureTime = dTime;
		
		if (dur < 0 || dur >= 24 * 60) {
	        throw new InputException("Minutes must be between 0 and 1439.");
	    }
		this.flightDuration = dur;
		
	}
	
	public static int parseFlightTime(String time) throws InputException {
		
	    String[] parts = time.split(":");
	    int hours = Integer.parseInt(parts[0]);
	    int minutes = Integer.parseInt(parts[1]);
		
	    if (time == null || !time.matches("\\d{2}:\\d{2}")) {
	        throw new InputException("Time must be in format HH:mm, e.g. 07:30");
		}

	    if (hours < 0 || hours > 23) {
	        throw new InputException("Hours must be between 00 and 23.");
	    }
	    if (minutes < 0 || minutes > 59) {
	        throw new InputException("Minutes must be between 00 and 59.");
	    }

	    return hours * 60 + minutes;
	}

	public static String formatFlightTime(int minutes) {
		
	    int hours = minutes / 60;
	    int mins = minutes % 60;
	    return String.format("%02d:%02d", hours, mins);
	}
	
	public Airport getOrigin(){ return origin; }
	public Airport getDestination(){ return destination; }
	public int getDepTimeMins(){ return depTimeMins; }
	public int getDuration(){ return flightDuration; }
	
	@Override
	public String toString() {
		
	    int arrival = depTimeMins + flightDuration;
	    int arrH = (arrival / 60) % 24;
	    int arrM = arrival % 60;
	    String arrivalTime = String.format("%02d:%02d", arrH, arrM);

	    return origin.getId() + " → " + destination.getId()
	         + " | dep " + departureTime
	         + " | dur " + flightDuration + " min"
	         + " | arr " + arrivalTime;
	}

}
