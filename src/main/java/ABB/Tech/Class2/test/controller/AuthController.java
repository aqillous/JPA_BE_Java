package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.request.RegisterRequest;
import ABB.Tech.Class2.test.response.AccountResponse;
import ABB.Tech.Class2.test.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Auth", description = "Manage authentication and registration")
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Register a new user",
            description = "Returns 400 (ERR-1000) if the body is invalid, " +
                    "409 (ERR-2712) if the username and 409 (ERR-2713) email already exists.")
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountResponse registerUser(@RequestBody @Valid RegisterRequest request) {
        return authService.register(request);
    }

}
