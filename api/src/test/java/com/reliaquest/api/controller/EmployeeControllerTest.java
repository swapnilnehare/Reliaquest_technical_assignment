package com.reliaquest.api.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.exception.BadRequestException;
import com.reliaquest.api.exception.NotFoundException;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import feign.Request;
import feign.RequestTemplate;
import feign.RetryableException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = EmployeeController.class)
@Import(GlobalExceptionHandler.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @Test
    void getAllEmployees_returnsOk() throws Exception {
        when(employeeService.getAllEmployees())
                .thenReturn(List.of(Employee.builder().id("1").name("emp1").build()));
        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("emp1"));
    }

    @Test
    void getEmployeeById_notFound() throws Exception {
        when(employeeService.getEmployeeById("x")).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/v1/employee/x")).andExpect(status().isNotFound());
    }

    @Test
    void getEmployeeById_success() throws Exception {
        when(employeeService.getEmployeeById("1"))
                .thenReturn(Optional.of(Employee.builder().id("1").name("emp1").build()));
        mockMvc.perform(get("/api/v1/employee/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("emp1"));
    }

    @Test
    void searchEmployees_success() throws Exception {
        when(employeeService.searchEmployeesByName("emp"))
                .thenReturn(List.of(Employee.builder().name("emp1").build()));
        mockMvc.perform(get("/api/v1/employee/search/emp"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("emp1"));
    }

    @Test
    void highestSalary_success() throws Exception {
        when(employeeService.getHighestSalary()).thenReturn(123);
        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().string("123"));
    }

    @Test
    void topTen_success() throws Exception {
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(List.of("emp1", "emp2"));
        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("emp1"));
    }

    @Test
    void createEmployee_returnsCreatedEntity() throws Exception {
        CreateEmployeeRequest req = new CreateEmployeeRequest();
        req.setName("emp1");
        req.setAge(30);
        req.setTitle("Engineer");
        req.setSalary(1000);
        Employee saved = Employee.builder()
                .id("1")
                .name("emp1")
                .age(30)
                .title("Engineer")
                .salary(1000)
                .build();
        when(employeeService.createEmployee(req)).thenReturn(Optional.of(saved));

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"));
    }

    @Test
    void createEmployee_badRequest() throws Exception {
        CreateEmployeeRequest req = new CreateEmployeeRequest();
        req.setName("Bad");
        when(employeeService.createEmployee(req)).thenReturn(Optional.empty());
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteEmployeeById_returnsName() throws Exception {
        when(employeeService.deleteEmployeeById("1")).thenReturn(Optional.of("emp1"));
        mockMvc.perform(delete("/api/v1/employee/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("emp1"));
    }

    @Test
    void deleteEmployeeById_notFound() throws Exception {
        when(employeeService.deleteEmployeeById("1")).thenReturn(Optional.empty());
        mockMvc.perform(delete("/api/v1/employee/1")).andExpect(status().isNotFound());
    }

    @Test
    void getEmployeeById_notFoundExceptionMappedTo404() throws Exception {
        when(employeeService.getEmployeeById("nf")).thenThrow(new NotFoundException("not found"));
        mockMvc.perform(get("/api/v1/employee/nf"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createEmployee_badRequestExceptionMappedTo400() throws Exception {
        CreateEmployeeRequest req = new CreateEmployeeRequest();
        req.setName("bad");
        req.setAge(10);
        req.setTitle("X");
        req.setSalary(0);
        when(employeeService.createEmployee(req)).thenThrow(new BadRequestException("bad input"));
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getEmployeeById_retryable429Surfaced() throws Exception {
        Request request = Request.create(
                Request.HttpMethod.GET, "/api/v1/employee/1", Collections.emptyMap(), null, new RequestTemplate());
        when(employeeService.getEmployeeById("1"))
                .thenThrow(
                        new RetryableException(429, "Too Many Requests", Request.HttpMethod.GET, (Long) null, request));
        mockMvc.perform(get("/api/v1/employee/1"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.status").value(429));
    }

    @Test
    void getEmployeeById_retryable5xxSurfaced() throws Exception {
        Request request = Request.create(
                Request.HttpMethod.GET, "/api/v1/employee/1", Collections.emptyMap(), null, new RequestTemplate());
        when(employeeService.getEmployeeById("1"))
                .thenThrow(new RetryableException(
                        503, "Service Unavailable", Request.HttpMethod.GET, (Long) null, request));
        mockMvc.perform(get("/api/v1/employee/1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }
}
