package io.eventuate.javaclient.quarkus.common.crud;

import io.eventuate.AggregateRepository;
import io.eventuate.CompositeMissingApplyEventMethodStrategy;
import io.quarkus.runtime.Startup;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Startup
@Singleton
public class AggregateRepositoryInitializer {

  @Inject
  CompositeMissingApplyEventMethodStrategy strategies;

  @Inject
  Instance<AggregateRepository> aggregateRepositories;

  @Inject
  Instance<io.eventuate.sync.AggregateRepository> syncAggregateRepositories;

  @PostConstruct
  public void setMissingStrategies() {
    aggregateRepositories.stream().forEach(aggregateRepository -> aggregateRepository.setMissingApplyEventMethodStrategy(strategies.toMissingApplyEventMethodStrategy()));
    syncAggregateRepositories.stream().forEach(aggregateRepository -> aggregateRepository.setMissingApplyEventMethodStrategy(strategies.toMissingApplyEventMethodStrategy()));
  }
}
