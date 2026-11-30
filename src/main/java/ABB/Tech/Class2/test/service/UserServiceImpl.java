package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Passport;
import ABB.Tech.Class2.test.entity.User;
import ABB.Tech.Class2.test.enums.Gender;
import ABB.Tech.Class2.test.mapper.PassportMapper;
import ABB.Tech.Class2.test.mapper.UserMapper;
import ABB.Tech.Class2.test.repository.PassportRepository;
import ABB.Tech.Class2.test.repository.UserRepository;
import ABB.Tech.Class2.test.request.PassportRequest;
import ABB.Tech.Class2.test.request.UserRequest;
import ABB.Tech.Class2.test.response.PassportResponse;
import ABB.Tech.Class2.test.response.UserResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PassportRepository passportRepository;
    private final UserMapper userMapper;
    private final PassportMapper passportMapper;

    @Override
    public UserResponse create(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("User with email " + request.email() + " already exists");
        }
        return userMapper.toResponse(userRepository.save(userMapper.toEntity(request)));
    }

    @Override
    public UserResponse getUserByEmail(String email) {
        User user = userRepository.findByEmailWithPassport(email)
                .orElseThrow(() -> new EntityNotFoundException("User with email " + email + " not found"));
        return userMapper.toResponse(user);
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findByIdWithPassport(id)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + id + " not found"));
        return userMapper.toResponse(user);
    }

    @Override
    public List<UserResponse> getAllUsers(Gender gender) {
        List<User> users = (gender == null)
                ? userRepository.findAllWithPassport()
                : userRepository.findAllByGenderWithPassport(gender);
        return userMapper.toResponseList(users);
    }


    @Override
    public List<UserResponse> getUsersWithoutPassport(){
        return userMapper.toResponseList(userRepository.findAllByPassportIsNull());
    }

    @Override
    public UserResponse update(Long userId, UserRequest request){
        User user = userRepository.findByIdWithPassport(userId)
                .orElseThrow(() -> new IllegalArgumentException("User with id " + userId + " not found"));

        if (userRepository.existsByEmailAndIdNot(request.email(), userId)) {
            throw new IllegalArgumentException(("User with email " + request.email() + " already exists"));
        }

        userMapper.updateEntity(request, user);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public void delete(Long id){
        if(!userRepository.existsById(id)){
            throw new EntityNotFoundException("User with id " + id + " not found");
        }
        userRepository.deleteById(id);
    }

    @Override
    public PassportResponse addPassportToUser(Long userId, PassportRequest request) {
        User user = findUserById(userId);
        if (passportRepository.existsByUserId(userId)) {
            throw new IllegalArgumentException("User with id " + userId + " already has a passport");
        }
        if (passportRepository.existsBySerialNumber(request.serialNumber())) {
            throw new IllegalArgumentException("Passport with serial number " + request.serialNumber() + " already exists");
        }
        Passport passport = passportMapper.toEntity(request);
        passport.setUser(user);
        return passportMapper.toResponse(passportRepository.save(passport));
    }

    @Override
    public PassportResponse getPassportByUserId(Long userId){
        if(!userRepository.existsById(userId)){
            throw new EntityNotFoundException("User with id " + userId + " not found");
        }

        Passport passport = passportRepository.findByUserIdWithUser(userId)
                .orElseThrow(() -> new IllegalArgumentException("User with id " + userId + " does not have a passport"));

        return passportMapper.toResponse(passport);
    }

    @Override
    public void deletePassport(Long userId) {
        User user = userRepository.findByIdWithPassport(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + userId + " does not have a passport"));

        if (user.getPassport() == null) {
            throw new IllegalArgumentException("User with id " + userId + " does not have a passport");
        }

        user.setPassport(null);
        userRepository.save(user);
    }


    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + id + " not found"));
    }
}