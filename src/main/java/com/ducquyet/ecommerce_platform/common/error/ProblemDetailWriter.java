package com.ducquyet.ecommerce_platform.common.error;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class ProblemDetailWriter {
    private final ProblemDetailFactory problemDetailFactory;
    private final ObjectMapper objectMapper;
    public void write(HttpServletRequest request, HttpServletResponse response, ErrorCode errorCode,String detail) throws IOException {
        var problemDetail=problemDetailFactory.create(errorCode,detail, request.getRequestURI());
        response.setStatus(errorCode.getStatus().value());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(),problemDetail);
    }
    public void write(HttpServletResponse response,ProblemDetail problemDetail) throws IOException {
        response.setStatus(problemDetail.getStatus());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(),problemDetail);
    }
}
