package com.ivanfranchin.restaurantservice;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ivanfranchin.restaurantservice.customer.CustomerController;
import com.ivanfranchin.restaurantservice.customer.CustomerRepository;
import com.ivanfranchin.restaurantservice.customer.model.Customer;
import com.ivanfranchin.restaurantservice.dish.DishController;
import com.ivanfranchin.restaurantservice.dish.DishRepository;
import com.ivanfranchin.restaurantservice.dish.model.Dish;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;

@AutoConfigureRestTestClient
@WebMvcTest(controllers = {CustomerController.class, DishController.class})
@TestPropertySource(
    properties = {
      "datasource.customer.username=vault-customer-user",
      "datasource.customer.password=vault-customer-secret",
      "datasource.dish.username=vault-dish-user",
      "datasource.dish.password=vault-dish-secret",
      "secret.restaurant-service.message=My restaurant secret message"
    })
class RestaurantControllersTests {

  @Autowired private RestTestClient restTestClient;

  @MockitoBean private CustomerRepository customerRepository;

  @MockitoBean private DishRepository dishRepository;

  @Test
  void testGetCustomerSecretMessage() {
    restTestClient
        .get()
        .uri("/api/customers/secretMessage")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .isEqualTo("My restaurant secret message");
  }

  @Test
  void testGetDishSecretMessage() {
    restTestClient
        .get()
        .uri("/api/dishes/secretMessage")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .isEqualTo("My restaurant secret message");
  }

  @Test
  void testGetCustomerDBCredentials() {
    restTestClient
        .get()
        .uri("/api/customers/dbcredentials")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .isEqualTo("vault-customer-user/vault-customer-secret");
  }

  @Test
  void testGetDishDBCredentials() {
    restTestClient
        .get()
        .uri("/api/dishes/dbcredentials")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .isEqualTo("vault-dish-user/vault-dish-secret");
  }

  @Test
  void testGetCustomers() {
    when(customerRepository.findAll())
        .thenReturn(List.of(new Customer("Ivan Franchin", "ivan.franchin@test.com")));

    restTestClient
        .get()
        .uri("/api/customers")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.size()")
        .isEqualTo(1)
        .jsonPath("[0].name")
        .isEqualTo("Ivan Franchin")
        .jsonPath("[0].email")
        .isEqualTo("ivan.franchin@test.com");
  }

  @Test
  void testCreateCustomer() {
    when(customerRepository.save(any(Customer.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    restTestClient
        .post()
        .uri("/api/customers")
        .contentType(MediaType.APPLICATION_JSON)
        .body(new CreateCustomerRequestBody("Ivan Franchin", "ivan.franchin@test.com"))
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody()
        .jsonPath("$.name")
        .isEqualTo("Ivan Franchin")
        .jsonPath("$.email")
        .isEqualTo("ivan.franchin@test.com");
  }

  @Test
  void testGetDishes() {
    when(dishRepository.findAll())
        .thenReturn(List.of(new Dish("Pizza 4 Cheese", BigDecimal.valueOf(5.9))));

    restTestClient
        .get()
        .uri("/api/dishes")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.size()")
        .isEqualTo(1)
        .jsonPath("[0].name")
        .isEqualTo("Pizza 4 Cheese");
  }

  @Test
  void testCreateDish() {
    when(dishRepository.save(any(Dish.class))).thenAnswer(invocation -> invocation.getArgument(0));

    restTestClient
        .post()
        .uri("/api/dishes")
        .contentType(MediaType.APPLICATION_JSON)
        .body(new CreateDishRequestBody("Pizza 4 Cheese", BigDecimal.valueOf(5.9)))
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody()
        .jsonPath("$.name")
        .isEqualTo("Pizza 4 Cheese");
  }

  record CreateCustomerRequestBody(String name, String email) {}

  record CreateDishRequestBody(String name, BigDecimal price) {}
}
