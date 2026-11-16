void main()
{
    Species[] allSpecies = Species.values();

    Fish fish = new Fish(allSpecies[2],32,10,"worm");

    System.out.println(fish);
    System.out.println(allSpecies[5]);

    for (int i = 0; i < allSpecies.length; i++) {
        System.out.println((i + 1) + ". " + allSpecies[i]);
    }
}
