package com.xvip.pcenter.service;

import com.xvip.pcenter.intf.UserService;
import com.xvip.pcenter.intf.entity.User;
import com.xvip.pcenter.intf.mapper.UserMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class UserServiceImpl implements UserService {

   @Resource
   private UserMapper userMapper;

    @Override
    public User loadById(int id) {
        return userMapper.loadById(id);
    }

    @Override
    public User loadByUserName(String userName) {
        return userMapper.loadByUserName(userName);
    }

    @Override
    public int insert(User user) {
        return 0;
    }

    @Override
    public int update(User user) {
        return 0;
    }
}
