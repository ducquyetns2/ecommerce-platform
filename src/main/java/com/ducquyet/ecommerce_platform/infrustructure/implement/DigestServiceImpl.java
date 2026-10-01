package com.ducquyet.ecommerce_platform.infrustructure.implement;

import com.ducquyet.ecommerce_platform.common.error.CommonErrorCode;
import com.ducquyet.ecommerce_platform.common.error.exceptions.BusinessException;
import com.ducquyet.ecommerce_platform.infrustructure.DigestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
@RequiredArgsConstructor
public class DigestServiceImpl implements DigestService {
    private static final String ALGORITHM_SHA = "SHA-256";
    private final ObjectMapper objectMapper;

    @Override
    public String hash(Object input) {
        try {
            String json=objectMapper.writeValueAsString(input);
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM_SHA);
            var hash = digest.digest(json.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException(CommonErrorCode.INTERNAL_SERVER_ERROR, ALGORITHM_SHA + " algorithm not found");
        }
    }
}
