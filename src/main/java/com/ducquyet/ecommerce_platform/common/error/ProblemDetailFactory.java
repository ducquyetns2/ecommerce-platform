package com.ducquyet.ecommerce_platform.common.error;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.List;

@Component
public class ProblemDetailFactory {
    public ProblemDetail create(ErrorCode errorCode, String detail, String path) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(errorCode.getStatus(), detail);
        problemDetail.setTitle(errorCode.getTitle());
        problemDetail.setProperty("code", errorCode.getCode());
        problemDetail.setInstance(URI.create(path));
        return problemDetail;
    }

    public ProblemDetail create(ErrorCode errorCode, String detail, String path, List<String> errors) {
        ProblemDetail problemDetail = this.create(errorCode, detail, path);
        problemDetail.setProperty("errors", errors);
        return problemDetail;
    }
}
