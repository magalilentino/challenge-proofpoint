# Exercise B — Streaming Service's Lost Episodes

REST API built with Java and Spring Boot that processes a corrupted CSV catalog of streaming episodes. It cleans the data, removes duplicates, and returns the results as a downloadable ZIP file containing two output files: a cleaned episode catalog and a data quality report.

## Tech Stack

- Java 17
- Spring Boot 3
- OpenCSV
- Lombok
- Maven

## Endpoint

POST /episodes/check-file

Accepts a CSV file containing episode records and returns a ZIP file with the cleaned catalog and a report.

## Sample File

A sample CSV file is available in the `docs/` folder for testing purposes:

```
docs/
└── test_input.csv
```

This file contains examples of all the problems described above: missing fields, invalid formats, and duplicate entries.

## How to Run

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

## Testing with Postman

1. Set the method to **POST** and the URL to `http://localhost:8080/episodes/check-file`
2. Go to the **Body** tab and select **form-data**
3. Add a key named `file`, change the type from **Text** to **File** using the dropdown on the right
4. Select `docs/test_input.csv` as the value (or any CSV file you want to test with)
5. Click **Send**
6. Once the response is received, click **Save Response → Save to a file** to download the ZIP

The ZIP will contain `episodes_clean.csv` and `report.md`.


## Processing Rules

- Records without **Series Name** are discarded
- Invalid or missing season/episode numbers are set to `0`
- Missing episode titles are replaced with `"Untitled Episode"`
- Invalid or missing air dates are replaced with `"Unknown"`

### Deduplication keys

Episodes are considered duplicates when they match on any of these composite keys:

| Key | Condition | Fields compared |
|-----|-----------|-----------------|
| A | season ≠ 0 AND episode ≠ 0 | SeriesName, SeasonNumber, EpisodeNumber |
| B | season = 0, episode ≠ 0 | SeriesName, EpisodeNumber, EpisodeTitle |
| C | episode = 0, season ≠ 0 | SeriesName, SeasonNumber, EpisodeTitle |

All comparisons are normalized: trimmed, lowercased, and collapsed spaces.

### Best record priority
When duplicates are found, the record kept follows this priority:
1. Valid Air Date over `"Unknown"`
2. Known Episode Title over `"Untitled Episode"`
3. Valid Season AND Episode Number
4. First record encountered in the file
