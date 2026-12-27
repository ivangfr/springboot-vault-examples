package com.ivanfranchin.studentservice.student.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.studentservice.student.dto.CreateStudentRequest;
import org.junit.jupiter.api.Test;

class StudentTests {

  @Test
  void testFrom() {
    Student student =
        Student.from(new CreateStudentRequest("Ivan", "Franchin", "ivan.franchin@test.com"));

    assertThat(student.getFirstName()).isEqualTo("Ivan");
    assertThat(student.getLastName()).isEqualTo("Franchin");
    assertThat(student.getEmail()).isEqualTo("ivan.franchin@test.com");
  }
}
