package com.reliaquest.api.client;

import com.reliaquest.api.exception.BadRequestException;
import com.reliaquest.api.exception.ClientException;
import com.reliaquest.api.exception.NotFoundException;
import com.reliaquest.api.exception.TooManyRequestsException;
import feign.Request;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import java.time.Clock;

class MockEmployeeFeignErrorDecoder implements ErrorDecoder {

    private final ErrorDecoder defaultDecoder = new Default();
    private final Clock clock = Clock.systemUTC();

    @Override
    public Exception decode(String methodKey, Response response) {
        int status = response.status();
        Request.HttpMethod httpMethod =
                response.request() != null ? response.request().httpMethod() : null;

        if (status == 400) {
            return new BadRequestException("Bad request");
        }
        if (status == 404) {
            return new NotFoundException("Not found");
        }
        if (status == 429) {
            return new TooManyRequestsException("Too Many Requests");
        }
        if (status >= 500 && status < 600) {
            return new RetryableException(status, "Server error", httpMethod, null, clock.millis(), response.request());
        }
        if (status >= 400 && status < 500) {
            return new ClientException("Client error: " + status);
        }
        return defaultDecoder.decode(methodKey, response);
    }
}
