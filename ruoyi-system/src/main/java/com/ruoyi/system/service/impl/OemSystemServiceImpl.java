package com.ruoyi.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.system.mapper.OemSystemMapper;
import com.ruoyi.system.domain.OemSystem;
import com.ruoyi.system.service.IOemSystemService;

/**
 * OEM贴牌系统Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-02
 */
@Service
public class OemSystemServiceImpl implements IOemSystemService 
{
    @Autowired
    private OemSystemMapper oemSystemMapper;

    @Autowired
    private RestTemplate restTemplate;

    @Value("${oem.validate.url:http://localhost:8080}")
    private String oemValidateUrl;

    /**
     * 查询OEM贴牌系统
     * 
     * @param id OEM贴牌系统主键
     * @return OEM贴牌系统
     */
    @Override
    public OemSystem selectOemSystemById(Long id)
    {
        return oemSystemMapper.selectOemSystemById(id);
    }

    /**
     * 根据系统名称查询OEM贴牌系统
     * 
     * @param systemName 系统名称
     * @return OEM贴牌系统
     */
    @Override
    public OemSystem selectOemSystemByName(String systemName)
    {
        return oemSystemMapper.selectOemSystemByName(systemName);
    }

    /**
     * 查询OEM贴牌系统列表
     * 
     * @param oemSystem OEM贴牌系统
     * @return OEM贴牌系统
     */
    @Override
    public List<OemSystem> selectOemSystemList(OemSystem oemSystem)
    {
        return oemSystemMapper.selectOemSystemList(oemSystem);
    }

    /**
     * 新增OEM贴牌系统
     * 
     * @param oemSystem OEM贴牌系统
     * @return 结果
     */
    @Override
    public int insertOemSystem(OemSystem oemSystem)
    {
        oemSystem.setCreateTime(DateUtils.getNowDate());
        return oemSystemMapper.insertOemSystem(oemSystem);
    }

    /**
     * 修改OEM贴牌系统
     * 
     * @param oemSystem OEM贴牌系统
     * @return 结果
     */
    @Override
    public int updateOemSystem(OemSystem oemSystem)
    {
        oemSystem.setUpdateTime(DateUtils.getNowDate());
        return oemSystemMapper.updateOemSystem(oemSystem);
    }

    /**
     * 批量删除OEM贴牌系统
     * 
     * @param ids 需要删除的OEM贴牌系统主键
     * @return 结果
     */
    @Override
    public int deleteOemSystemByIds(Long[] ids)
    {
        return oemSystemMapper.deleteOemSystemByIds(ids);
    }

    /**
     * 删除OEM贴牌系统信息
     * 
     * @param id OEM贴牌系统主键
     * @return 结果
     */
    @Override
    public int deleteOemSystemById(Long id)
    {
        return oemSystemMapper.deleteOemSystemById(id);
    }

    /**
     * 验证OEM系统是否可用（通过HTTP请求调用接口）
     * 
     * @param systemName 系统名称
     * @return 结果 true=可用 false=不可用
     */
    @Override
    public boolean validateOemSystem(String systemName)
    {
        try
        {
            // 构建验证接口URL
            String url = oemValidateUrl + "/system/oemSystem/validate/" + systemName;
            
            // 发送HTTP GET请求
            AjaxResult result = restTemplate.getForObject(url, AjaxResult.class);
            
            // 判断返回结果
            if (result != null && result.get("code") != null)
            {
                Integer code = (Integer) result.get("code");
                return code == 200; // 200表示成功
            }
            
            return false;
        }
        catch (Exception e)
        {
            // 请求失败，返回false
            return false;
        }
    }

    /**
     * 直接验证OEM系统是否可用（查询数据库，供接口调用）
     * 
     * @param systemName 系统名称
     * @return 结果 true=可用 false=不可用
     */
    @Override
    public boolean validateOemSystemDirect(String systemName)
    {
        OemSystem oemSystem = oemSystemMapper.selectOemSystemByName(systemName);
        if (oemSystem == null)
        {
            return false;
        }
        
        // 检查状态是否正常
        if (!"0".equals(oemSystem.getStatus()))
        {
            return false;
        }
        
        // 检查是否开启
        if (!"1".equals(oemSystem.getIsEnabled()))
        {
            return false;
        }
        
        // 检查是否过期
        if (oemSystem.getExpiryDate() != null)
        {
            Date now = new Date();
            if (now.after(oemSystem.getExpiryDate()))
            {
                return false;
            }
        }
        
        return true;
    }
}

