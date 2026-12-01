package com.ducquyet.ecommerce_platform.modules.user.controller;

import com.ducquyet.ecommerce_platform.modules.user.service.implement.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AdminUserController {
    private final UserProfileService userService;
}
