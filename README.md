# Trains Simulator

A Java simulation of a train network. Trains of several kinds travel along tracks between stations, carrying passengers and freight, while tracks can break and be repaired. A bundled web front end visualises the network and talks to the simulation through a small local web server.

## Features

- Station types: central, passenger, freight and supply stations
- Train types: commuter, freight, maglev and repair trains
- Linear and cyclical routes
- Passenger and freight loads, including refrigerated freight
- Breakable tracks and technicians who repair them
- Browser-based visualisation served locally

## Requirements

- JDK 21 (Gradle can download a suitable toolchain automatically)

## Build and run

```
./gradlew build
./gradlew run
```

`run` starts the local server; open the address printed in the console in your browser.

## Test

```
./gradlew test
```

To run one class: `./gradlew test --tests "trains.MyTests"`

## Project structure

```
app/src/main/java/trainsim/trains/      Simulation model and TrainsController
app/src/main/java/trainsim/response/    Response models returned to the front end
app/src/main/java/trainsim/utils/       Position and TrackType
app/src/main/java/trainsim/exceptions/  Custom exceptions
app/src/main/java/scintilla/            Local web server and front-end bridge
app/src/main/resources/                 Web front end assets
app/src/test/trains/                    JUnit tests
config/checkstyle.xml                   Checkstyle rules
```

## Credits

The starter skeleton (web server, front-end bridge and response models) was provided as course code. The simulation logic and tests are my own.
