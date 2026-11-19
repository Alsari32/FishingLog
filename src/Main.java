void main()
{
    Species[] allSpecies = Species.values();

    try {
        Trip trip = new Trip("  fsefse ", LocalDate.of(2026, 11, 9));
        System.out.println("FAIL: no exception thrown");
    } catch (IllegalArgumentException e) {
        System.out.println("OK: " + e.getMessage());
    }

    Trip trip = new Trip("Lake St. Clair", LocalDate.of(2026, 11, 9));
    Fish fish = new Fish(allSpecies[4], 2.5, 16.0, "Minnow");
    Fish fish1 = new Fish(allSpecies[2],43,32,"   worm   ");
    trip.addFish(fish);
    trip.addFish(fish1);

    System.out.println(trip.getFishCount());

    //“for each Fish in the trip’s fish list, call it f, and run the body.”
    for (Fish f : trip.getFish()) {
        System.out.println(f.getSpecies() + " " + f.getWeightLbs() + " " + f.getSizeInches() + " " + f.getBait());
    }

//    List<Fish> fishList = trip.getFish();
//    for (int i = 0; i < fishList.size(); i++) {
//        Fish f = fishList.get(i);
//        System.out.println(f.getSpecies() + " " + f.getBait());
//    }


}
