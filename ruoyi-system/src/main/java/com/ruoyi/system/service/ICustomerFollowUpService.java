package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.CustomerFollowUp;

/**
 * 客户跟进Service接口
 * 
 * @author ruoyi
 * @date 2025-09-30
 */
public interface ICustomerFollowUpService 
{
    /**
     * 查询客户跟进
     * 
     * @param id 客户跟进主键
     * @return 客户跟进
     */
    public CustomerFollowUp selectCustomerFollowUpById(Long id);

    /**
     * 查询客户跟进列表
     * 
     * @param customerFollowUp 客户跟进
     * @return 客户跟进集合
     */
    public List<CustomerFollowUp> selectCustomerFollowUpList(CustomerFollowUp customerFollowUp);

    /**
     * 新增客户跟进
     * 
     * @param customerFollowUp 客户跟进
     * @return 结果
     */
    public int insertCustomerFollowUp(CustomerFollowUp customerFollowUp);

    /**
     * 修改客户跟进
     * 
     * @param customerFollowUp 客户跟进
     * @return 结果
     */
    public int updateCustomerFollowUp(CustomerFollowUp customerFollowUp);

    /**
     * 批量删除客户跟进
     * 
     * @param ids 需要删除的客户跟进主键集合
     * @return 结果
     */
    public int deleteCustomerFollowUpByIds(Long[] ids);

    /**
     * 删除客户跟进信息
     * 
     * @param id 客户跟进主键
     * @return 结果
     */
    public int deleteCustomerFollowUpById(Long id);
}
