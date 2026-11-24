package org.opentripplanner.ext.rawgtfs.configure;

import dagger.Module;
import dagger.Provides;
import jakarta.inject.Singleton;
import org.jspecify.annotations.Nullable;
import org.opentripplanner.ext.rawgtfs.RawGtfsRepository;
import org.opentripplanner.ext.rawgtfs.RawGtfsService;
import org.opentripplanner.ext.rawgtfs.internal.DefaultRawGtfsService;
import org.opentripplanner.framework.application.OTPFeature;

@Module
public class RawGtfsServiceModule {

  @Provides
  @Singleton
  @Nullable
  static RawGtfsService provideRawGtfsService(@Nullable RawGtfsRepository rawGtfsRepository) {
    if (OTPFeature.RawGtfs.isOff() || rawGtfsRepository == null) {
      return null;
    }
    return new DefaultRawGtfsService(rawGtfsRepository);
  }
}
