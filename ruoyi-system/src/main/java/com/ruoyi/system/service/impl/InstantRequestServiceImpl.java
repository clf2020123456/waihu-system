package com.ruoyi.system.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.mapper.InstantRequestMapper;
import com.ruoyi.system.domain.InstantRequest;
import com.ruoyi.system.service.IInstantRequestService;

/**
 * 一键拨号/短信请求Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-06
 */
@Service
public class InstantRequestServiceImpl implements IInstantRequestService 
{
    @Autowired
    private InstantRequestMapper instantRequestMapper;

    /**
     * 查询一键拨号/短信请求
     * 
     * @param id 一键拨号/短信请求主键
     * @return 一键拨号/短信请求
     */
    @Override
    public InstantRequest selectInstantRequestById(Long id)
    {
        return instantRequestMapper.selectInstantRequestById(id);
    }

    /**
     * 查询一键拨号/短信请求列表
     * 
     * @param instantRequest 一键拨号/短信请求
     * @return 一键拨号/短信请求
     */
    @Override
    public List<InstantRequest> selectInstantRequestList(InstantRequest instantRequest)
    {
        return instantRequestMapper.selectInstantRequestList(instantRequest);
    }

    /**
     * 查询用户的待处理请求列表
     * 
     * @param userId 用户ID
     * @return 待处理请求集合
     */
    @Override
    public List<InstantRequest> selectPendingRequestsByUserId(Long userId)
    {
        return instantRequestMapper.selectPendingRequestsByUserId(userId);
    }

    /**
     * 新增一键拨号/短信请求
     * 
     * @param instantRequest 一键拨号/短信请求
     * @return 结果
     */
    @Override
    public int insertInstantRequest(InstantRequest instantRequest)
    {
        instantRequest.setCreateTime(DateUtils.getNowDate());
        return instantRequestMapper.insertInstantRequest(instantRequest);
    }

    /**
     * 修改一键拨号/短信请求
     * 
     * @param instantRequest 一键拨号/短信请求
     * @return 结果
     */
    @Override
    public int updateInstantRequest(InstantRequest instantRequest)
    {
        instantRequest.setUpdateTime(DateUtils.getNowDate());
        return instantRequestMapper.updateInstantRequest(instantRequest);
    }

    /**
     * 批量删除一键拨号/短信请求
     * 
     * @param ids 需要删除的一键拨号/短信请求主键
     * @return 结果
     */
    @Override
    public int deleteInstantRequestByIds(Long[] ids)
    {
        return instantRequestMapper.deleteInstantRequestByIds(ids);
    }

    /**
     * 删除一键拨号/短信请求信息
     * 
     * @param id 一键拨号/短信请求主键
     * @return 结果
     */
    @Override
    public int deleteInstantRequestById(Long id)
    {
        return instantRequestMapper.deleteInstantRequestById(id);
    }
}

