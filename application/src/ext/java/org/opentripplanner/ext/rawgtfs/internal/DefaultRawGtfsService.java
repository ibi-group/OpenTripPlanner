package org.opentripplanner.ext.rawgtfs.internal;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.opentripplanner.ext.rawgtfs.RawGtfsRepository;
import org.opentripplanner.ext.rawgtfs.RawGtfsService;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFeed;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsFile;
import org.opentripplanner.ext.rawgtfs.model.RawGtfsValues;

public class DefaultRawGtfsService implements RawGtfsService {

  private final RawGtfsRepository repository;

  public DefaultRawGtfsService(RawGtfsRepository repository) {
    this.repository = repository;
  }

  @Override
  public Collection<RawGtfsFeed> listFeeds() {
    return repository.listFeeds();
  }

  @Override
  public Optional<RawGtfsFeed> findFeed(String feedId) {
    return repository.findFeed(feedId);
  }

  @Override
  public Optional<RawGtfsFile> findFile(String feedId, String fileName) {
    return repository.findFeed(feedId).flatMap(feed -> feed.findFile(fileName));
  }

  @Override
  public List<RawGtfsValues> findRawValues(String fileName, List<String> columns) {
    var result = new ArrayList<RawGtfsValues>();
    for (var feed : repository.listFeeds()) {
      feed.findFile(fileName).ifPresent(file -> addValues(feed.feedId(), file, columns, result));
    }
    return result;
  }

  @Override
  public List<RawGtfsValues> findRawValues(String feedId, String fileName, List<String> columns) {
    var result = new ArrayList<RawGtfsValues>();
    findFile(feedId, fileName).ifPresent(file -> addValues(feedId, file, columns, result));
    return result;
  }

  private static void addValues(
    String feedId,
    RawGtfsFile file,
    List<String> columns,
    List<RawGtfsValues> result
  ) {
    // Look up the column indexes once per file, not once per row
    int[] indexes = columns.stream().mapToInt(file::columnIndex).toArray();
    for (var row : file.rows()) {
      var values = new ArrayList<String>(indexes.length);
      for (int index : indexes) {
        values.add(row.get(index));
      }
      result.add(new RawGtfsValues(feedId, columns, values));
    }
  }
}
