package com.ducquyet.ecommerce_platform.modules.user.service.implement;

import com.ducquyet.ecommerce_platform.modules.user.repository.AddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddressService {
    private final AddressRepository addressRepository;
}
