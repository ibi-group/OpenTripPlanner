package org.opentripplanner.ext.rawgtfs.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFeed;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFile;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsValues;

class DefaultRawGtfsServiceTest {

  private static final RawGtfsFile TRIPS_A = new RawGtfsFile(
    "trips.txt",
    List.of("route_id", "trip_id", "branch_code"),
    List.of(new String[] { "r1", "t1", "X" }, new String[] { "r1", "t2", "" })
  );
  private static final RawGtfsFile TRIPS_B = new RawGtfsFile(
    "trips.txt",
    List.of("trip_id", "route_id"),
    List.<String[]>of(new String[] { "t3", "r2" })
  );
  private static final RawGtfsFile STOPS_C = new RawGtfsFile(
    "stops.txt",
    List.of("stop_id"),
    List.<String[]>of(new String[] { "s1" })
  );

  private final DefaultRawGtfsService subject = createService();

  @Test
  void findRawValuesInAllFeeds() {
    var result = subject.findRawValues("trips.txt", List.of("trip_id", "branch_code"));

    assertEquals(
      List.of(
        values("A", "t1", "X"),
        values("A", "t2", ""),
        // Feed B has no branch_code column
        values("B", "t3", null)
      ),
      result
    );
  }

  @Test
  void keepOrderAndDuplicatesOfRequestedColumns() {
    var result = subject.findRawValues(
      "A",
      "trips.txt",
      List.of("branch_code", "trip_id", "trip_id")
    );

    assertEquals(List.of("X", "t1", "t1"), result.getFirst().values());
  }

  @Test
  void findRawValuesInOneFeed() {
    var result = subject.findRawValues("B", "trips.txt", List.of("trip_id", "route_id"));

    assertEquals(1, result.size());
    assertEquals("t3", result.getFirst().get("trip_id"));
    assertEquals("r2", result.getFirst().get("route_id"));
  }

  @Test
  void missingFileOrFeed() {
    assertTrue(subject.findRawValues("calendar.txt", List.of("service_id")).isEmpty());
    assertTrue(subject.findRawValues("C", "trips.txt", List.of("trip_id")).isEmpty());
    assertTrue(subject.findRawValues("unknown", "trips.txt", List.of("trip_id")).isEmpty());
  }

  @Test
  void findFile() {
    assertEquals(STOPS_C, subject.findFile("C", "stops.txt").orElseThrow());
    assertTrue(subject.findFile("C", "trips.txt").isEmpty());
    assertNull(subject.findFeed("unknown").orElse(null));
  }

  private static RawGtfsValues values(String feedId, String tripId, String branchCode) {
    return new RawGtfsValues(
      feedId,
      List.of("trip_id", "branch_code"),
      Arrays.asList(tripId, branchCode)
    );
  }

  private static DefaultRawGtfsService createService() {
    var repository = new DefaultRawGtfsRepository();
    repository.addFeed(new RawGtfsFeed("A", List.of(TRIPS_A)));
    repository.addFeed(new RawGtfsFeed("B", List.of(TRIPS_B)));
    repository.addFeed(new RawGtfsFeed("C", List.of(STOPS_C)));
    return new DefaultRawGtfsService(repository);
  }
}
