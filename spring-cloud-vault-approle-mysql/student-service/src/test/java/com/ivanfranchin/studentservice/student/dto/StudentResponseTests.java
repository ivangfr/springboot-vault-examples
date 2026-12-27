package com.ivanfranchin.studentservice.student.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.studentservice.student.model.Student;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class StudentResponseTests {

  @Test
  void testFrom() {
    Student student = new Student("Ivan", "Franchin", "ivan.franchin@test.com");
    ReflectionTestUtils.setField(student, "id", 1L);

    StudentResponse response = StudentResponse.from(student);

    assertThat(response.id()).isEqualTo(1L);
    assertThat(response.firstName()).isEqualTo("Ivan");
    assertThat(response.lastName()).isEqualTo("Franchin");
    assertThat(response.email()).isEqualTo("ivan.franchin@test.com");
  }
}
