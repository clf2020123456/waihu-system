package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.UserDefinedTagMapper;
import com.ruoyi.system.domain.UserDefinedTag;
import com.ruoyi.system.service.IUserDefinedTagService;

/**
 * 用户自定义标签Service业务层处理
 *
 * @author ruoyi
 */
@Service
public class UserDefinedTagServiceImpl implements IUserDefinedTagService
{
    @Autowired
    private UserDefinedTagMapper userDefinedTagMapper;

    /**
     * 查询用户自定义标签
     *
     * @param id 用户自定义标签主键
     * @return 用户自定义标签
     */
    @Override
    public UserDefinedTag selectUserDefinedTagById(Long id)
    {
        return userDefinedTagMapper.selectUserDefinedTagById(id);
    }

    /**
     * 查询用户自定义标签列表
     *
     * @param userDefinedTag 用户自定义标签
     * @return 用户自定义标签集合
     */
    @Override
    public List<UserDefinedTag> selectUserDefinedTagList(UserDefinedTag userDefinedTag)
    {
        return userDefinedTagMapper.selectUserDefinedTagList(userDefinedTag);
    }

    /**
     * 根据用户ID查询自定义标签列表
     *
     * @param userId 用户ID
     * @return 用户自定义标签集合
     */
    @Override
    public List<UserDefinedTag> selectUserDefinedTagsByUserId(Long userId)
    {
        return userDefinedTagMapper.selectUserDefinedTagsByUserId(userId);
    }

    /**
     * 新增用户自定义标签
     *
     * @param userDefinedTag 用户自定义标签
     * @return 结果
     */
    @Override
    public int insertUserDefinedTag(UserDefinedTag userDefinedTag)
    {
        return userDefinedTagMapper.insertUserDefinedTag(userDefinedTag);
    }

    /**
     * 修改用户自定义标签
     *
     * @param userDefinedTag 用户自定义标签
     * @return 结果
     */
    @Override
    public int updateUserDefinedTag(UserDefinedTag userDefinedTag)
    {
        return userDefinedTagMapper.updateUserDefinedTag(userDefinedTag);
    }

    /**
     * 批量删除用户自定义标签
     *
     * @param ids 需要删除的用户自定义标签主键集合
     * @return 结果
     */
    @Override
    public int deleteUserDefinedTagByIds(Long[] ids)
    {
        return userDefinedTagMapper.deleteUserDefinedTagByIds(ids);
    }

    /**
     * 删除用户自定义标签信息
     *
     * @param id 用户自定义标签主键
     * @return 结果
     */
    @Override
    public int deleteUserDefinedTagById(Long id)
    {
        return userDefinedTagMapper.deleteUserDefinedTagById(id);
    }
}
