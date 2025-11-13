package com.reliaquest.api.client.dto;

import lombok.Getter;

@Getter
public class DeleteEmployeeRequest {
    private final String name;

    public DeleteEmployeeRequest(String name) {
        this.name = name;
    }
}
