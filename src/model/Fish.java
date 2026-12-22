package model;
public class Fish {
    //Weight
    private static final double MAX_WEIGHT_LBS = 200.0;
    private static final double MIN_WEIGHT_LBS = 0.10;

    //size
    private static final double MAX_SIZE_IN = 80.0;
    private static final double MIN_SIZE_IN = 6;

    private final Species species;
    private final double weightLbs;
    private final double sizeInches;
    private final String bait;
    private final String photoName;

    //Constructor
    public Fish(Species species, double weightLbs, double sizeInches, String bait, String photoName)
    {

        dataValidation(species,weightLbs, sizeInches,bait,photoName);

        this.species = species;
        this.weightLbs = weightLbs;
        this.sizeInches = sizeInches;
        this.bait = bait.strip();
        this.photoName = photoName;
    }

    //getters//we will not be using setters

    public Species getSpecies(){return species;}
    public double getWeightLbs(){return weightLbs;}
    public double getSizeInches(){return sizeInches;}
    public String getBait(){return bait;}
    public String getPhotoName() {return photoName;}
    public boolean hasPhoto() { return photoName != null; }

    public String toString()
    {
        return "Species:" + species + " |Weight:" + weightLbs + " |Size:" + sizeInches + " |Bait:" + bait;
    }

//    // Data validation
    private void dataValidation(Species species,double weightLbs,double sizeInches,String bait,String photoName)
    {
        if(species == null) throw new IllegalArgumentException("Species is null, select a species");

        if(Double.isNaN(weightLbs) || weightLbs < MIN_WEIGHT_LBS || weightLbs > MAX_WEIGHT_LBS) throw new IllegalArgumentException("Weight has to be between " + MIN_WEIGHT_LBS + " and " + MAX_WEIGHT_LBS + " Pounds");

        if(Double.isNaN(sizeInches) || sizeInches < MIN_SIZE_IN || sizeInches > MAX_SIZE_IN) throw new IllegalArgumentException("Size has to be between " + MIN_SIZE_IN + " and " + MAX_SIZE_IN + " Inches");

        if(bait == null || bait.isBlank()) throw new IllegalArgumentException("Bait can not be empty");

        if (photoName != null && photoName.isBlank()) throw new IllegalArgumentException("Photo name can not be blank");


    }


}
