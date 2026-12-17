package model;
public enum Species {
    COMMON_CARP("Common Carp"),
    CHANNEL_CATFISH("Channel CatFish"),
    BLUE_CATFISH("Blue CatFish"),
    LARGEMOUTH_BASS("LargeMouth Bass"),
    SMALLMOUTH_BASS("SmallMouth Bass"),
    RAINBOW_TROUT("Rainbow Trout"),
    BROWN_TROUT("Brown Trout"),
    BLUEGILL("BlueGill"),
    NORTHERN_PIKE("Northern Pike"),
    WALLEYE("Walleye"),
    PERCH("Perch"),
    STURGEON("Sturgeon"),
    OTHER("Other");

    private final String displayName;

    Species(String displayName)
    {
     this.displayName = displayName;
    }

    @Override
    public String toString()
    {
        return displayName;
    }
}
