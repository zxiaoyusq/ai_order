package com.aiplatform.user;

import com.aiplatform.common.BizException;
import com.aiplatform.common.ErrorCode;
import com.aiplatform.user.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;

    public User findByUsername(String username) {
        return userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    public User getRequired(Long id) {
        User u = userMapper.selectById(id);
        if (u == null) throw new BizException(ErrorCode.NOT_FOUND, "用户不存在");
        return u;
    }

    public User getOrNull(Long id) {
        return userMapper.selectById(id);
    }

    public void save(User u) {
        userMapper.insert(u);
    }

    public void update(User u) {
        userMapper.updateById(u);
    }
}
