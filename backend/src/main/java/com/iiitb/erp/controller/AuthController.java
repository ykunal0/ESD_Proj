package com.iiitb.erp.controller;

import com.iiitb.erp.dto.MeDto;
import com.iiitb.erp.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AuthController {
    private final CurrentUserService currentUserService;

    /** Who am I? The frontend calls this on load to pick the page by role. */
    @GetMapping("/me")
    public MeDto me() {
        return currentUserService.me();
    }
}
