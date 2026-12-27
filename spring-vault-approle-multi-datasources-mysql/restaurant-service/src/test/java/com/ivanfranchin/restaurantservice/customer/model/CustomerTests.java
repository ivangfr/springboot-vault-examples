package com.ivanfranchin.restaurantservice.customer.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.restaurantservice.customer.dto.CreateCustomerRequest;
import org.junit.jupiter.api.Test;

class CustomerTests {

  @Test
  void testFrom() {
    Customer customer =
        Customer.from(new CreateCustomerRequest("Ivan Franchin", "ivan.franchin@test.com"));

    assertThat(customer.getName()).isEqualTo("Ivan Franchin");
    assertThat(customer.getEmail()).isEqualTo("ivan.franchin@test.com");
  }
}
