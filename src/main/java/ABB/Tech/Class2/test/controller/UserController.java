package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.enums.Gender;
import ABB.Tech.Class2.test.request.PassportRequest;
import ABB.Tech.Class2.test.request.UserRequest;
import ABB.Tech.Class2.test.response.PassportResponse;
import ABB.Tech.Class2.test.response.UserResponse;
import ABB.Tech.Class2.test.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "User", description = "Manage users and their passports")
@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Create a user",
            description = "Returns 400 (ERR-1000) if the body is invalid, 409 (ERR-2601) if the email already exists.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@RequestBody @Valid UserRequest userRequest) {
        return userService.create(userRequest);
    }

    @Operation(summary = "Get a user by id",
            description = "Returns 404 (ERR-2600) if the user does not exist.")
    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @Operation(summary = "Get a user by email",
            description = "Returns 404 (ERR-2600) if no user has this email, 400 (ERR-1004) if email is missing.")
    @GetMapping("/by-email")
    public UserResponse getUserByEmail(@RequestParam String email) {
        return userService.getUserByEmail(email);
    }

    @Operation(summary = "List users",
            description = "Returns all users, or only the given gender. Returns 400 (ERR-1003) for an unknown gender value.")
    @GetMapping
    public List<UserResponse> getAllUsers(@RequestParam(required = false) Gender gender) {
        return userService.getAllUsers(gender);
    }

    @Operation(summary = "List users without a passport", description = "Returns users that have no passport.")
    @GetMapping("/without-passport")
    public List<UserResponse> getUsersWithoutPassport() {
        return userService.getUsersWithoutPassport();
    }

    @Operation(summary = "Update a user",
            description = "Returns 404 (ERR-2600) if the user does not exist, 409 (ERR-2602) if the email is used by another user.")
    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id, @RequestBody @Valid UserRequest userRequest) {
        return userService.update(id, userRequest);
    }

    @Operation(summary = "Delete a user",
            description = "Returns 404 (ERR-2600) if the user does not exist.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.delete(id);
    }

    @Operation(summary = "Add a passport to a user",
            description = "Returns 404 (ERR-2600) if the user is missing, 409 (ERR-2603) if the user already has a passport, "
                    + "409 (ERR-2605) if the serial number exists, 400 (ERR-1000) if the body is invalid.")
    @PostMapping("/{id}/passport")
    @ResponseStatus(HttpStatus.CREATED)
    public PassportResponse addPassport(@PathVariable Long id, @RequestBody @Valid PassportRequest request) {
        return userService.addPassportToUser(id, request);
    }

    @Operation(summary = "Get a user's passport",
            description = "Returns 404 (ERR-2600) if the user is missing, 404 (ERR-2604) if the user has no passport.")
    @GetMapping("/{id}/passport")
    public PassportResponse getPassport(@PathVariable Long id) {
        return userService.getPassportByUserId(id);
    }

    @Operation(summary = "Delete a user's passport",
            description = "Returns 404 (ERR-2600) if the user is missing, 404 (ERR-2604) if the user has no passport.")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}/passport")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePassport(@PathVariable Long id) {
        userService.deletePassport(id);
    }
}