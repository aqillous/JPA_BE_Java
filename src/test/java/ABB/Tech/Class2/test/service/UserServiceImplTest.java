package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Passport;
import ABB.Tech.Class2.test.entity.User;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.enums.Gender;
import ABB.Tech.Class2.test.exception.AlreadyExistsException;
import ABB.Tech.Class2.test.exception.NotFoundException;
import ABB.Tech.Class2.test.mapper.PassportMapper;
import ABB.Tech.Class2.test.mapper.UserMapper;
import ABB.Tech.Class2.test.repository.PassportRepository;
import ABB.Tech.Class2.test.repository.UserRepository;
import ABB.Tech.Class2.test.request.PassportRequest;
import ABB.Tech.Class2.test.request.UserRequest;
import ABB.Tech.Class2.test.response.PassportResponse;
import ABB.Tech.Class2.test.response.UserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock UserRepository userRepository;
    @Mock PassportRepository passportRepository;
    @Mock UserMapper userMapper;
    @Mock PassportMapper passportMapper;
    @InjectMocks UserServiceImpl service;

    private final UserRequest request = new UserRequest("Aqil", "Safarli", "aqil@x.az", Gender.MALE);
    private final PassportRequest passportRequest =
            new PassportRequest("AZ1234567", LocalDate.of(2020, 1, 1), "Azerbaijan");

    private User user(Long id) {
        return User.builder().id(id).name("Aqil").surname("Safarli").email("aqil@x.az").gender(Gender.MALE).build();
    }

    @Test
    void create_newEmail_saves() {
        User u = user(null);
        UserResponse response = mock(UserResponse.class);
        when(userRepository.existsByEmail("aqil@x.az")).thenReturn(false);
        when(userMapper.toEntity(request)).thenReturn(u);
        when(userRepository.save(u)).thenReturn(u);
        when(userMapper.toResponse(u)).thenReturn(response);

        assertThat(service.create(request)).isSameAs(response);
    }

    @Test
    void create_duplicateEmail_throws() {
        when(userRepository.existsByEmail("aqil@x.az")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.USER_EMAIL_EXISTS);
        verify(userRepository, never()).save(any());
    }

    @Test
    void getUserByEmail_found() {
        User u = user(1L);
        UserResponse response = mock(UserResponse.class);
        when(userRepository.findByEmailWithPassport("aqil@x.az")).thenReturn(Optional.of(u));
        when(userMapper.toResponse(u)).thenReturn(response);

        assertThat(service.getUserByEmail("aqil@x.az")).isSameAs(response);
    }

    @Test
    void getUserByEmail_missing_throwsNotFound() {
        when(userRepository.findByEmailWithPassport("x@x.az")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUserByEmail("x@x.az"))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.USER_NOT_FOUND);
    }

    @Test
    void getUserById_found() {
        User u = user(1L);
        UserResponse response = mock(UserResponse.class);
        when(userRepository.findByIdWithPassport(1L)).thenReturn(Optional.of(u));
        when(userMapper.toResponse(u)).thenReturn(response);

        assertThat(service.getUserById(1L)).isSameAs(response);
    }

    @Test
    void getUserById_missing_throwsNotFound() {
        when(userRepository.findByIdWithPassport(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getUserById(1L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllUsers_nullGender_returnsAll() {
        List<User> users = List.of(user(1L));
        List<UserResponse> responses = List.of(mock(UserResponse.class));
        when(userRepository.findAllWithPassport()).thenReturn(users);
        when(userMapper.toResponseList(users)).thenReturn(responses);

        assertThat(service.getAllUsers(null)).isSameAs(responses);
        verify(userRepository, never()).findAllByGenderWithPassport(any());
    }

    @Test
    void getAllUsers_withGender_filters() {
        List<User> users = List.of(user(1L));
        List<UserResponse> responses = List.of(mock(UserResponse.class));
        when(userRepository.findAllByGenderWithPassport(Gender.MALE)).thenReturn(users);
        when(userMapper.toResponseList(users)).thenReturn(responses);

        assertThat(service.getAllUsers(Gender.MALE)).isSameAs(responses);
        verify(userRepository, never()).findAllWithPassport();
    }

    @Test
    void getUsersWithoutPassport_usesNullPassportQuery() {
        List<User> users = List.of(user(1L));
        List<UserResponse> responses = List.of(mock(UserResponse.class));
        when(userRepository.findAllByPassportIsNull()).thenReturn(users);
        when(userMapper.toResponseList(users)).thenReturn(responses);

        assertThat(service.getUsersWithoutPassport()).isSameAs(responses);
    }

    @Test
    void update_valid_updatesAndSaves() {
        User u = user(1L);
        UserResponse response = mock(UserResponse.class);
        when(userRepository.findByIdWithPassport(1L)).thenReturn(Optional.of(u));
        when(userRepository.existsByEmailAndIdNot("aqil@x.az", 1L)).thenReturn(false);
        when(userRepository.save(u)).thenReturn(u);
        when(userMapper.toResponse(u)).thenReturn(response);

        assertThat(service.update(1L, request)).isSameAs(response);
        verify(userMapper).updateEntity(request, u);
    }

    @Test
    void update_missing_throwsNotFound() {
        when(userRepository.findByIdWithPassport(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(1L, request)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void update_emailUsedByOther_throwsAlreadyExists() {
        when(userRepository.findByIdWithPassport(1L)).thenReturn(Optional.of(user(1L)));
        when(userRepository.existsByEmailAndIdNot("aqil@x.az", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, request)).isInstanceOf(AlreadyExistsException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void delete_existing_deletes() {
        when(userRepository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(userRepository).deleteById(1L);
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(1L)).isInstanceOf(NotFoundException.class);
    }

    // ---------- passport ----------

    @Test
    void addPassportToUser_valid_linksUserAndSaves() {
        User u = user(1L);
        Passport p = new Passport();
        PassportResponse response = mock(PassportResponse.class);
        when(userRepository.findById(1L)).thenReturn(Optional.of(u));
        when(passportRepository.existsByUserId(1L)).thenReturn(false);
        when(passportRepository.existsBySerialNumber("AZ1234567")).thenReturn(false);
        when(passportMapper.toEntity(passportRequest)).thenReturn(p);
        when(passportRepository.save(p)).thenReturn(p);
        when(passportMapper.toResponse(p)).thenReturn(response);

        assertThat(service.addPassportToUser(1L, passportRequest)).isSameAs(response);
        assertThat(p.getUser()).isSameAs(u);
    }

    @Test
    void addPassportToUser_missingUser_throwsNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addPassportToUser(1L, passportRequest))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.USER_NOT_FOUND);
    }

    @Test
    void addPassportToUser_userAlreadyHasPassport_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(passportRepository.existsByUserId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.addPassportToUser(1L, passportRequest))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.USER_PASSPORT_EXISTS);
        verify(passportRepository, never()).save(any());
    }

    @Test
    void addPassportToUser_serialTaken_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user(1L)));
        when(passportRepository.existsByUserId(1L)).thenReturn(false);
        when(passportRepository.existsBySerialNumber("AZ1234567")).thenReturn(true);

        assertThatThrownBy(() -> service.addPassportToUser(1L, passportRequest))
                .isInstanceOf(AlreadyExistsException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.PASSPORT_SERIAL_EXISTS);
    }

    @Test
    void getPassportByUserId_found() {
        Passport p = new Passport();
        PassportResponse response = mock(PassportResponse.class);
        when(userRepository.existsById(1L)).thenReturn(true);
        when(passportRepository.findByUserIdWithUser(1L)).thenReturn(Optional.of(p));
        when(passportMapper.toResponse(p)).thenReturn(response);

        assertThat(service.getPassportByUserId(1L)).isSameAs(response);
    }

    @Test
    void getPassportByUserId_missingUser_throwsUserNotFound() {
        when(userRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> service.getPassportByUserId(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.USER_NOT_FOUND);
    }

    @Test
    void getPassportByUserId_noPassport_throwsPassportNotFound() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(passportRepository.findByUserIdWithUser(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getPassportByUserId(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.PASSPORT_NOT_FOUND);
    }

    @Test
    void deletePassport_existing_clearsAndSavesUser() {
        User u = user(1L);
        u.setPassport(new Passport());
        when(userRepository.findByIdWithPassport(1L)).thenReturn(Optional.of(u));

        service.deletePassport(1L);

        assertThat(u.getPassport()).isNull();
        verify(userRepository).save(u);
    }

    @Test
    void deletePassport_missingUser_throwsUserNotFound() {
        when(userRepository.findByIdWithPassport(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deletePassport(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.USER_NOT_FOUND);
    }

    @Test
    void deletePassport_userWithoutPassport_throwsPassportNotFound() {
        when(userRepository.findByIdWithPassport(1L)).thenReturn(Optional.of(user(1L)));

        assertThatThrownBy(() -> service.deletePassport(1L))
                .isInstanceOf(NotFoundException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.PASSPORT_NOT_FOUND);
        verify(userRepository, never()).save(any());
    }
}