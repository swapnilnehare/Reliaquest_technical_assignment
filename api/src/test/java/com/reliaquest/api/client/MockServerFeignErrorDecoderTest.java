package com.reliaquest.api.client;

import static org.assertj.core.api.Assertions.assertThat;

import com.reliaquest.api.exception.BadRequestException;
import com.reliaquest.api.exception.ClientException;
import com.reliaquest.api.exception.NotFoundException;
import com.reliaquest.api.exception.TooManyRequestsException;
import feign.Request;
import feign.RequestTemplate;
import feign.Response;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class MockServerFeignErrorDecoderTest {

    private final MockEmployeeFeignErrorDecoder decoder = new MockEmployeeFeignErrorDecoder();

    private Response response(int status) {
        Request request = Request.create(
                Request.HttpMethod.GET, "http://localhost/any", Collections.emptyMap(), null, new RequestTemplate());
        return Response.builder()
                .request(request)
                .status(status)
                .reason("test")
                .headers(Collections.emptyMap())
                .build();
    }

    @Test
    void maps400_toBadRequest() {
        Exception ex = decoder.decode("k", response(400));
        assertThat(ex).isInstanceOf(BadRequestException.class);
    }

    @Test
    void maps404_toNotFound() {
        Exception ex = decoder.decode("k", response(404));
        assertThat(ex).isInstanceOf(NotFoundException.class);
    }

    @Test
    void maps429_toTooManyRequests() {
        Exception ex = decoder.decode("k", response(429));
        assertThat(ex).isInstanceOf(TooManyRequestsException.class);
    }

    @Test
    void maps5xx_toRetryable() {
        Exception ex = decoder.decode("k", response(503));
        assertThat(ex).hasMessageContaining("Server error");
    }

    @Test
    void mapsOther4xx_toClientException() {
        Exception ex = decoder.decode("k", response(418));
        assertThat(ex).isInstanceOf(ClientException.class);
    }
}
