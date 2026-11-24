package org.opentripplanner.ext.rawgtfs.configure;

import dagger.Module;
import dagger.Provides;
import jakarta.inject.Singleton;
import org.opentripplanner.ext.rawgtfs.RawGtfsRepository;
import org.opentripplanner.ext.rawgtfs.internal.DefaultRawGtfsRepository;

@Module
public class RawGtfsRepositoryModule {

  @Provides
  @Singleton
  static RawGtfsRepository provideRawGtfsRepository() {
    return new DefaultRawGtfsRepository();
  }
}
