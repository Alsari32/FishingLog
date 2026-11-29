# FishingLog

A desktop app for keeping track of fishing trips, built with Java and JavaFX. I started it to practice object-oriented design, and it's also my Java class final project.

## What it does

- **Add Trip:** enter a location and date, then add each fish you caught (species, weight, size and bait)
- **My Trips:** see your saved trips and click one to see its fish
- **Stats:** see your total fish, best location and best bait
- Saves your trips to a JSON file, so they're still there the next time you open the app
- Checks your input and shows a message when something is wrong. Weight has to be 0.1 to 200 lbs and size 6 to 80 inches.

## Built with

- Java
- JavaFX 21.0.6
- Gson 2.10.1

## How it's organized

| Class | Job |
|---|---|
| `Fish`, `Trip`, `Species` | The data. A trip has a list of fish. |
| `FishingLog` | Holds the trips |
| `LogStorage` | Interface for saving and loading |
| `JsonLogStorage` | Saves and loads the trips as JSON |
| `Stats` | Works out the totals, best location and best bait |
| `AddTripScreen`, `MyTripScreen`, `StatsScreen` | The three screens |
| `Main` | Starts the app and switches between screens |

The data and stats classes don't use any JavaFX code. `FishingLog` saves through the `LogStorage` interface, so it doesn't depend on how the trips are stored.

## How to run it

These steps are for Windows with IntelliJ IDEA and JDK 17 or newer. The JavaFX files in `lib` include the Windows versions only.

1. Clone the repo and open the folder in IntelliJ.
2. Make sure `src` is marked as the sources root.
3. In **Project Structure > Libraries**, add the `.jar` files in `lib`.
4. Create an **Application** run configuration with `Main` as the main class.
5. Add these VM options: `--module-path lib --add-modules javafx.controls`
6. Run it.

Your trips are saved in `log.json` in the folder the app runs from. The file is created when you save your first trip.

## A note on AI help

I used Claude as a tutor while building this. It also wrote code for parts of the project, including much of the screen layout and styling.
