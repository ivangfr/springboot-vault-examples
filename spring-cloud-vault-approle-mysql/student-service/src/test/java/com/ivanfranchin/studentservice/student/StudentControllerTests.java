package com.ivanfranchin.studentservice.student;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ivanfranchin.studentservice.student.model.Student;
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
@WebMvcTest(StudentController.class)
@TestPropertySource(
    properties = {
      "spring.cloud.consul.enabled=false",
      "spring.cloud.discovery.enabled=false",
      "spring.cloud.vault.enabled=false",
      "spring.datasource.username=vault-student-user",
      "spring.datasource.password=vault-student-secret",
      "message=My student secret message"
    })
class StudentControllerTests {

  @Autowired private RestTestClient restTestClient;

  @MockitoBean private StudentRepository studentRepository;

  @Test
  void testGetSecretMessage() {
    restTestClient
        .get()
        .uri("/api/students/secretMessage")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .isEqualTo("My student secret message");
  }

  @Test
  void testGetDBCredentials() {
    restTestClient
        .get()
        .uri("/api/students/dbcredentials")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody(String.class)
        .isEqualTo("vault-student-user/vault-student-secret");
  }

  @Test
  void testGetStudents() {
    when(studentRepository.findAll())
        .thenReturn(List.of(new Student("Ivan", "Franchin", "ivan.franchin@test.com")));

    restTestClient
        .get()
        .uri("/api/students")
        .exchange()
        .expectStatus()
        .isOk()
        .expectBody()
        .jsonPath("$.size()")
        .isEqualTo(1)
        .jsonPath("[0].firstName")
        .isEqualTo("Ivan")
        .jsonPath("[0].lastName")
        .isEqualTo("Franchin")
        .jsonPath("[0].email")
        .isEqualTo("ivan.franchin@test.com");
  }

  @Test
  void testCreateStudent() {
    when(studentRepository.save(any(Student.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    restTestClient
        .post()
        .uri("/api/students")
        .contentType(MediaType.APPLICATION_JSON)
        .body(new CreateStudentRequestBody("Ivan", "Franchin", "ivan.franchin@test.com"))
        .exchange()
        .expectStatus()
        .isCreated()
        .expectBody()
        .jsonPath("$.firstName")
        .isEqualTo("Ivan")
        .jsonPath("$.lastName")
        .isEqualTo("Franchin")
        .jsonPath("$.email")
        .isEqualTo("ivan.franchin@test.com");
  }

  record CreateStudentRequestBody(String firstName, String lastName, String email) {}
}
