# FishingLog

A desktop app for keeping track of fishing trips, built with Java and JavaFX. I started it to practice object-oriented design, and it was also my Java class final project.

## What it does

- **Add Trip:** enter a location and date, then add each fish you caught (species, weight, size and bait) with an optional photo. You can also pick the exact spot on a map.
- **My Trips:** see your saved trips, click one to see its fish, then click a fish to see its photo. You can also edit or delete a trip.
- **Map search:** type a place name and press Enter to jump there, then click your exact spot
- **Stats:** see your total fish, best location and best bait, plus a map with a dot for every trip that has a spot
- Saves your trips to a SQLite database, so they're still there the next time you open the app
- Checks your input and shows a message when something is wrong. Weight has to be 0.1 to 200 lbs and size 6 to 80 inches.

## Screenshots

### Add a trip
![Add Trip screen](screenshots/add-trip.png)

### Pick the spot on a map
![Map window for picking a fishing spot](screenshots/pick-spot.png)

### My Trips
![Saved trips with the selected fish's photo](screenshots/my-trips.png)

### Edit a trip
![Edit Trip screen with a saved trip filled in](screenshots/edit-trip.png)

### Stats
![Stats cards and a map of fishing spots](screenshots/stats.png)

## Built with

- Java
- JavaFX 21.0.6
- SQLite, through sqlite-jdbc 3.55.0.0
- Gson 2.10.1
- JUnit 5.12.1 for the tests
- Gluon Maps 2.0.0-ea+6 (with Gluon Attach 4.0.11)
- Map data from [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors
- Place search by OpenStreetMap's [Nominatim](https://nominatim.org/)

## How it's organized

| Class | Job |
|---|---|
| `Fish`, `Trip`, `Species`, `Spot` | The data. A trip has a list of fish and can have a spot. |
| `FishingLog` | Holds the trips |
| `LogStorage` | Interface for loading trips and for adding, editing and deleting one |
| `DatabaseLogStorage` | Saves and loads the trips in the SQLite database. This is what the app uses. |
| `JsonLogStorage` | The earlier JSON version, still in the project |
| `PhotoStore` | Copies fish photos into the `photos` folder |
| `Stats` | Works out the totals, best location and best bait |
| `AddTripScreen`, `MyTripScreen`, `StatsScreen` | The three screens. `AddTripScreen` is also the form for editing a trip. |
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

Your trips are saved in `fishinglog.db` in the folder the app runs from, and fish photos are copied into a `photos` folder next to it. Both are created for you.

If you used an older version, your trips in `log.json` aren't moved into the database automatically.

## Tests

The tests are in the `test` folder. They cover adding, editing and deleting trips, and check that a trip the app can't read, or a save that fails, never costs you any data. They use temporary files, so they don't touch your real trips.

To run them in IntelliJ:

1. Right-click the `test` folder and choose **Mark Directory as > Test Sources Root**.
2. In **Project Structure > Libraries**, add the `.jar` file in `test-lib`.
3. Right-click the `test` folder and choose **Run 'All Tests'**.

Copyright (C) 2026 Mutasem Alsari. Licensed under GPL-3.0; see LICENSE.
 