package com.hotel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.dto.LoginDTO;
import com.hotel.dto.LoginVO;
import com.hotel.entity.User;

import java.util.List;

public interface UserService {
    LoginVO login(LoginDTO loginDTO);
    User getUserById(Long id);
    Page<User> getUserPage(PageQuery pageQuery);
    List<User> getUserByRole(String role);
    void addUser(User user);
    void updateUser(User user);
    void deleteUser(Long id);
}
