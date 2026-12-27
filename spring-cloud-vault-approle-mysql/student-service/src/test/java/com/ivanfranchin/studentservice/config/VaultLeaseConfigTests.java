package com.ivanfranchin.studentservice.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.zaxxer.hikari.HikariConfigMXBean;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.vault.core.lease.SecretLeaseContainer;
import org.springframework.vault.core.lease.domain.Lease;
import org.springframework.vault.core.lease.domain.RequestedSecret;
import org.springframework.vault.core.lease.event.LeaseListener;
import org.springframework.vault.core.lease.event.SecretLeaseCreatedEvent;
import org.springframework.vault.core.lease.event.SecretLeaseExpiredEvent;

@ExtendWith(MockitoExtension.class)
class VaultLeaseConfigTests {

  private static final String DATABASE_ROLE = "student-db";
  private static final String VAULT_CREDS_PATH = "database/creds/student-db";

  @Mock private ApplicationContext applicationContext;
  @Mock private SecretLeaseContainer leaseContainer;
  @Mock private HikariDataSource hikariDataSource;
  @Mock private HikariPoolMXBean hikariPoolMXBean;
  @Mock private HikariConfigMXBean hikariConfigMXBean;

  private ArgumentCaptor<LeaseListener> leaseListenerCaptor;

  @BeforeEach
  void setUp() {
    leaseListenerCaptor = ArgumentCaptor.forClass(LeaseListener.class);

    VaultLeaseConfig vaultLeaseConfig = new VaultLeaseConfig(applicationContext, leaseContainer);
    ReflectionTestUtils.setField(vaultLeaseConfig, "databaseRole", DATABASE_ROLE);
    ReflectionTestUtils.invokeMethod(vaultLeaseConfig, "postConstruct");

    verify(leaseContainer).addLeaseListener(leaseListenerCaptor.capture());
  }

  @AfterEach
  void tearDown() {
    System.clearProperty("spring.datasource.username");
    System.clearProperty("spring.datasource.password");
  }

  @Test
  void testOnLeaseEventWhenCreatedEventOnRotateMode() {
    when(applicationContext.getBean("dataSource")).thenReturn(hikariDataSource);
    when(hikariDataSource.getHikariPoolMXBean()).thenReturn(hikariPoolMXBean);
    when(hikariDataSource.getHikariConfigMXBean()).thenReturn(hikariConfigMXBean);

    SecretLeaseCreatedEvent event =
        new SecretLeaseCreatedEvent(
            RequestedSecret.rotating(VAULT_CREDS_PATH),
            Lease.none(),
            Map.of("username", "vault-user", "password", "vault-secret"));

    leaseListenerCaptor.getValue().onLeaseEvent(event);

    verify(hikariPoolMXBean).softEvictConnections();
    verify(hikariConfigMXBean).setUsername("vault-user");
    verify(hikariConfigMXBean).setPassword("vault-secret");
    assertThat(System.getProperty("spring.datasource.username")).isEqualTo("vault-user");
    assertThat(System.getProperty("spring.datasource.password")).isEqualTo("vault-secret");
  }

  @Test
  void testOnLeaseEventWhenExpiredEventOnRenewMode() {
    SecretLeaseExpiredEvent event =
        new SecretLeaseExpiredEvent(RequestedSecret.renewable(VAULT_CREDS_PATH), Lease.none());

    leaseListenerCaptor.getValue().onLeaseEvent(event);

    verify(leaseContainer).requestRotatingSecret(VAULT_CREDS_PATH);
  }

  @Test
  void testOnLeaseEventWhenEventIsForAnotherPath() {
    SecretLeaseCreatedEvent event =
        new SecretLeaseCreatedEvent(
            RequestedSecret.rotating("database/creds/another-role"),
            Lease.none(),
            Map.of("username", "vault-user", "password", "vault-secret"));

    leaseListenerCaptor.getValue().onLeaseEvent(event);

    verifyNoInteractions(applicationContext);
    verifyNoMoreInteractions(leaseContainer);
  }
}
