package com.reliaquest.api.mapper;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.RemoteEmployee;

public final class EmployeeMapper {

    private EmployeeMapper() {}

    public static Employee toEmployee(RemoteEmployee remote) {
        if (remote == null) {
            return null;
        }
        return Employee.builder()
                .id(remote.getId())
                .name(remote.getName())
                .salary(remote.getSalary())
                .age(remote.getAge())
                .title(remote.getTitle())
                .email(remote.getEmail())
                .build();
    }
}
