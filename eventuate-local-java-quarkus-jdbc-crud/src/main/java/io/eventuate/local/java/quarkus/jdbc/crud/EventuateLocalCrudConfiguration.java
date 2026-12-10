package io.eventuate.local.java.quarkus.jdbc.crud;

import io.eventuate.common.id.IdGenerator;
import io.eventuate.common.database.jdbc.EventuateCommonJdbcOperations;
import io.eventuate.common.database.jdbc.EventuateJdbcStatementExecutor;
import io.eventuate.common.database.jdbc.EventuateTransactionTemplate;
import io.eventuate.common.database.jdbc.sqldialect.SqlDialectSelector;
import io.eventuate.javaclient.jdbc.EventuateJdbcAccess;
import io.eventuate.common.database.jdbc.EventuateSchema;
import io.eventuate.javaclient.commonimpl.crud.AggregateCrud;
import io.eventuate.javaclient.commonimpl.crud.adapters.SyncToAsyncAggregateCrudAdapter;
import io.eventuate.local.java.crud.EventuateLocalAggregateCrud;
import io.eventuate.local.java.crud.EventuateLocalJdbcAccess;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import jakarta.inject.Singleton;
import java.util.Optional;

@Singleton
public class EventuateLocalCrudConfiguration {
  @Singleton
  public EventuateJdbcAccess eventuateJdbcAccess(IdGenerator idGenerator,
                                                 EventuateTransactionTemplate eventuateTransactionTemplate,
                                                 EventuateJdbcStatementExecutor eventuateJdbcStatementExecutor,
                                                 EventuateCommonJdbcOperations eventuateCommonJdbcOperations,
                                                 EventuateSchema eventuateSchema,
                                                 SqlDialectSelector sqlDialectSelector,
                                                 @ConfigProperty(name = "eventuateDatabase") String dbName) {
    return new EventuateLocalJdbcAccess(idGenerator,
            eventuateTransactionTemplate,
            eventuateJdbcStatementExecutor,
            eventuateCommonJdbcOperations,
            sqlDialectSelector.getDialect(dbName, Optional.empty()),
            eventuateSchema);
  }

  @Singleton
  public EventuateLocalAggregateCrud eventuateLocalAggregateCrud(EventuateTransactionTemplate transactionTemplate,
                                                                 EventuateJdbcAccess eventuateJdbcAccess) {
    return new EventuateLocalAggregateCrud(transactionTemplate, eventuateJdbcAccess);
  }

  @Singleton
  public AggregateCrud asyncAggregateCrud(io.eventuate.javaclient.commonimpl.crud.sync.AggregateCrud aggregateCrud) {
    return new SyncToAsyncAggregateCrudAdapter(aggregateCrud);
  }
}
