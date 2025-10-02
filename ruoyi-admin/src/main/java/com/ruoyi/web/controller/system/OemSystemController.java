package com.ruoyi.web.controller.system;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.OemSystem;
import com.ruoyi.system.service.IOemSystemService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * OEM贴牌系统Controller
 * 
 * @author ruoyi
 * @date 2025-10-02
 */
@RestController
@RequestMapping("/system/oemSystem")
public class OemSystemController extends BaseController
{
    @Autowired
    private IOemSystemService oemSystemService;

    /**
     * 查询OEM贴牌系统列表
     */
    @PreAuthorize("@ss.hasPermi('system:oemSystem:list')")
    @GetMapping("/list")
    public TableDataInfo list(OemSystem oemSystem)
    {
        startPage();
        List<OemSystem> list = oemSystemService.selectOemSystemList(oemSystem);
        return getDataTable(list);
    }

    /**
     * 导出OEM贴牌系统列表
     */
    @PreAuthorize("@ss.hasPermi('system:oemSystem:export')")
    @Log(title = "OEM贴牌系统", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, OemSystem oemSystem)
    {
        List<OemSystem> list = oemSystemService.selectOemSystemList(oemSystem);
        ExcelUtil<OemSystem> util = new ExcelUtil<OemSystem>(OemSystem.class);
        util.exportExcel(response, list, "OEM贴牌系统数据");
    }

    /**
     * 获取OEM贴牌系统详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:oemSystem:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(oemSystemService.selectOemSystemById(id));
    }

    /**
     * 新增OEM贴牌系统
     */
    @PreAuthorize("@ss.hasPermi('system:oemSystem:add')")
    @Log(title = "OEM贴牌系统", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody OemSystem oemSystem)
    {
        return toAjax(oemSystemService.insertOemSystem(oemSystem));
    }

    /**
     * 修改OEM贴牌系统
     */
    @PreAuthorize("@ss.hasPermi('system:oemSystem:edit')")
    @Log(title = "OEM贴牌系统", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody OemSystem oemSystem)
    {
        return toAjax(oemSystemService.updateOemSystem(oemSystem));
    }

    /**
     * 删除OEM贴牌系统
     */
    @PreAuthorize("@ss.hasPermi('system:oemSystem:remove')")
    @Log(title = "OEM贴牌系统", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(oemSystemService.deleteOemSystemByIds(ids));
    }

    /**
     * 验证OEM系统是否可用（供外部调用，不需要权限，直接查询数据库）
     */
    @GetMapping("/validate/{systemName}")
    public AjaxResult validate(@PathVariable String systemName)
    {
        boolean isValid = oemSystemService.validateOemSystemDirect(systemName);
        if (isValid)
        {
            return success("系统可用");
        }
        else
        {
            return error("系统已过期或未开启，请联系管理员");
        }
    }
}

