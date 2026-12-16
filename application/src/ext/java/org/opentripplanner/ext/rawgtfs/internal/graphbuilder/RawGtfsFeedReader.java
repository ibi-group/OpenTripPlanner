package org.opentripplanner.ext.rawgtfs.internal.graphbuilder;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.opentripplanner.datastore.api.CompositeDataSource;
import org.opentripplanner.datastore.api.DataSource;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFeed;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFile;
import org.opentripplanner.framework.csv.CsvRecordReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads every CSV ({@code .txt}) file in a GTFS feed into a {@link RawGtfsFeed}, keeping all
 * columns and the unparsed values. Files that are not CSV, like {@code locations.geojson}, are
 * skipped.
 * <p>
 * Spaces around values are trimmed, otherwise the values are kept as they are in the file.
 * <p>
 * The files are parsed directly, not through OneBusAway: the OneBusAway entities only keep the
 * columns they know, converted to typed values, so the raw values are not available from them.
 */
class RawGtfsFeedReader {

  private static final Logger LOG = LoggerFactory.getLogger(RawGtfsFeedReader.class);
  private static final String CSV_SUFFIX = ".txt";
  private static final char BYTE_ORDER_MARK = '﻿';

  /**
   * Feeds repeat the same values many times (ids in stop_times.txt etc.), so the values are
   * deduplicated within a feed to save memory.
   */
  private final Map<String, String> strings = new HashMap<>();

  RawGtfsFeed read(String feedId, CompositeDataSource source) throws IOException {
    var files = new ArrayList<RawGtfsFile>();
    for (DataSource entry : source.content()) {
      if (isCsvFile(entry)) {
        files.add(readFile(entry));
      }
    }
    return new RawGtfsFeed(feedId, files);
  }

  private static boolean isCsvFile(DataSource entry) {
    var name = entry.name();
    // Skip entries in sub-directories and hidden files, like the ones macOS adds to zip files
    return (
      name.toLowerCase(Locale.ROOT).endsWith(CSV_SUFFIX) &&
      !name.contains("/") &&
      !name.startsWith(".")
    );
  }

  private RawGtfsFile readFile(DataSource entry) throws IOException {
    try (InputStream in = entry.asInputStream(); var reader = CsvRecordReader.of(in)) {
      if (!reader.readHeaders()) {
        return new RawGtfsFile(entry.name(), List.of(), List.of());
      }
      var columns = cleanHeaders(reader.headers());
      int nColumns = columns.size();
      var rows = new ArrayList<String[]>();
      int invalidRows = 0;

      while (reader.readRecord()) {
        var values = reader.values();
        if (values.size() != nColumns) {
          ++invalidRows;
        }
        var row = new String[nColumns];
        for (int i = 0; i < Math.min(values.size(), nColumns); i++) {
          row[i] = dedup(values.get(i));
        }
        rows.add(row);
      }
      if (invalidRows > 0) {
        LOG.warn(
          "{} rows in {} do not have the same number of fields as the header. Missing fields " +
            "are set to null, extra fields are dropped.",
          invalidRows,
          entry.path()
        );
      }
      rows.trimToSize();
      return new RawGtfsFile(entry.name(), columns, rows);
    }
  }

  private static List<String> cleanHeaders(List<String> headers) {
    var result = headers.stream().map(String::trim).toList();
    if (!result.isEmpty() && !result.getFirst().isEmpty()) {
      var first = result.getFirst();
      if (first.charAt(0) == BYTE_ORDER_MARK) {
        var copy = new ArrayList<>(result);
        copy.set(0, first.substring(1).trim());
        return copy;
      }
    }
    return result;
  }

  private String dedup(String value) {
    return strings.computeIfAbsent(value, v -> v);
  }
}
