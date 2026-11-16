public class Fish {

    private static final double MAX_WEIGHT_LBS = 100.0;
    private static final double MAX_SIZE_IN = 50.0;

    final private Species species;
    final private double weight;
    final private double size;
    final private String bait;

    //Constructor
    public Fish(Species species,double weight,double size,String bait)
    {
        dataValidation(species,weight,size,bait);

        this.species = species;
        this.weight = weight;
        this.size = size;
        this.bait = bait;
    }

    //getters//we will not be using setters
    public Species getSpecies(){return species;}
    public double getWeight(){return weight;}
    public double getSize(){return size;}
    public String getBait(){return bait;}

    public String toString()
    {
        return "Species:" + species + " |Weight:" + weight + " |Size:" + size + " |Bait:" + bait;
    }

//    // Data validation
    private void dataValidation(Species species,double weight,double size,String bait)
    {
//        if(weight <= 0.1 || weight > MAX_WEIGHT_LBS) throw new IllegalArgumentException("Weight has to be between 1 and 100");


    }


}
