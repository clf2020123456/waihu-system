package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.CustomerFollowUpMapper;
import com.ruoyi.system.domain.CustomerFollowUp;
import com.ruoyi.system.service.ICustomerFollowUpService;

/**
 * 客户跟进Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
@Service
public class CustomerFollowUpServiceImpl implements ICustomerFollowUpService 
{
    @Autowired
    private CustomerFollowUpMapper customerFollowUpMapper;

    /**
     * 查询客户跟进
     * 
     * @param id 客户跟进主键
     * @return 客户跟进
     */
    @Override
    public CustomerFollowUp selectCustomerFollowUpById(Long id)
    {
        return customerFollowUpMapper.selectCustomerFollowUpById(id);
    }

    /**
     * 查询客户跟进列表
     * 
     * @param customerFollowUp 客户跟进
     * @return 客户跟进
     */
    @Override
    public List<CustomerFollowUp> selectCustomerFollowUpList(CustomerFollowUp customerFollowUp)
    {
        return customerFollowUpMapper.selectCustomerFollowUpList(customerFollowUp);
    }

    /**
     * 新增客户跟进
     * 
     * @param customerFollowUp 客户跟进
     * @return 结果
     */
    @Override
    public int insertCustomerFollowUp(CustomerFollowUp customerFollowUp)
    {
        customerFollowUp.setCreateTime(DateUtils.getNowDate());
        return customerFollowUpMapper.insertCustomerFollowUp(customerFollowUp);
    }

    /**
     * 修改客户跟进
     * 
     * @param customerFollowUp 客户跟进
     * @return 结果
     */
    @Override
    public int updateCustomerFollowUp(CustomerFollowUp customerFollowUp)
    {
        customerFollowUp.setUpdateTime(DateUtils.getNowDate());
        return customerFollowUpMapper.updateCustomerFollowUp(customerFollowUp);
    }

    /**
     * 批量删除客户跟进
     * 
     * @param ids 需要删除的客户跟进主键
     * @return 结果
     */
    @Override
    public int deleteCustomerFollowUpByIds(Long[] ids)
    {
        return customerFollowUpMapper.deleteCustomerFollowUpByIds(ids);
    }

    /**
     * 删除客户跟进信息
     * 
     * @param id 客户跟进主键
     * @return 结果
     */
    @Override
    public int deleteCustomerFollowUpById(Long id)
    {
        return customerFollowUpMapper.deleteCustomerFollowUpById(id);
    }
}
