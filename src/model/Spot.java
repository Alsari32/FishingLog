package model;
public class Spot
{
    private static final double MAX_LATITUDE = 90;
    private static final double MIN_LATITUDE = -90;

    private static final double MAX_LONGITUDE = 180;
    private static final double MIN_LONGITUDE = -180;


    private final double latitude;
    private final double longitude;

    public Spot(double latitude, double longitude) {

        dataValidation(latitude,longitude);

        this.latitude = latitude;
        this.longitude = longitude;
    }

    private void dataValidation(double latitude, double longitude)
    {
        if(latitude < MIN_LATITUDE || latitude > MAX_LATITUDE) throw new IllegalArgumentException("Latitude needs to be between " + MAX_LATITUDE + " and " + MIN_LATITUDE);
        if(longitude < MIN_LONGITUDE || longitude > MAX_LONGITUDE) throw new IllegalArgumentException("Longitude needs to be between " + MAX_LONGITUDE + " and " + MIN_LONGITUDE);
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }
}
