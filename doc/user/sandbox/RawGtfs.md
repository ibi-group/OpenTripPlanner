# Raw GTFS Data

## Contact Info

- Leonard Ehrenfried

## Documentation

OTP maps GTFS feeds into its own transit model and drops everything it does not use: non-standard
columns, extension files and the original string values. This sandbox feature keeps them. During
graph build it reads every CSV (`.txt`) file of every GTFS feed, with all columns and rows, into a
repository that is stored in the graph. The values are not parsed or validated, they are kept
exactly as they appear in the file, and an empty field is kept as an empty string.

The raw data is read directly from the feed files, not through OneBusAway, because the OneBusAway
entities only keep the columns they know, converted to typed values.

Code can read the data through the `RawGtfsService`, for example:

```java
// The trip_id and branch_code of every trip in every feed
service.findRawValues("trips.txt", List.of("trip_id", "branch_code"));
```

Each result row carries the OTP feed id, which is the same feed id used for the feed's transit
entities. A column that is missing in a file has the value `null`.

### GTFS GraphQL API

The raw values are also available through the `rawGtfsRows` query of the GTFS GraphQL API:

```graphql
{
  rawGtfsRows(feedId: "F", fileName: "trips.txt", columns: ["trip_id", "branch_code"])
}
```

The query returns one list of values per row, for example `[["t1", "X"], ["t2", "Y"]]`. The values
of each row are in the order of the `columns` argument. A column that does not exist
in the file has an empty value. If the feature is turned off, or the feed or file does not exist,
the query returns an empty list.

The raw data is kept in memory and in the graph file, so for large feeds this uses a lot of memory.
Repeated values are deduplicated within each feed.

### Configuration

Enable the feature in `otp-config.json`. The feature reads the same GTFS feeds as the regular
transit import; there is no other configuration.

```json
// otp-config.json
{
  "otpFeatures": {
    "RawGtfs": true
  }
}
```
