package org.opentripplanner.ext.rawgtfs.internal;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.opentripplanner.ext.rawgtfs.RawGtfsRepository;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFeed;

public class DefaultRawGtfsRepository implements RawGtfsRepository {

  private final Map<String, RawGtfsFeed> feeds = new LinkedHashMap<>();

  @Override
  public void addFeed(RawGtfsFeed feed) {
    feeds.put(feed.feedId(), feed);
  }

  @Override
  public Collection<RawGtfsFeed> listFeeds() {
    return Collections.unmodifiableCollection(feeds.values());
  }

  @Override
  public Optional<RawGtfsFeed> findFeed(String feedId) {
    return Optional.ofNullable(feeds.get(feedId));
  }
}
