package model;
import err.*;

public final class Airport {
	
	private String name;
	private String airportId;
	private double x;
	private double y;
	
	public Airport(String name, String airportId, double x, double y) throws InputException {
		if (name == null){
            throw new InputException("Airport name cannot be empty!");
        }
        this.name = name;
		
		if(airportId == null || airportId.length() != 3) {
			throw new InputException("Airport ID must be 3 uppercase letters! (ex. XYZ)");
		}
		
		for (int i = 0; i < 3; i++) {
		    char c = airportId.charAt(i);
		    if (c < 'A' || c > 'Z') {
		        throw new InputException("Airport ID must be uppercase letters A–Z.");
		    }
		}
		this.airportId = airportId;
		
		if(x >= 90 || x <= -90 || y >= 90 || y <= -90) {
			throw new InputException("Coordinates must be in this range (-90, 90)!");
		}
		this.x = x;
		this.y = y;
	}
	
	public String getId() { return airportId; }
	public String getName() { return name; }
    public double getX() { return x; }
    public double getY() { return y; }

    @Override
    public String toString() {
        return airportId + " - " + name;
    }
}
