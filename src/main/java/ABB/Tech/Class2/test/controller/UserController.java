package ABB.Tech.Class2.test.controller;

import ABB.Tech.Class2.test.enums.Gender;
import ABB.Tech.Class2.test.request.PassportRequest;
import ABB.Tech.Class2.test.request.UserRequest;
import ABB.Tech.Class2.test.response.PassportResponse;
import ABB.Tech.Class2.test.response.UserResponse;
import ABB.Tech.Class2.test.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@RequestBody @Valid UserRequest userRequest) {
        return userService.create(userRequest);
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @GetMapping("/by-email")
    public UserResponse getUserByEmail(@RequestParam String email) {
        return userService.getUserByEmail(email);
    }

    @GetMapping
    public List<UserResponse> getAllUsers(@RequestParam(required = false) Gender gender) {
        return userService.getAllUsers(gender);
    }

    @GetMapping("/without-passport")
    public List<UserResponse> getUsersWithoutPassport() {
        return userService.getUsersWithoutPassport();
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable Long id, @RequestBody @Valid UserRequest userRequest) {
        return userService.update(id, userRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Long id) {
        userService.delete(id);
    }

    @PostMapping("/{id}/passport")
    @ResponseStatus(HttpStatus.CREATED)
    public PassportResponse addPassport(@PathVariable Long id, @RequestBody @Valid PassportRequest request) {
        return userService.addPassportToUser(id, request);
    }

    @GetMapping("/{id}/passport")
    public PassportResponse getPassport(@PathVariable Long id) {
        return userService.getPassportByUserId(id);
    }

    @DeleteMapping("/{id}/passport")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePassport(@PathVariable Long id) {
        userService.deletePassport(id);
    }
}