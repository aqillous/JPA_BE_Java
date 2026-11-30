package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.enums.Gender;
import ABB.Tech.Class2.test.request.PassportRequest;
import ABB.Tech.Class2.test.request.UserRequest;
import ABB.Tech.Class2.test.response.PassportResponse;
import ABB.Tech.Class2.test.response.UserResponse;

import java.util.List;

public interface UserService {
        UserResponse create(UserRequest userRequest);
        UserResponse getUserByEmail(String email);
        UserResponse getUserById(Long id);
        List<UserResponse> getAllUsers(Gender gender);
        PassportResponse addPassportToUser(Long userId, PassportRequest passportRequest);
        List<UserResponse> getUsersWithoutPassport();
        UserResponse update(Long userId, UserRequest request);
        void delete(Long id);
        PassportResponse getPassportByUserId(Long userId);
        void deletePassport(Long userId);

}
