package com.ruoyi.system.service.impl;

import java.util.ArrayList;
import java.util.List;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.CustomerMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.domain.Customer;
import com.ruoyi.system.service.ICustomerService;

/**
 * 客户Service业务层处理
 *
 * @author ruoyi
 * @date 2025-09-30
 */
@Service
public class CustomerServiceImpl implements ICustomerService
{
    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private SysUserMapper userMapper;

    /**
     * 查询客户
     *
     * @param id 客户主键
     * @return 客户
     */
    @Override
    public Customer selectCustomerById(Long id)
    {
        return customerMapper.selectCustomerById(id);
    }

    /**
     * 查询客户列表
     *
     * @param customer 客户
     * @return 客户
     */
    @Override
    public List<Customer> selectCustomerList(Customer customer)
    {
        return customerMapper.selectCustomerList(customer);
    }

    /**
     * 新增客户
     *
     * @param customer 客户
     * @return 结果
     */
    @Override
    public int insertCustomer(Customer customer)
    {
        customer.setTags("未拨号");
        customer.setCreateTime(DateUtils.getNowDate());
        return customerMapper.insertCustomer(customer);
    }

    /**
     * 修改客户
     *
     * @param customer 客户
     * @return 结果
     */
    @Override
    public int updateCustomer(Customer customer)
    {
        customer.setUpdateTime(DateUtils.getNowDate());
        return customerMapper.updateCustomer(customer);
    }

    /**
     * 批量删除客户
     *
     * @param ids 需要删除的客户主键
     * @return 结果
     */
    @Override
    public int deleteCustomerByIds(Long[] ids)
    {
        return customerMapper.deleteCustomerByIds(ids);
    }

    /**
     * 删除客户信息
     *
     * @param id 客户主键
     * @return 结果
     */
    @Override
    public int deleteCustomerById(Long id)
    {
        return customerMapper.deleteCustomerById(id);
    }

    /**
     * 根据当前用户应用数据权限
     * 
     * @param customer 客户查询对象
     * @param currentUserId 当前用户ID
     * @return 应用权限后的客户查询对象
     */
    @Override
    public Customer applyDataPermission(Customer customer, Long currentUserId)
    {
        return applyDataPermission(customer, currentUserId, null);
    }

    /**
     * 根据当前用户应用数据权限（支持前端指定userId筛选）
     * 
     * @param customer 客户查询对象
     * @param currentUserId 当前用户ID
     * @param filterUserId 前端传递的userId筛选条件
     * @return 应用权限后的客户查询对象
     */
    @Override
    public Customer applyDataPermission(Customer customer, Long currentUserId, Long filterUserId)
    {
        // 获取当前用户信息
        SysUser currentUser = userMapper.selectUserById(currentUserId);
        if (currentUser == null) {
            return customer;
        }

        // 获取用户角色
        List<SysRole> roles = currentUser.getRoles();
        if (roles == null || roles.isEmpty()) {
            // 没有角色，只能看到自己的客户
            customer.setUserId(currentUserId);
            return customer;
        }

        // 判断用户角色
        boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);
        boolean isMinister = roles.stream().anyMatch(role -> role.getRoleId() == 101L);
        boolean isSalesman = roles.stream().anyMatch(role -> role.getRoleId() == 2L);

        if (isCompanyManager) {
            // 公司管理员：查看所属公司下的所有客户
            // 如果前端指定了userId筛选，则使用userId筛选（前提是该userId在权限范围内）
            if (filterUserId != null) {
                // 验证filterUserId是否在公司范围内
                SysUser filterUser = userMapper.selectUserById(filterUserId);
                if (filterUser != null && currentUserId.equals(filterUser.getCompanyUserId())) {
                    // 在公司范围内，允许筛选
                    customer.setUserId(filterUserId);
                } else {
                    // 不在范围内，按groupUserId筛选
                    customer.setGroupUserId(currentUserId);
                }
            } else {
                // 没有指定userId，按groupUserId筛选所有
                customer.setGroupUserId(currentUserId);
            }
        } 
        else if (isMinister) {
            // 部长：查看自己部门及下属业务员的所有客户
            List<Long> userIds = new ArrayList<>();
            userIds.add(currentUserId); // 加入自己
            
            // 查询所有下属业务员（parentUserId = 当前用户ID）
            SysUser queryUser = new SysUser();
            queryUser.setParentUserId(currentUserId);
            List<SysUser> subordinates = userMapper.selectUserList(queryUser);
            for (SysUser subordinate : subordinates) {
                userIds.add(subordinate.getUserId());
            }
            
            // 如果前端指定了userId筛选
            if (filterUserId != null) {
                // 验证filterUserId是否在自己或下属范围内
                if (userIds.contains(filterUserId)) {
                    // 在范围内，允许筛选
                    customer.setUserId(filterUserId);
                } else {
                    // 不在范围内，使用userIds列表筛选
                    customer.getParams().put("userIds", userIds);
                }
            } else {
                // 没有指定userId，使用userIds列表筛选所有
                customer.getParams().put("userIds", userIds);
            }
        } 
        else if (isSalesman) {
            // 业务员：只能查看自己的客户（userId = 当前用户ID）
            customer.setUserId(currentUserId);
        }
        else {
            // 其他角色，只能看到自己的客户
            customer.setUserId(currentUserId);
        }

        return customer;
    }

    /**
     * 获取当前用户所属的集团用户ID（公司管理员ID）
     * 
     * @param currentUserId 当前用户ID
     * @return 集团用户ID
     */
    @Override
    public Long getGroupUserIdForCurrentUser(Long currentUserId)
    {
        // 获取当前用户信息
        SysUser currentUser = userMapper.selectUserById(currentUserId);
        if (currentUser == null) {
            return null;
        }

        // 获取用户角色
        List<SysRole> roles = currentUser.getRoles();
        if (roles == null || roles.isEmpty()) {
            return null;
        }

        // 判断用户角色
        boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);

        if (isCompanyManager) {
            // 如果当前用户是公司管理员，返回自己的ID
            return currentUserId;
        } else {
            // 如果是部长或业务员，返回其所属的公司管理员ID
            return currentUser.getCompanyUserId();
        }
    }
}
