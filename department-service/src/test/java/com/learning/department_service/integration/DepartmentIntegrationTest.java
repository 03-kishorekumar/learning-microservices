//  Integration Test (@SpringBootTest)
//  Tests complete flow. Real Spring context.
//  Uses H2 database. No mocking.

package com.learning.department_service.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.department_service.Dto.DepartmentRequestDto;
import com.learning.department_service.Entity.Department;
import com.learning.department_service.Repository.DepartmentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


// @SpringBootTest — loads FULL application context
// Tests entire flow: Controller → Service → Repository → DB
// @AutoConfigureMockMvc — adds MockMvc to full context
// @ActiveProfiles("test") — uses application-test.yml (H2)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class DepartmentIntegrationTest
{
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DepartmentRepository departmentRepository;

    @BeforeEach
    void setUp() {
        // Clean DB before each test
        departmentRepository.deleteAll();

        // Pre-insert test data directly into H2
        departmentRepository.save(Department.builder()
                .departmentCode("IT001")
                .departmentName("Information Technology")
                .location("Chennai")
                .build());
    }

    @AfterEach
    void tearDown() {
        departmentRepository.deleteAll();
    }

    // INTEGRATION TEST 1
    // Full flow: POST request → Controller → Service
    // → Repository → H2 DB → 201 response
    @Test
    @DisplayName("Full flow: Create department end to end")
    void createDepartment_FullFlow_Returns201() throws Exception {

        DepartmentRequestDto requestDto = DepartmentRequestDto.builder()
                .departmentCode("HR001")
                .departmentName("Human Resources")
                .location("Bangalore")
                .build();

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.departmentCode").value("HR001"))
                .andExpect(jsonPath("$.id").isNotEmpty());

        // Verify actually saved in H2 DB
        assertThat(departmentRepository.findByDepartmentCode("HR001")).isPresent();
    }

}


//        DepartmentIntegrationTest
//          ↓
//        @SpringBootTest
//          ↓
//        Full Spring Application
//          ↓
//        Controller
//          ↓
//        Service
//          ↓
//        Repository
//          ↓
//        H2 Database
