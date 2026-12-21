package com.iqkv.docintelligence.catalogprocessingworker.infrastructure.config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

import com.iqkv.foundation.tenancy.TenantKeyProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Implementation of {@link TenantKeyProvider} for this worker.
 *
 * <p>Discovers tenant schemas already provisioned in this service's database by querying
 * {@code information_schema.schemata} for schemas whose names start with the {@code t_} prefix.
 * This avoids any cross-service dependency on the IAM tenant registry.
 *
 * <p>The per-service {@code docintelligence-catalog-service} owns every migration, so the tenant
 * schemas already exist by the time this worker runs; this provider only enumerates them so the
 * embedding backfill can visit each tenant in turn.
 */
@Component
public class AllTenantsKeyProvider implements TenantKeyProvider {

  private static final Logger log = LoggerFactory.getLogger(AllTenantsKeyProvider.class);

  private static final String QUERY =
      "SELECT schema_name FROM information_schema.schemata "
      + "WHERE schema_name LIKE 't_%' ORDER BY schema_name ASC";

  private static final String SCHEMA_PREFIX = "t_";

  private final DataSource dataSource;

  public AllTenantsKeyProvider(final DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @Override
  public List<String> findAllTenantKeys() {
    final List<String> keys = new ArrayList<>();
    try (final Connection connection = dataSource.getConnection();
         final PreparedStatement ps = connection.prepareStatement(QUERY);
         final ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        keys.add(rs.getString(1).substring(SCHEMA_PREFIX.length()));
      }
    } catch (final SQLException e) {
      log.error("Failed to query tenant schemas from information_schema, returning empty list", e);
    }
    log.debug("AllTenantsKeyProvider resolved {} tenant key(s)", keys.size());
    return keys;
  }
}
