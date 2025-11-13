package com.reliaquest.api.client;

import com.reliaquest.api.client.dto.DeleteEmployeeRequest;
import com.reliaquest.api.exception.NotFoundException;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.RemoteEmployee;
import com.reliaquest.api.model.ServerResponse;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeApiClient {

    private final MockEmployeeClient mockEmployeeClient;

    public List<RemoteEmployee> getAllEmployees() {
        log.debug("Requesting all employees from mock server");
        ServerResponse<List<RemoteEmployee>> response = mockEmployeeClient.getEmployees();
        List<RemoteEmployee> data = Optional.ofNullable(response.getData()).orElse(List.of());
        log.debug("employees_received={}", data.size());
        return data;
    }

    public Optional<RemoteEmployee> getEmployeeById(String id) {
        log.debug("Requesting employee by id {}", id);
        try {
            ServerResponse<RemoteEmployee> response = mockEmployeeClient.getEmployee(id);
            Optional<RemoteEmployee> result = Optional.ofNullable(response.getData());
            log.debug("lookup id={} found={}", id, result.isPresent());
            return result;
        } catch (NotFoundException notFound) {
            log.debug("lookup id={} not_found", id);
            return Optional.empty();
        }
    }

    public Optional<RemoteEmployee> createEmployee(CreateEmployeeRequest input) {
        log.debug("Creating employee via mock server");
        ServerResponse<RemoteEmployee> response = mockEmployeeClient.createEmployee(input);
        Optional<RemoteEmployee> created = Optional.ofNullable(response.getData());
        log.debug("create success={}", created.isPresent());
        return created;
    }

    public boolean deleteEmployeeByName(String name) {
        log.debug("Deleting employee by name via body {}", name);
        try {
            ServerResponse<Boolean> response = mockEmployeeClient.deleteEmployee(new DeleteEmployeeRequest(name));
            if (Boolean.TRUE.equals(response.getData())) {
                log.debug("delete_by_name body ok name='{}'", name);
                return true;
            }
        } catch (RuntimeException ex) {
            log.debug("Body-based DELETE failed", name);
        }
        log.warn("Delete by name via body failed or returned false for {}", name);
        return false;
    }
}
