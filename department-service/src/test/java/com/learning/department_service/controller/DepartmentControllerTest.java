//Controller Test (@WebMvcTest)
//Tests only controller layer.
//Service is mocked. No real HTTP server started.

package com.learning.department_service.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learning.department_service.Controller.DepartmentController;
import com.learning.department_service.Dto.DepartmentRequestDto;
import com.learning.department_service.Dto.DepartmentResponseDto;
import com.learning.department_service.Exception.GlobalExceptionHandler;
import com.learning.department_service.Service.DepartmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


// @WebMvcTest — loads ONLY: DepartmentController + GlobalExceptionHandler
// Everything else (service, repository) = mocked
// Fast — no DB, no full context
@WebMvcTest(controllers = {
        DepartmentController.class,
        GlobalExceptionHandler.class
})
public class DepartmentControllerTest
{

    // MockMvc — simulates HTTP requests
    // No real HTTP server started
    // Tests controller mappings + request/response
    @Autowired
    private MockMvc mockMvc;

    // ObjectMapper — converts Java object ↔ JSON string
    // Used to convert requestDto to JSON for request body
    @Autowired
    private ObjectMapper objectMapper;

    // @MockitoBean — Spring-managed mock (replaces deprecated @MockBean)
    // Different from @Mock — this goes into Spring context
    // Required in @WebMvcTest (not @ExtendWith MockitoExtension)
    @MockitoBean
    private DepartmentService departmentService;
    private DepartmentRequestDto requestDto;
    private DepartmentResponseDto responseDto;

    // @BeforeEach — runs before every @Test method
    // Sets up fresh test data for each test
    @BeforeEach
    void setUp() {
        requestDto = DepartmentRequestDto.builder()
                .departmentCode("IT001")
                .departmentName("Information Technology")
                .location("Chennai")
                .build();

        responseDto = DepartmentResponseDto.builder()
                .id(1L)
                .departmentCode("IT001")
                .departmentName("Information Technology")
                .location("Chennai")
                .build();
    }

    // TEST — POST /api/departments success → 201
    @Test
    @DisplayName("POST /api/departments - Should create and return 201")
    void createDepartment_ValidRequest_Returns201() throws Exception {

        when(departmentService.createDepartment(any(DepartmentRequestDto.class)))
                .thenReturn(responseDto);

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andDo(print())    // prints request/response to console
                .andExpect(status().isCreated())              // 201
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.departmentCode").value("IT001"))
                .andExpect(jsonPath("$.departmentName")
                        .value("Information Technology"))
                .andExpect(jsonPath("$.location").value("Chennai"));

        verify(departmentService, times(1))
                .createDepartment(any(DepartmentRequestDto.class));
    }

    // TEST — POST validation failure → 400
    @Test
    @DisplayName("POST /api/departments - Should return 400 when code is blank")
    void createDepartment_BlankCode_Returns400() throws Exception {

        DepartmentRequestDto invalidRequest = DepartmentRequestDto.builder()
                .departmentCode("")    // blank — violates @NotBlank
                .departmentName("IT")
                .location("Chennai")
                .build();

        mockMvc.perform(post("/api/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())    // 400
                .andExpect(jsonPath("$.departmentCode").exists());  // error message

        // Service should never be called if validation fails
        verify(departmentService, never())
                .createDepartment(any(DepartmentRequestDto.class));
    }


}
