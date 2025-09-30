package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.UserDefinedTag;

/**
 * 用户自定义标签Service接口
 * 
 * @author ruoyi
 */
public interface IUserDefinedTagService
{
    /**
     * 查询用户自定义标签
     * 
     * @param id 用户自定义标签主键
     * @return 用户自定义标签
     */
    public UserDefinedTag selectUserDefinedTagById(Long id);

    /**
     * 查询用户自定义标签列表
     * 
     * @param userDefinedTag 用户自定义标签
     * @return 用户自定义标签集合
     */
    public List<UserDefinedTag> selectUserDefinedTagList(UserDefinedTag userDefinedTag);

    /**
     * 根据用户ID查询自定义标签列表
     * 
     * @param userId 用户ID
     * @return 用户自定义标签集合
     */
    public List<UserDefinedTag> selectUserDefinedTagsByUserId(Long userId);

    /**
     * 新增用户自定义标签
     * 
     * @param userDefinedTag 用户自定义标签
     * @return 结果
     */
    public int insertUserDefinedTag(UserDefinedTag userDefinedTag);

    /**
     * 修改用户自定义标签
     * 
     * @param userDefinedTag 用户自定义标签
     * @return 结果
     */
    public int updateUserDefinedTag(UserDefinedTag userDefinedTag);

    /**
     * 批量删除用户自定义标签
     * 
     * @param ids 需要删除的用户自定义标签主键集合
     * @return 结果
     */
    public int deleteUserDefinedTagByIds(Long[] ids);

    /**
     * 删除用户自定义标签信息
     * 
     * @param id 用户自定义标签主键
     * @return 结果
     */
    public int deleteUserDefinedTagById(Long id);
}