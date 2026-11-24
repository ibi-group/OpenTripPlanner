package org.opentripplanner.ext.rawgtfs;

import java.io.Serializable;
import java.util.Collection;
import java.util.Optional;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFeed;

/**
 * Holds the unparsed content of every GTFS feed imported during graph build: every file, every
 * column and every row, with the values kept exactly as they appear in the CSV. This makes data
 * available that OTP otherwise discards, for example non-standard columns or files that the
 * GTFS mapping does not support.
 */
public interface RawGtfsRepository extends Serializable {
  /**
   * Add a feed. A feed already stored with the same feed id is replaced.
   */
  void addFeed(RawGtfsFeed feed);

  /**
   * All stored feeds, in the order they were added.
   */
  Collection<RawGtfsFeed> listFeeds();

  /**
   * Find a feed by its OTP feed id, the same id that is used for the feed's transit entities.
   */
  Optional<RawGtfsFeed> findFeed(String feedId);
}
