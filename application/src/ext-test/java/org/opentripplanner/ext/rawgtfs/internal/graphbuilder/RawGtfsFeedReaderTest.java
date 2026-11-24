package org.opentripplanner.ext.rawgtfs.internal.graphbuilder;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.opentripplanner.ConstantsForTests;
import org.opentripplanner.datastore.api.DataSourceTestFactory;
import org.opentripplanner.datastore.api.FileType;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFeed;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFile;

class RawGtfsFeedReaderTest {

  @TempDir
  Path dir;

  @Test
  void readAllFilesOfDirectory() throws IOException {
    var feed = read(ConstantsForTests.SIMPLE_GTFS);

    assertEquals("F", feed.feedId());
    assertThat(feed.listFiles().stream().map(RawGtfsFile::name).toList()).containsExactly(
      "agency.txt",
      "calendar.txt",
      "frequencies.txt",
      "pathways.txt",
      "routes.txt",
      "shapes.txt",
      "stops.txt",
      "stop_times.txt",
      "transfers.txt",
      "trips.txt"
    );

    var stops = feed.findFile("stops.txt").orElseThrow();
    assertThat(stops.columns())
      .containsExactly(
        "stop_id",
        "stop_name",
        "stop_lat",
        "stop_lon",
        "wheelchair_boarding",
        "location_type",
        "parent_station"
      )
      .inOrder();
    var station = stops.row(0);
    assertEquals("station", station.get("stop_id"));
    assertEquals("-73.00", station.get("stop_lon"), "values are not parsed");
    assertEquals("", station.get("parent_station"), "empty values are kept");
    assertNull(station.get("unknown_column"));
  }

  @Test
  void readZipFile() throws IOException {
    var feed = read(ConstantsForTests.CALTRAIN_GTFS);
    var trips = feed.findFile("trips.txt").orElseThrow();
    assertThat(trips.size()).isGreaterThan(0);
    assertThat(trips.columns()).contains("trip_id");
  }

  @Test
  void keepNonStandardFilesAndColumns() throws IOException {
    // Byte order mark, quoted value with a comma and a non-standard column
    write("trips.txt", "﻿trip_id, route_id ,branch_code\n" + "t1,r1,A\n" + "t2,\"r,2\",B\n\n");
    write("my_extension.txt", "id,value\n1,x\n");
    write("locations.geojson", "{}");

    var feed = read(dir.toFile());

    assertThat(feed.listFiles().stream().map(RawGtfsFile::name).toList()).containsExactly(
      "my_extension.txt",
      "trips.txt"
    );
    var trips = feed.findFile("trips.txt").orElseThrow();
    assertThat(trips.columns()).containsExactly("trip_id", "route_id", "branch_code").inOrder();
    assertEquals(2, trips.size(), "empty lines are skipped");
    assertEquals("r,2", trips.row(1).get("route_id"));
    assertEquals("B", trips.row(1).get("branch_code"));
    assertEquals("x", feed.findFile("my_extension.txt").orElseThrow().row(0).get("value"));
  }

  @Test
  void rowsWithWrongNumberOfFields() throws IOException {
    write("trips.txt", "trip_id,route_id,branch_code\n" + "t1,r1\n" + "t2,r2,B,extra\n");

    var trips = read(dir.toFile()).findFile("trips.txt").orElseThrow();

    assertNull(trips.row(0).get("branch_code"), "missing fields are null");
    assertThat(trips.row(1).values()).containsExactly("t2", "r2", "B").inOrder();
  }

  @Test
  void emptyFile() throws IOException {
    write("trips.txt", "");

    var trips = read(dir.toFile()).findFile("trips.txt").orElseThrow();

    assertThat(trips.columns()).isEmpty();
    assertEquals(0, trips.size());
  }

  private void write(String name, String content) throws IOException {
    Files.writeString(dir.resolve(name), content, StandardCharsets.UTF_8);
  }

  private static RawGtfsFeed read(File file) throws IOException {
    var source = DataSourceTestFactory.compositeSource(file, FileType.GTFS);
    return new RawGtfsFeedReader().read("F", source);
  }
}
