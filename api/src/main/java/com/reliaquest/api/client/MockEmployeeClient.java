package com.reliaquest.api.client;

import com.reliaquest.api.client.dto.DeleteEmployeeRequest;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.RemoteEmployee;
import com.reliaquest.api.model.ServerResponse;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "mockEmployeeClient",
        url = "${mock.server.base-url}",
        configuration = MockEmployeeFeignConfig.class)
public interface MockEmployeeClient {

    @GetMapping
    ServerResponse<List<RemoteEmployee>> getEmployees();

    @GetMapping("/{id}")
    ServerResponse<RemoteEmployee> getEmployee(@PathVariable("id") String id);

    @PostMapping(consumes = "application/json")
    ServerResponse<RemoteEmployee> createEmployee(@RequestBody CreateEmployeeRequest input);

    @DeleteMapping(consumes = "application/json")
    ServerResponse<Boolean> deleteEmployee(@RequestBody DeleteEmployeeRequest request);
}
