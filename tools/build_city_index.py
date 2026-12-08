#!/usr/bin/env python3
"""Build src/main/resources/data/cities.tsv from the GeoNames dump.

This is a development tool. The app never runs Python: it reads the generated
TSV from the classpath. Run it again only if you want a newer city list.

    python tools/build_city_index.py

Source data: https://download.geonames.org/export/dump/
Licence: Creative Commons Attribution 4.0 (https://www.geonames.org/).
"""

import io
import sys
import urllib.request
import zipfile
from pathlib import Path

DUMP_URL = "https://download.geonames.org/export/dump/"
OUTPUT = Path(__file__).resolve().parents[1] / "src" / "main" / "resources" / "data" / "cities.tsv"

# Keep cities with at least this many people. 50 000 gives about 12 000 rows
# and a file of roughly 750 kB, which is small enough to keep in the repo and
# still answers the common queries without asking the network.
MIN_POPULATION = 50_000

USER_AGENT = "weather-app-course-project/1.0"


def fetch(name):
    """Download one file from the GeoNames dump and return its bytes."""
    request = urllib.request.Request(DUMP_URL + name, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(request, timeout=120) as response:
        return response.read()


def load_regions():
    """Map an admin1 code such as 'CA.ON' to a name such as 'Ontario'."""
    regions = {}
    for line in fetch("admin1CodesASCII.txt").decode("utf-8").splitlines():
        parts = line.split("\t")
        if len(parts) >= 2:
            regions[parts[0]] = parts[1]
    return regions


def load_countries():
    """Map an ISO country code such as 'CA' to a name such as 'Canada'."""
    countries = {}
    for line in fetch("countryInfo.txt").decode("utf-8").splitlines():
        if line.startswith("#") or not line.strip():
            continue
        parts = line.split("\t")
        if len(parts) >= 5:
            countries[parts[0]] = parts[4]
    return countries


def load_cities():
    """Yield the rows of cities15000.txt."""
    archive = zipfile.ZipFile(io.BytesIO(fetch("cities15000.zip")))
    with archive.open("cities15000.txt") as raw:
        for line in io.TextIOWrapper(raw, encoding="utf-8"):
            yield line.rstrip("\n").split("\t")


def main():
    print("downloading GeoNames files ...")
    regions = load_regions()
    countries = load_countries()

    rows = []
    skipped = 0
    for parts in load_cities():
        # geonameid, name, asciiname, alternatenames, lat, lon, class, code,
        # country code, cc2, admin1, admin2, admin3, admin4, population, ...
        if len(parts) < 15:
            skipped += 1
            continue
        try:
            population = int(parts[14] or 0)
        except ValueError:
            skipped += 1
            continue
        if population < MIN_POPULATION:
            continue

        name = parts[1].strip()
        country_code = parts[8].strip()
        region = regions.get(country_code + "." + parts[10].strip(), "")
        country = countries.get(country_code, country_code)
        if not name or not country:
            skipped += 1
            continue

        rows.append((
            int(parts[0]),
            name,
            region,
            country,
            parts[4].strip(),
            parts[5].strip(),
            population,
        ))

    # Most populous first, so the best known city comes back first.
    rows.sort(key=lambda row: row[6], reverse=True)

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    with OUTPUT.open("w", encoding="utf-8", newline="\n") as out:
        out.write("# id\tname\tregion\tcountry\tlatitude\tlongitude\tpopulation\n")
        out.write("# Source: GeoNames cities15000 (https://www.geonames.org/), CC BY 4.0\n")
        for row in rows:
            out.write("\t".join(str(value) for value in row) + "\n")

    print("%d cities written to %s (%d rows skipped)"
          % (len(rows), OUTPUT, skipped))


if __name__ == "__main__":
    sys.exit(main())
