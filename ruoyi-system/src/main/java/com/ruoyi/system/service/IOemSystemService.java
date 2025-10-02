package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.OemSystem;

/**
 * OEM贴牌系统Service接口
 * 
 * @author ruoyi
 * @date 2025-10-02
 */
public interface IOemSystemService 
{
    /**
     * 查询OEM贴牌系统
     * 
     * @param id OEM贴牌系统主键
     * @return OEM贴牌系统
     */
    public OemSystem selectOemSystemById(Long id);

    /**
     * 根据系统名称查询OEM贴牌系统
     * 
     * @param systemName 系统名称
     * @return OEM贴牌系统
     */
    public OemSystem selectOemSystemByName(String systemName);

    /**
     * 查询OEM贴牌系统列表
     * 
     * @param oemSystem OEM贴牌系统
     * @return OEM贴牌系统集合
     */
    public List<OemSystem> selectOemSystemList(OemSystem oemSystem);

    /**
     * 新增OEM贴牌系统
     * 
     * @param oemSystem OEM贴牌系统
     * @return 结果
     */
    public int insertOemSystem(OemSystem oemSystem);

    /**
     * 修改OEM贴牌系统
     * 
     * @param oemSystem OEM贴牌系统
     * @return 结果
     */
    public int updateOemSystem(OemSystem oemSystem);

    /**
     * 批量删除OEM贴牌系统
     * 
     * @param ids 需要删除的OEM贴牌系统主键集合
     * @return 结果
     */
    public int deleteOemSystemByIds(Long[] ids);

    /**
     * 删除OEM贴牌系统信息
     * 
     * @param id OEM贴牌系统主键
     * @return 结果
     */
    public int deleteOemSystemById(Long id);

    /**
     * 验证OEM系统是否可用（通过HTTP请求）
     * 
     * @param systemName 系统名称
     * @return 结果 true=可用 false=不可用
     */
    public boolean validateOemSystem(String systemName);

    /**
     * 直接验证OEM系统是否可用（查询数据库，供接口调用）
     * 
     * @param systemName 系统名称
     * @return 结果 true=可用 false=不可用
     */
    public boolean validateOemSystemDirect(String systemName);
}

