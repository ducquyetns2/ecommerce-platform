package com.ducquyet.ecommerce_platform.modules.user.controller;

import com.ducquyet.ecommerce_platform.modules.user.service.implement.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserProfileController {
    private final UserProfileService userService;

}
