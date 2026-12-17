package com.reservas.eventspace.controller;

import com.reservas.eventspace.business.BusinessLogin;
import com.reservas.eventspace.dto.request.RequestLogin;
import com.reservas.eventspace.dto.response.ResponseLogin;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class LoginController {
    private final BusinessLogin business;

    public LoginController(BusinessLogin business) {
        this.business = business;
    }

    @PostMapping("/usuario/login")
    public ResponseLogin ingresar(@Valid @RequestBody RequestLogin request) {
        return business.ingresar(request);
    }
}