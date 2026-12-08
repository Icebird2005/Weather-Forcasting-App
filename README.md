# Weather App

A small desktop app for checking the weather.

Type the name of a city. Pick it from the list that appears. The app then shows the weather now
and the weather for tomorrow.

This is a CSC207 project (Fall 2026).

## What works today

Only the empty window. The app is built in four parts, one at a time:

1. Search for a city, with a drop-down list of matches
2. The weather right now
3. The weather for tomorrow
4. Saved cities, so the list is still there when you open the app again

## How to run

You need Java 21 or newer, and Maven.

```sh
mvn clean compile
```

Then run `app.Main` in your IDE.

## Project documents

- [Plan](docs/IMPLEMENTATION_PLAN.md) — how the app is built, step by step
- [Use cases](docs/USE_CASES.md) — the four things the app does, in detail
- [Rubric checklist](docs/RUBRIC_SCORECARD.md) — what the marking looks for, and where it is

## Data and credits

- Weather data comes from [Open-Meteo](https://open-meteo.com/).
- The list of cities comes from [GeoNames](https://www.geonames.org/) (CC BY 4.0).

## License

The code is MIT licensed. See [LICENSE](LICENSE).

Two things are not covered by that:

- The project started from the CSC207 starter repository, so whatever is left of that code stays
  under the course's terms.
- `src/main/resources/data/cities.tsv` belongs to GeoNames and is used under CC BY 4.0. The file
  says so in its own header.

