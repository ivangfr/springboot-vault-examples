package com.ivanfranchin.restaurantservice.dish.config;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.zaxxer.hikari.HikariConfigMXBean;
import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.vault.core.lease.SecretLeaseContainer;
import org.springframework.vault.core.lease.domain.Lease;
import org.springframework.vault.core.lease.domain.RequestedSecret;
import org.springframework.vault.core.lease.event.LeaseListener;
import org.springframework.vault.core.lease.event.SecretLeaseCreatedEvent;

@ExtendWith(MockitoExtension.class)
class DishVaultLeaseConfigTests {

  private static final String VAULT_CREDS_PATH = "database/creds/dish-db";

  @Mock private ApplicationContext applicationContext;
  @Mock private SecretLeaseContainer leaseContainer;
  @Mock private HikariDataSource hikariDataSource;
  @Mock private HikariPoolMXBean hikariPoolMXBean;
  @Mock private HikariConfigMXBean hikariConfigMXBean;

  private ArgumentCaptor<LeaseListener> leaseListenerCaptor;

  @BeforeEach
  void setUp() {
    leaseListenerCaptor = ArgumentCaptor.forClass(LeaseListener.class);

    MockEnvironment environment = new MockEnvironment();
    environment.setProperty("datasource.dish.username", "vault-dish-user");
    environment.setProperty("datasource.dish.password", "vault-dish-secret");

    DishVaultLeaseConfig dishVaultLeaseConfig =
        new DishVaultLeaseConfig(applicationContext, environment, leaseContainer);
    ReflectionTestUtils.setField(dishVaultLeaseConfig, "vaultCredsPath", VAULT_CREDS_PATH);
    ReflectionTestUtils.invokeMethod(dishVaultLeaseConfig, "postConstruct");

    verify(leaseContainer).addLeaseListener(leaseListenerCaptor.capture());
  }

  @Test
  void testOnLeaseEventWhenCreatedEventForConfiguredPath() {
    when(applicationContext.getBean("dishDataSource")).thenReturn(hikariDataSource);
    when(hikariDataSource.getHikariPoolMXBean()).thenReturn(hikariPoolMXBean);
    when(hikariDataSource.getHikariConfigMXBean()).thenReturn(hikariConfigMXBean);

    SecretLeaseCreatedEvent event =
        new SecretLeaseCreatedEvent(
            RequestedSecret.rotating(VAULT_CREDS_PATH), Lease.none(), Map.of());

    leaseListenerCaptor.getValue().onLeaseEvent(event);

    verify(hikariPoolMXBean).softEvictConnections();
    verify(hikariConfigMXBean).setUsername("vault-dish-user");
    verify(hikariConfigMXBean).setPassword("vault-dish-secret");
  }

  @Test
  void testOnLeaseEventWhenEventIsForAnotherPath() {
    SecretLeaseCreatedEvent event =
        new SecretLeaseCreatedEvent(
            RequestedSecret.rotating("database/creds/another-role"), Lease.none(), Map.of());

    leaseListenerCaptor.getValue().onLeaseEvent(event);

    verifyNoInteractions(applicationContext);
    verifyNoMoreInteractions(leaseContainer);
  }
}
