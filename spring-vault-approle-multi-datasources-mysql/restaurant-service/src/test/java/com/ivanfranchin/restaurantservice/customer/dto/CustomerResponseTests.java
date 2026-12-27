package com.ivanfranchin.restaurantservice.customer.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.restaurantservice.customer.model.Customer;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class CustomerResponseTests {

  @Test
  void testFrom() {
    Customer customer = new Customer("Ivan Franchin", "ivan.franchin@test.com");
    ReflectionTestUtils.setField(customer, "id", 1L);

    CustomerResponse response = CustomerResponse.from(customer);

    assertThat(response.id()).isEqualTo(1L);
    assertThat(response.name()).isEqualTo("Ivan Franchin");
    assertThat(response.email()).isEqualTo("ivan.franchin@test.com");
  }
}
