package org.opentripplanner.ext.rawgtfs.model;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Selected raw values of one row in a GTFS file, together with the feed the row comes from.
 *
 * @param feedId  the OTP feed id of the feed the row is read from
 * @param columns the requested column names, in the requested order
 * @param values  the value of each requested column, at the same index as in {@code columns}. A
 *                value is {@code null} if the file has no such column, or the row is too short.
 */
public record RawGtfsValues(String feedId, List<String> columns, List<@Nullable String> values) {
  public RawGtfsValues {
    Objects.requireNonNull(feedId);
    columns = List.copyOf(columns);
    // List.copyOf does not allow null values
    values = Collections.unmodifiableList(values);
    if (columns.size() != values.size()) {
      throw new IllegalArgumentException(
        "Got %d values for %d columns".formatted(values.size(), columns.size())
      );
    }
  }

  /**
   * The raw value of the given column, or {@code null} if the column is missing in the file or was
   * not requested.
   */
  @Nullable
  public String get(String column) {
    int index = columns.indexOf(column);
    return index < 0 ? null : values.get(index);
  }
}
