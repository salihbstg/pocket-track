package com.bastug.pocket_track.service;

import com.bastug.pocket_track.dto.user.DepositRequest;
import com.bastug.pocket_track.dto.user.UserResponse;
import com.bastug.pocket_track.entity.User;
import com.bastug.pocket_track.mapper.UserMapper;
import com.bastug.pocket_track.repository.UserRepository;
import com.bastug.pocket_track.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final CurrentUserService currentUserService;

    @Transactional(readOnly = true)
    public UserResponse getMe() {
        return userMapper.toResponse(currentUserService.findCurrentUser());
    }

    @Transactional
    public UserResponse deposit(DepositRequest depositRequest) {
        User user = currentUserService.findCurrentUser();
        user.setBalance(user.getBalance().add(depositRequest.amount()));
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

}
