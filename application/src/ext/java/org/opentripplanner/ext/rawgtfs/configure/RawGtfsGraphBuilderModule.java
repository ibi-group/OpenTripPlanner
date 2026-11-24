package org.opentripplanner.ext.rawgtfs.configure;

import dagger.Module;
import dagger.Provides;
import jakarta.inject.Singleton;
import org.jspecify.annotations.Nullable;
import org.opentripplanner.ext.rawgtfs.RawGtfsRepository;
import org.opentripplanner.ext.rawgtfs.internal.graphbuilder.RawGtfsGraphBuilder;
import org.opentripplanner.framework.application.OTPFeature;
import org.opentripplanner.graph_builder.GraphBuilderDataSources;

@Module
public class RawGtfsGraphBuilderModule {

  @Provides
  @Singleton
  @Nullable
  static RawGtfsGraphBuilder provideRawGtfsGraphBuilder(
    GraphBuilderDataSources dataSources,
    @Nullable RawGtfsRepository rawGtfsRepository
  ) {
    if (OTPFeature.RawGtfs.isOff() || rawGtfsRepository == null) {
      return null;
    }
    return new RawGtfsGraphBuilder(dataSources.getGtfsConfiguredDataSource(), rawGtfsRepository);
  }
}
