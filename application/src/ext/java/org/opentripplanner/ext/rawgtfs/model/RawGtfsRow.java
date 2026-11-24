package org.opentripplanner.ext.rawgtfs.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * A view of one row in a {@link RawGtfsFile}. Instances are created on access and are not stored.
 */
public final class RawGtfsRow {

  private final RawGtfsFile file;
  private final String[] values;

  RawGtfsRow(RawGtfsFile file, String[] values) {
    this.file = file;
    this.values = values;
  }

  /**
   * The raw value of the given column, or {@code null} if the file has no such column or the row
   * is too short to contain it. An empty field is returned as an empty string.
   */
  @Nullable
  public String get(String column) {
    return get(file.columnIndex(column));
  }

  /**
   * The raw value at the given column index, see {@link RawGtfsFile#columnIndex(String)}. Returns
   * {@code null} if the index is negative, i.e. the column does not exist.
   */
  @Nullable
  public String get(int columnIndex) {
    return columnIndex < 0 ? null : values[columnIndex];
  }

  /**
   * The value of the given column, empty if it is missing or blank.
   */
  public Optional<String> find(String column) {
    var value = get(column);
    return value == null || value.isBlank() ? Optional.empty() : Optional.of(value);
  }

  /**
   * All values, in the column order of the file.
   */
  public List<String> values() {
    return Collections.unmodifiableList(Arrays.asList(values));
  }

  /**
   * The values keyed by column name, in the column order of the file.
   */
  public Map<String, String> toMap() {
    var columns = file.columns();
    var map = new LinkedHashMap<String, String>();
    for (int i = 0; i < columns.size(); i++) {
      map.put(columns.get(i), values[i]);
    }
    return Collections.unmodifiableMap(map);
  }

  @Override
  public String toString() {
    return file.name() + toMap();
  }
}
