package io.eventuate.local.java.quarkus.jdbc.events;

import io.eventuate.local.java.events.EventuateKafkaAggregateSubscriptions;
import io.quarkus.runtime.Startup;

import jakarta.annotation.PreDestroy;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Startup
@Singleton
public class EventuateKafkaAggregateSubscriptionCleaner {

  @Inject
  Instance<EventuateKafkaAggregateSubscriptions> eventuateKafkaAggregateSubscriptionCleaners;

  @PreDestroy
  public void clean() {
    eventuateKafkaAggregateSubscriptionCleaners.stream().forEach(EventuateKafkaAggregateSubscriptions::cleanUp);
  }

}
