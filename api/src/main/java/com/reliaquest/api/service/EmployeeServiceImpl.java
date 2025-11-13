package com.reliaquest.api.service;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.mapper.EmployeeMapper;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.RemoteEmployee;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeApiClient employeeApiClient;

    @Override
    public List<Employee> getAllEmployees() {
        List<Employee> employees = employeeApiClient.getAllEmployees().stream()
                .map(EmployeeMapper::toEmployee)
                .collect(Collectors.toList());
        log.debug("employees count={}", employees.size());
        return employees;
    }

    @Override
    public List<Employee> searchEmployeesByName(String searchString) {
        String needle = Optional.ofNullable(searchString).orElse("").toLowerCase();
        List<Employee> matches = employeeApiClient.getAllEmployees().stream()
                .filter(e -> e.getName() != null && e.getName().toLowerCase().contains(needle))
                .map(EmployeeMapper::toEmployee)
                .collect(Collectors.toList());
        log.debug("query='{}' matches={}", needle, matches.size());
        return matches;
    }

    @Override
    public Optional<Employee> getEmployeeById(String id) {
        Optional<Employee> employee = employeeApiClient.getEmployeeById(id).map(EmployeeMapper::toEmployee);
        log.debug("lookup id={} found={}", id, employee.isPresent());
        return employee;
    }

    @Override
    public Integer getHighestSalary() {
        Integer highest = employeeApiClient.getAllEmployees().stream()
                .map(RemoteEmployee::getSalary)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(0);
        log.debug("max_salary={}", highest);
        return highest;
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        List<String> top = employeeApiClient.getAllEmployees().stream()
                .sorted(Comparator.comparing(RemoteEmployee::getSalary).reversed())
                .limit(10)
                .map(RemoteEmployee::getName)
                .collect(Collectors.toList());
        log.debug("top_earners={}", top);
        return top;
    }

    @Override
    public Optional<Employee> createEmployee(CreateEmployeeRequest input) {
        Optional<Employee> created = employeeApiClient.createEmployee(input).map(EmployeeMapper::toEmployee);
        log.debug("create success={}", created.isPresent());
        return created;
    }

    @Override
    public Optional<String> deleteEmployeeById(String id) {
        Optional<RemoteEmployee> remote = employeeApiClient.getEmployeeById(id);
        if (remote.isEmpty()) {
            log.debug("Employee not found with id={}", id);
            return Optional.empty();
        }
        String name = remote.get().getName();
        boolean deleted = employeeApiClient.deleteEmployeeByName(name);
        if (!deleted) {
            log.error("Failed to delete employee by name {}", name);
            return Optional.empty();
        }
        log.debug("Employee deleted with id={} and name='{}'", id, name);
        return Optional.ofNullable(name);
    }
}
