package com.ducquyet.ecommerce_platform.modules.auth.config;

import com.ducquyet.ecommerce_platform.modules.auth.repository.RoleRepository;
import com.ducquyet.ecommerce_platform.modules.auth.service.implement.RoleService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RoleInitializer implements ApplicationRunner {
    private final RoleService roleService;

    @Override
    @NullMarked
    @Transactional
    public void run(ApplicationArguments args) {
        roleService.seedRoleCatalog();
        roleService.seedPermissionCatalog();
    }
}
