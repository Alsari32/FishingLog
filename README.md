# FishingLog

A desktop app for keeping track of fishing trips, built with Java and JavaFX. I started it to practice object-oriented design, and it's also my Java class final project.

## What it does

- **Add Trip:** enter a location and date, then add each fish you caught (species, weight, size and bait). You can also pick the exact spot on a map.
- **My Trips:** see your saved trips and click one to see its fish
- **Map search:** type a place name and press Enter to jump there, then click your exact spot
- **Stats:** see your total fish, best location and best bait, plus a map with a dot for every trip that has a spot
- Saves your trips to a JSON file, so they're still there the next time you open the app
- Checks your input and shows a message when something is wrong. Weight has to be 0.1 to 200 lbs and size 6 to 80 inches.

## Screenshots

### Add a trip
![Add Trip screen](screenshots/add-trip.png)

### Pick the spot on a map
![Map window for picking a fishing spot](screenshots/pick-spot.png)

### My Trips
![List of saved trips](screenshots/my-trips.png)

### Stats
![Stats cards and a map of fishing spots](screenshots/stats.png)

## Built with

- Java
- JavaFX 21.0.6
- Gson 2.10.1
- Gluon Maps 2.0.0-ea+6 (with Gluon Attach 4.0.11)
- Map data from [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors
- Place search by OpenStreetMap's [Nominatim](https://nominatim.org/)

## How it's organized

| Class | Job |
|---|---|
| `Fish`, `Trip`, `Species`, `Spot` | The data. A trip has a list of fish and can have a spot. |
| `FishingLog` | Holds the trips |
| `LogStorage` | Interface for saving and loading |
| `JsonLogStorage` | Saves and loads the trips as JSON |
| `Stats` | Works out the totals, best location and best bait |
| `AddTripScreen`, `MyTripScreen`, `StatsScreen` | The three screens |
| `MapPicker` | The map window where you click your spot |
| `MapSearch` | Looks up a place name and returns where it is |
| `SearchOffException` | Tells the app that search has been turned off |
| `DotLayer` | Draws the dots on the Stats map |
| `Main` | Starts the app and switches between screens |

The data and stats classes don't use any JavaFX or map code. `FishingLog` saves through the `LogStorage` interface, so it doesn't depend on how the trips are stored.

## How to run it

These steps are for Windows with IntelliJ IDEA and JDK 17 or newer. The JavaFX files in `lib` include the Windows versions only. You need an internet connection for the maps to load.

1. Clone the repo and open the folder in IntelliJ.
2. Make sure `src` is marked as the sources root.
3. In **Project Structure > Libraries**, add the `.jar` files in `lib`.
4. Create an **Application** run configuration with `Main` as the main class.
5. Add these VM options: `--module-path lib --add-modules javafx.controls`
6. Run it.

Your trips are saved in `log.json` in the folder the app runs from. The file is created when you save your first trip.

Copyright (C) 2026 Mutasem Alsari. Licensed under GPL-3.0; see LICENSE.
 