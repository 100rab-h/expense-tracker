package com.saurabh.expense_tracker.service;

import com.saurabh.expense_tracker.dto.UserDto;

public interface UserService {

    UserDto login(String username, String password);

    UserDto createUser(UserDto userDto);

}
