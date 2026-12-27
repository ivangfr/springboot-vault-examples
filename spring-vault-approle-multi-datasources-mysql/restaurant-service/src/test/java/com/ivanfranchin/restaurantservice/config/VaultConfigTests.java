package com.ivanfranchin.restaurantservice.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.vault.authentication.AppRoleAuthentication;
import org.springframework.vault.client.VaultEndpoint;

class VaultConfigTests {

  private MockEnvironment environment;

  private VaultConfig vaultConfig;

  @BeforeEach
  void setUp() {
    environment = new MockEnvironment();

    ApplicationContext applicationContext = mock(ApplicationContext.class);
    when(applicationContext.getEnvironment()).thenReturn(environment);

    vaultConfig = new VaultConfig();
    vaultConfig.setApplicationContext(applicationContext);
  }

  @Test
  void testVaultEndpointWhenVaultUriIsNotSet() {
    assertThatThrownBy(() -> vaultConfig.vaultEndpoint()).isInstanceOf(IllegalStateException.class);
  }

  @Test
  void testVaultEndpointWhenVaultUriIsSet() {
    environment.setProperty("vault.uri", "http://localhost:8200");

    VaultEndpoint vaultEndpoint = vaultConfig.vaultEndpoint();

    assertThat(vaultEndpoint.getHost()).isEqualTo("localhost");
    assertThat(vaultEndpoint.getPort()).isEqualTo(8200);
  }

  @Test
  void testClientAuthenticationWhenRoleIdIsNotSet() {
    assertThatThrownBy(() -> vaultConfig.clientAuthentication())
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void testClientAuthenticationWhenRoleIdIsSet() {
    environment.setProperty("vault.uri", "http://localhost:8200");
    environment.setProperty("vault.app-role.role-id", "restaurant-service");

    assertThat(vaultConfig.clientAuthentication()).isInstanceOf(AppRoleAuthentication.class);
  }
}
