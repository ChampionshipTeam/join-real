package ru.championship.joinreal.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.championship.joinreal.user.dto.UserDTO;
import ru.championship.joinreal.user.dto.UserRequest;
import ru.championship.joinreal.user.entity.User;
import ru.championship.joinreal.user.mapper.UserMapper;
import ru.championship.joinreal.user.repository.UserRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserDTO createUser(UserRequest userRequest) {
        User user = userMapper.toEntity(userRequest);
        User savedUser = userRepository.save(user);
        return userMapper.toDTO(savedUser);
    }

    public Optional<UserDTO> getUser(Long id) {
        return getUser(id, true);
    }

    public Optional<UserDTO> getUser(Long id, boolean fullProfile) {
        return userRepository.findById(id)
                .map(user -> userMapper.toDTO(user, fullProfile));
    }

    @Transactional
    public Optional<UserDTO> updateUser(Long id, UserRequest userRequest) {
        return userRepository.findById(id)
                .map(user -> {
                    userMapper.updateEntity(user, userRequest);
                    return userRepository.save(user);
                })
                .map(userMapper::toDTO);
    }

    @Transactional
    public Optional<UserDTO> patchUser(Long id, UserRequest userRequest) {
        return userRepository.findById(id)
                .map(user -> {
                    userMapper.patchEntity(user, userRequest);
                    return userRepository.save(user);
                })
                .map(userMapper::toDTO);
    }
}
