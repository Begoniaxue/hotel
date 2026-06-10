package com.hotel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hotel.common.PageQuery;
import com.hotel.common.Result;
import com.hotel.entity.User;
import com.hotel.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @GetMapping("/page")
    public Result<Page<User>> getUserPage(PageQuery pageQuery) {
        return Result.success(userService.getUserPage(pageQuery));
    }

    @GetMapping("/role/{role}")
    public Result<List<User>> getUserByRole(@PathVariable String role) {
        return Result.success(userService.getUserByRole(role));
    }

    @PostMapping
    public Result<Void> addUser(@RequestBody User user) {
        userService.addUser(user);
        return Result.success();
    }

    @PutMapping
    public Result<Void> updateUser(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
}
