package com.reliaquest.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.reliaquest.api.client.EmployeeApiClient;
import com.reliaquest.api.model.CreateEmployeeRequest;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.RemoteEmployee;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeApiClient employeeApiClient;

    @InjectMocks
    private EmployeeServiceImpl service;

    private static RemoteEmployee remote(String id, String name, int salary) {
        RemoteEmployee e = new RemoteEmployee();
        e.setId(id);
        e.setName(name);
        e.setSalary(salary);
        e.setAge(30);
        e.setTitle("Software Engineer");
        e.setEmail(name.toLowerCase().replace(" ", "") + "@company.com");
        return e;
    }

    @Test
    void getAllEmployees_mapsRemoteToDomain() {
        when(employeeApiClient.getAllEmployees())
                .thenReturn(List.of(remote("1", "emp1", 100), remote("2", "emp2", 200)));

        List<Employee> result = service.getAllEmployees();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("emp1");
        assertThat(result.get(1).getSalary()).isEqualTo(200);
    }

    @Test
    void searchEmployeesByName_filtersCaseInsensitive() {
        when(employeeApiClient.getAllEmployees())
                .thenReturn(List.of(remote("1", "emp1", 100), remote("2", "emp2", 200), remote("3", "emp3", 300)));

        List<Employee> result = service.searchEmployeesByName("emp");

        assertThat(result).extracting(Employee::getName).containsExactlyInAnyOrder("emp1", "emp2", "emp3");
    }

    @Test
    void getHighestSalary_returnsMaxOrZero() {
        when(employeeApiClient.getAllEmployees())
                .thenReturn(List.of(remote("1", "emp1", 100), remote("2", "emp2", 200)));
        assertThat(service.getHighestSalary()).isEqualTo(200);

        when(employeeApiClient.getAllEmployees()).thenReturn(new ArrayList<>());
        assertThat(service.getHighestSalary()).isEqualTo(0);
    }

    @Test
    void getTopTenHighestEarningEmployeeNames_sortsAndLimits() {
        List<RemoteEmployee> list = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            list.add(remote(String.valueOf(i), "E" + i, 100 * i));
        }
        when(employeeApiClient.getAllEmployees()).thenReturn(list);

        List<String> names = service.getTopTenHighestEarningEmployeeNames();
        assertThat(names).hasSize(10);
        assertThat(names.get(0)).isEqualTo("E12");
        assertThat(names.get(9)).isEqualTo("E3");
    }

    @Test
    void createEmployee_failureReturnsEmpty() {
        CreateEmployeeRequest req = new CreateEmployeeRequest();
        req.setName("emp1");
        req.setAge(30);
        req.setTitle("Engineer");
        req.setSalary(1);
        when(employeeApiClient.createEmployee(req)).thenReturn(Optional.empty());
        assertThat(service.createEmployee(req)).isEmpty();
    }

    @Test
    void deleteEmployeeById_deleteFalseReturnsEmpty() {
        when(employeeApiClient.getEmployeeById("1")).thenReturn(Optional.of(remote("1", "emp1", 100)));
        when(employeeApiClient.deleteEmployeeByName("emp1")).thenReturn(false);
        assertThat(service.deleteEmployeeById("1")).isEmpty();
    }

    @Test
    void deleteEmployeeById_successReturnsName() {
        when(employeeApiClient.getEmployeeById("1")).thenReturn(Optional.of(remote("1", "emp1", 100)));
        when(employeeApiClient.deleteEmployeeByName("emp1")).thenReturn(true);

        Optional<String> deleted = service.deleteEmployeeById("1");
        assertThat(deleted).contains("emp1");
    }

    @Test
    void deleteEmployeeById_notFoundReturnsEmpty() {
        when(employeeApiClient.getEmployeeById("x")).thenReturn(Optional.empty());
        Optional<String> deleted = service.deleteEmployeeById("x");
        assertThat(deleted).isEmpty();
    }
}
