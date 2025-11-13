package com.reliaquest.api.service;

import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;
import java.util.List;
import java.util.Optional;

public interface EmployeeService {

    List<Employee> getAllEmployees();

    List<Employee> searchEmployeesByName(String searchString);

    Optional<Employee> getEmployeeById(String id);

    Integer getHighestSalary();

    List<String> getTopTenHighestEarningEmployeeNames();

    Optional<Employee> createEmployee(CreateEmployeeRequest input);

    Optional<String> deleteEmployeeById(String id);
}
