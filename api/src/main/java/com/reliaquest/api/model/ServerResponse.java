package com.reliaquest.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServerResponse<T> {

    @JsonProperty("data")
    private T data;

    @JsonProperty("status")
    private String status;

    @JsonProperty("error")
    private String error;
}
