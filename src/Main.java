void main()
{
    Species[] allSpecies = Species.values();
    try {
        Fish fish = new Fish(allSpecies[2],Double.NaN,Double.NaN,"   worm   ");
        System.out.println(fish);
    }
    catch (IllegalArgumentException e)
    {
        System.out.println(e.getMessage());
    }



    System.out.println(allSpecies[5]);

    for (int i = 0; i < allSpecies.length; i++) {
        System.out.println((i + 1) + ". " + allSpecies[i]);
    }
}
