package com.xvip.pcenter.intf;

import com.xvip.pcenter.intf.entity.User;

public interface UserService {

    User loadById(int id);

    User loadByUserName(String userName);

    int insert(User user);

    int update(User user);

}
