package org.opentripplanner.ext.rawgtfs.model;

import java.io.Serializable;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.opentripplanner.utils.tostring.ToStringBuilder;

/**
 * The raw content of one GTFS feed: each CSV file in the feed, keyed by its file name (for
 * example {@code stops.txt}).
 */
public final class RawGtfsFeed implements Serializable {

  private final String feedId;
  private final Map<String, RawGtfsFile> files;

  public RawGtfsFeed(String feedId, List<RawGtfsFile> files) {
    this.feedId = Objects.requireNonNull(feedId);
    var map = new LinkedHashMap<String, RawGtfsFile>();
    for (var file : files) {
      if (map.put(file.name(), file) != null) {
        throw new IllegalArgumentException("Duplicate file in feed " + feedId + ": " + file.name());
      }
    }
    this.files = map;
  }

  /**
   * The OTP feed id, the same id that is used for the feed's transit entities.
   */
  public String feedId() {
    return feedId;
  }

  /**
   * All files in the feed, in the order they were read.
   */
  public Collection<RawGtfsFile> listFiles() {
    return files.values();
  }

  /**
   * Find a file by its name, for example {@code stop_times.txt}.
   */
  public Optional<RawGtfsFile> findFile(String name) {
    return Optional.ofNullable(files.get(name));
  }

  @Override
  public String toString() {
    return ToStringBuilder.of(RawGtfsFeed.class)
      .addStr("feedId", feedId)
      .addCol("files", files.keySet())
      .toString();
  }
}
