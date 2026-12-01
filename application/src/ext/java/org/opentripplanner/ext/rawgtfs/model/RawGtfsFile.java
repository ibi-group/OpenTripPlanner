package org.opentripplanner.ext.rawgtfs.model;

import java.io.Serializable;
import java.util.AbstractList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.opentripplanner.utils.tostring.ToStringBuilder;

/**
 * The raw content of one CSV file in a GTFS feed: the column names from the header and the values
 * of each row, unparsed and in file order.
 * <p>
 * Every row has exactly one value per column. A value is {@code null} if the row has fewer fields
 * than the header; an empty field in the file is kept as an empty string.
 */
public final class RawGtfsFile implements Serializable {

  private final String name;
  private final List<String> columns;
  private final Map<String, Integer> columnIndex;
  private final List<String[]> rows;

  /**
   * @param rows the values of each row, each array must have the same length as {@code columns}.
   *             The arrays are not copied, the caller must not modify them afterwards.
   */
  public RawGtfsFile(String name, List<String> columns, List<String[]> rows) {
    this.name = Objects.requireNonNull(name);
    this.columns = List.copyOf(columns);
    this.columnIndex = new HashMap<>();
    for (int i = 0; i < this.columns.size(); i++) {
      if (columnIndex.putIfAbsent(this.columns.get(i), i) != null) {
        throw new IllegalArgumentException(
          "Duplicate column '%s' in %s".formatted(this.columns.get(i), name)
        );
      }
    }
    for (var row : rows) {
      if (row.length != this.columns.size()) {
        throw new IllegalArgumentException(
          "Row in %s has %d values, expected %d".formatted(name, row.length, this.columns.size())
        );
      }
    }
    this.rows = List.copyOf(rows);
  }

  /**
   * The file name, for example {@code stops.txt}.
   */
  public String name() {
    return name;
  }

  /**
   * The column names, in the order of the header.
   */
  public List<String> columns() {
    return columns;
  }

  public boolean hasColumn(String column) {
    return columnIndex.containsKey(column);
  }

  /**
   * The number of rows, not counting the header.
   */
  public int size() {
    return rows.size();
  }

  /**
   * The row at the given index; the first row after the header has index 0.
   */
  public RawGtfsRow row(int index) {
    return new RawGtfsRow(this, rows.get(index));
  }

  /**
   * All rows, in file order.
   */
  public List<RawGtfsRow> rows() {
    return new AbstractList<>() {
      @Override
      public RawGtfsRow get(int index) {
        return row(index);
      }

      @Override
      public int size() {
        return rows.size();
      }
    };
  }

  public Stream<RawGtfsRow> stream() {
    return rows().stream();
  }

  /**
   * The index of a column, or -1 if the file has no such column.
   */
  public int columnIndex(String column) {
    var index = columnIndex.get(column);
    return index == null ? -1 : index;
  }

  @Override
  public String toString() {
    return ToStringBuilder.of(RawGtfsFile.class)
      .addStr("name", name)
      .addCol("columns", columns)
      .addNum("rows", rows.size())
      .toString();
  }
}
