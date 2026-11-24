package org.opentripplanner.ext.rawgtfs;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFeed;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFile;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsValues;

/**
 * Read access to the raw GTFS data stored in the {@link RawGtfsRepository}. Use it to look up
 * values that OTP does not map into its transit model, for example extra columns in
 * {@code trips.txt}.
 */
public interface RawGtfsService {
  /**
   * All imported feeds.
   */
  Collection<RawGtfsFeed> listFeeds();

  /**
   * Find a feed by its OTP feed id.
   */
  Optional<RawGtfsFeed> findFeed(String feedId);

  /**
   * Find a file, for example {@code stops.txt}, in the feed with the given OTP feed id.
   */
  Optional<RawGtfsFile> findFile(String feedId, String fileName);

  /**
   * The raw values of the given columns for every row of the given file, in all feeds. For example
   * {@code findRawValues("trips.txt", List.of("trip_id", "branch_code"))} returns the trip id and
   * branch code of every trip. Feeds without the file contribute no rows; a column missing in a
   * file has the value {@code null}.
   */
  List<RawGtfsValues> findRawValues(String fileName, List<String> columns);

  /**
   * Same as {@link #findRawValues(String, List)}, but only for the feed with the given OTP feed id.
   */
  List<RawGtfsValues> findRawValues(String feedId, String fileName, List<String> columns);
}
