package com.saurabh.expense_tracker.serviceImpl;

import com.saurabh.expense_tracker.dao.UserDao;
import com.saurabh.expense_tracker.dto.UserDto;
import com.saurabh.expense_tracker.entity.User;
import com.saurabh.expense_tracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDto login(String username, String password) {
        Optional<User> userOpt = userDao.findByUsernameAndActiveFlag(username, 1);

        if (userOpt.isPresent() && passwordEncoder.matches(password, userOpt.get().getPassword())) {
            User user = userOpt.get();
            UserDto dto = new UserDto();
            dto.setUsername(user.getUsername());
            dto.setEmail(user.getEmail());
            dto.setFullName(user.getFullName());
            return dto;
        }
        return null;
    }

    @Override
    public UserDto createUser(UserDto userDto) {
        if (userDao.findByUsername(userDto.getUsername()).isPresent() ||
            userDao.findByEmail(userDto.getEmail()).isPresent()) {
            throw new RuntimeException("User already exists");
        }
        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setEmail(userDto.getEmail());
        user.setFullName(userDto.getFullName());
        userDao.save(user);
        return userDto;
    }
}
