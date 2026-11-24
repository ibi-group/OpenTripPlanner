package org.opentripplanner.ext.rawgtfs.internal.graphbuilder;

import java.io.IOException;
import org.opentripplanner.ext.rawgtfs.RawGtfsRepository;
import org.opentripplanner.graph_builder.model.ConfiguredCompositeDataSource;
import org.opentripplanner.graph_builder.model.GraphBuilderModule;
import org.opentripplanner.gtfs.config.GtfsFeedParameters;
import org.opentripplanner.gtfs.graphbuilder.GtfsBundle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads all files, columns and rows of each configured GTFS feed into the
 * {@link RawGtfsRepository}, without interpreting the values. The feed id is resolved the same way
 * as in the regular GTFS import, so the raw data can be matched with the transit model.
 */
public class RawGtfsGraphBuilder implements GraphBuilderModule {

  private static final Logger LOG = LoggerFactory.getLogger(RawGtfsGraphBuilder.class);

  private final Iterable<ConfiguredCompositeDataSource<GtfsFeedParameters>> gtfsDataSources;
  private final RawGtfsRepository repository;

  public RawGtfsGraphBuilder(
    Iterable<ConfiguredCompositeDataSource<GtfsFeedParameters>> gtfsDataSources,
    RawGtfsRepository repository
  ) {
    this.gtfsDataSources = gtfsDataSources;
    this.repository = repository;
  }

  @Override
  public void buildGraph() {
    for (var data : gtfsDataSources) {
      var bundle = new GtfsBundle(data.dataSource(), data.config());
      LOG.info("Reading raw GTFS data from {}", bundle.feedInfo());
      try {
        var feed = new RawGtfsFeedReader().read(bundle.getFeedId(), data.dataSource());
        repository.addFeed(feed);
      } catch (IOException e) {
        throw new RuntimeException("Failed to read raw GTFS data from " + bundle.feedInfo(), e);
      }
    }
  }
}
