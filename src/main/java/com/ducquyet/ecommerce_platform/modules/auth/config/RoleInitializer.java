package com.ducquyet.ecommerce_platform.modules.auth.config;

import com.ducquyet.ecommerce_platform.modules.auth.entity.Role;
import com.ducquyet.ecommerce_platform.modules.auth.enumeration.RoleType;
import com.ducquyet.ecommerce_platform.modules.auth.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RoleInitializer implements ApplicationRunner {
    private final RoleRepository roleRepository;

    @Override
    @NullMarked
    @Transactional
    public void run(ApplicationArguments args) {
        for (RoleType roleType : RoleType.values()) {
            if (roleRepository.findByType(roleType).isEmpty()) {
                roleRepository.save(new Role(roleType, roleType.getRoleName() + " role"));
            }
        }
    }
}
