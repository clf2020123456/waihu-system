package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.InstantRequest;

/**
 * 一键拨号/短信请求Service接口
 * 
 * @author ruoyi
 * @date 2025-10-06
 */
public interface IInstantRequestService 
{
    /**
     * 查询一键拨号/短信请求
     * 
     * @param id 一键拨号/短信请求主键
     * @return 一键拨号/短信请求
     */
    public InstantRequest selectInstantRequestById(Long id);

    /**
     * 查询一键拨号/短信请求列表
     * 
     * @param instantRequest 一键拨号/短信请求
     * @return 一键拨号/短信请求集合
     */
    public List<InstantRequest> selectInstantRequestList(InstantRequest instantRequest);

    /**
     * 查询用户的待处理请求列表
     * 
     * @param userId 用户ID
     * @return 待处理请求集合
     */
    public List<InstantRequest> selectPendingRequestsByUserId(Long userId);

    /**
     * 新增一键拨号/短信请求
     * 
     * @param instantRequest 一键拨号/短信请求
     * @return 结果
     */
    public int insertInstantRequest(InstantRequest instantRequest);

    /**
     * 修改一键拨号/短信请求
     * 
     * @param instantRequest 一键拨号/短信请求
     * @return 结果
     */
    public int updateInstantRequest(InstantRequest instantRequest);

    /**
     * 批量删除一键拨号/短信请求
     * 
     * @param ids 需要删除的一键拨号/短信请求主键集合
     * @return 结果
     */
    public int deleteInstantRequestByIds(Long[] ids);

    /**
     * 删除一键拨号/短信请求信息
     * 
     * @param id 一键拨号/短信请求主键
     * @return 结果
     */
    public int deleteInstantRequestById(Long id);
}

