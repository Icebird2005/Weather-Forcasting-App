# Weather App

A desktop weather app built for CSC207.

Type a city, pick it from the list that appears, and see the weather now and the weather for tomorrow.
Save the city you care about and the app opens on it next time.

1. [Authors and Contributors](#authors-and-contributors)
2. [Project Purpose](#project-purpose)
3. [Features](#features)
4. [User Stories](#user-stories)
5. [Use Cases](#use-cases)
6. [Minimal Viable Product](#minimal-viable-product)
7. [Entities](#entities)
8. [API Usage](#api-usage)
9. [Design](#design)
10. [How to Run](#how-to-run)
11. [License](#license)
12. [Contributing](#contributing)
13. [Notes](#notes)

---

## Authors and Contributors

| Name | GitHub | Responsible for |
|---|---|---|
| Kunyu Li | [Icebird2005](https://github.com/Icebird2005) | All four use cases, the build and the CI |

## Project Purpose

Most weather apps ask you to spell a foreign city correctly and then bury the answer under
advertisements. This one does one thing: you type two letters, it offers the cities that match, and it
shows the weather you asked for.

It was built as a CSC207 project (Fall 2026), so it also has to show a Clean Architecture design, a
test suite and a build that checks itself.

## Features

**Find a city while you type.** The matches come from a city list that ships with the app, so the list
appears instantly and works with no internet at all. The network is only asked when the local list has
nothing.

**The weather right now.** Temperature, what it feels like, humidity, wind and the condition.

**The weather tomorrow.** The high and the low, the chance of rain or snow, the wind, and one short
sentence of advice such as "Take an umbrella."

**A default city.** Press "Save as default city" and the app opens on that city every time after.
Press "Clear default city" to forget it.

## User Stories

As a person planning my day, I want the city box to suggest matching cities while I type so that I do
not have to spell a long foreign city name correctly.

As a person about to leave the house, I want to see the current conditions for a city so that I know
what to wear.

As a person deciding whether to plan something outdoors, I want to see tomorrow's forecast for a city
so that I can decide whether to go ahead.

As a person who checks the same city every day, I want to save that city as the default so that the
app opens on it without me typing anything.

## Use Cases

| Use case | What happens | Branch |
|---|---|---|
| Find a city | Two or more letters are matched against the local list, then short names, then the geocoding API. Up to eight cities are shown. | `us1/finding-a-city` |
| View the current weather | The chosen city's coordinates are sent to the forecast API and the reading is shown on a card. | `us2/curr-weather` |
| Plan tomorrow | The same request returns two days; the second one is tomorrow in the city's own time zone, plus one sentence of advice. | `us3/tmr-weather` |
| Save a default city | The city on the card is written to a small file, and read back when the app starts. | `us4/saving-default-city` |

## Minimal Viable Product

| Team member | MVP use cases |
|---|---|
| Kunyu Li | Find a city, current weather, tomorrow, default city |

The course suggests one use case per team member as a baseline. This is one member and four use cases,
because each one is small enough to finish properly rather than five being half-finished.

## Entities

| Entity | What it holds |
|---|---|
| `Location` | A city: name, region, country, coordinates and population. It checks its own coordinates and cannot change after it is made. |
| `WeatherSnapshot` | The weather right now: temperature, what it feels like, humidity, wind, condition, and whether it is daytime. |
| `DailyForecast` | One day: the high, the low, the condition, the chance of rain or snow, the wind. It also owns the advice rule. |
| `WeatherCondition` | The WMO weather code turned into something we can show. A code we do not know becomes `UNKNOWN` instead of throwing. |

The advice sentence lives on `DailyForecast` rather than in a view, because deciding whether tomorrow
needs an umbrella is a business rule, not a display choice. It is tested as a truth table: rain first,
then heat, then ice, then wind, and there is always an answer.

## API Usage

**APIs:** [Open-Meteo](https://open-meteo.com/) geocoding and forecast. No API key is needed for
non-commercial use, which also means there is no secret in this repository.

**Documentation:** [geocoding](https://open-meteo.com/en/docs/geocoding-api) and
[forecast](https://open-meteo.com/en/docs)

**Geocoding**, used when the local city list has no match:

```
GET https://geocoding-api.open-meteo.com/v1/search?name={query}&count=8&language=en&format=json
```

**Forecast**, used for both weather cards:

```
GET https://api.open-meteo.com/v1/forecast?latitude={lat}&longitude={lon}
    &current=temperature_2m,apparent_temperature,relative_humidity_2m,
             weather_code,wind_speed_10m,is_day
    &daily=weather_code,temperature_2m_max,temperature_2m_min,
           precipitation_probability_max,wind_speed_10m_max
    &timezone=auto&forecast_days=2
```

`timezone=auto` is why "tomorrow" is simply the second day the API returns: the dates come back in the
city's own time zone, so nothing is computed from this computer's clock.

A failed call becomes a typed exception with a short message instead of a stack trace on screen. Every
answer is remembered for ten minutes, so asking for the same city twice does not go to the internet
twice, and an old answer is shown (marked as old) when the service cannot be reached.

## Design

The program is built as four Clean Architecture layers, with one engine per use case:

| Layer | Packages | Holds |
|---|---|---|
| Frameworks and drivers | `app`, `view`, `data_access` | `Main`, `AppBuilder`, the Swing panels, the HTTP calls and the files |
| Interface adapters | `interface_adapter` | Controllers, presenters, view models and the shared `ViewModel<T>` base |
| Application business rules | `use_case` | The interactors, their input and output data, and the boundaries they own |
| Enterprise business rules | `entity` | `Location`, `WeatherSnapshot`, `DailyForecast`, `WeatherCondition` |

```mermaid
flowchart LR
    View --> Controller
    Controller --> Interactor
    Interactor --> Presenter
    Presenter --> ViewModel
    ViewModel --> View
    Interactor --> DataAccess
```

The Dependency Rule is not a promise in this project: `DependencyRuleTest` reads the imports of every
file in `entity` and `use_case` and fails the build if one of them names something from an outer layer.
The course's own advice is to look at the imports at the top of each file; the test does it on every
build.

Two design patterns do real work here, and neither is one of the six from the course notes:

- **Chain of Responsibility.** A city lookup is passed along three handlers: the local list, then short
  names such as "nyc", then the geocoding API. A handler that cannot answer forwards the question.
- **Proxy.** `CachingJsonClient` has the same method as the client it wraps and adds a ten minute
  cache, so nothing above it knows the difference.

## How to Run

You need Java 21 or newer, and Maven.

```sh
mvn clean verify
```

That compiles, runs Checkstyle, runs the tests and writes a coverage report. To use the app, run
`app.Main` in your IDE.

The app keeps one file of its own, `data/default-city.json`, and creates it the first time you save a
default city. Deleting it is the same as pressing "Clear default city".

## License

The code is MIT licensed. See [LICENSE](LICENSE).

Two things are not covered by that:

- The project started from the CSC207 starter repository, so whatever is left of that code stays
  under the course's terms.
- `src/main/resources/data/cities.tsv` belongs to [GeoNames](https://www.geonames.org/) and is used
  under CC BY 4.0. The file says so in its own header.

## Contributing

Every change goes through a branch and a pull request, even with one author:

1. Branch from `main`, named for the use case or the chore, for example `us4/saving-default-city`.
2. Commit in steps that each build, rather than one large commit.
3. Open a pull request. It has to pass the `build` check before it can merge, because `main` is
   protected.
4. Squash and merge, so `main` reads as one line per change.

`mvn verify` runs before every merge: Checkstyle at `error`, the whole test suite, and the Dependency
Rule test.

## Notes

- The app is metric only. Units were left out on purpose: they would touch every presenter for no
  additional user story.
- There is no hourly forecast and no account system. Weather does not need either.
- The layers that hold logic are covered by tests (`use_case` at 100% of lines, `data_access` at 90%,
  `entity` at 97%). The Swing panels and `AppBuilder` are not unit tested; they are checked by running
  the app.
- Continuous integration was added after the first seven pull requests were merged. Those were verified
  by running `mvn clean test` locally before merging; the workflow and the branch protection have been
  in place since.
