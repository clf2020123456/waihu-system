package com.ruoyi.web.controller.system;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.utils.SecurityUtils;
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
import com.ruoyi.system.domain.UserDefinedTag;
import com.ruoyi.system.service.IUserDefinedTagService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 用户自定义标签Controller
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/userDefinedTag")
public class UserDefinedTagController extends BaseController
{
    @Autowired
    private IUserDefinedTagService userDefinedTagService;

    /**
     * 获取用户自定义标签列表
     */
//    @PreAuthorize("@ss.hasPermi('system:userDefinedTag:list')")
    @GetMapping("/list")
    public TableDataInfo list(UserDefinedTag userDefinedTag)
    {
        startPage();
        // 只查询当前用户的自定义标签
        userDefinedTag.setUserId(getUserId());
        List<UserDefinedTag> list = userDefinedTagService.selectUserDefinedTagList(userDefinedTag);
        return getDataTable(list);
    }

    /**
     * 根据用户ID获取自定义标签列表（不带分页）
     */
//    @PreAuthorize("@ss.hasPermi('system:userDefinedTag:list')")
    @GetMapping("/tagsByUser")
    public AjaxResult getTagsByUser()
    {
        List<UserDefinedTag> list = userDefinedTagService.selectUserDefinedTagsByUserId(getUserId());
        return AjaxResult.success(list);
    }

    /**
     * 导出用户自定义标签列表
     */
//    @PreAuthorize("@ss.hasPermi('system:userDefinedTag:export')")
    @Log(title = "用户自定义标签", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, UserDefinedTag userDefinedTag)
    {
        // 只导出当前用户的自定义标签
        userDefinedTag.setUserId(getUserId());
        List<UserDefinedTag> list = userDefinedTagService.selectUserDefinedTagList(userDefinedTag);
        ExcelUtil<UserDefinedTag> util = new ExcelUtil<UserDefinedTag>(UserDefinedTag.class);
        util.exportExcel(response, list, "用户自定义标签数据");
    }

    /**
     * 获取用户自定义标签详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:userDefinedTag:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        UserDefinedTag tag = userDefinedTagService.selectUserDefinedTagById(id);
        // 验证是否是当前用户的标签
        if (tag != null && !tag.getUserId().equals(getUserId())) {
            return AjaxResult.error("无权访问该标签信息");
        }
        return AjaxResult.success(tag);
    }

    /**
     * 新增用户自定义标签
     */
//    @PreAuthorize("@ss.hasPermi('system:userDefinedTag:add')")
    @Log(title = "用户自定义标签", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody UserDefinedTag userDefinedTag)
    {
        // 设置标签所属用户为当前登录用户
        userDefinedTag.setUserId(getUserId());
//        userDefinedTag.setGroupUserId(SecurityUtils.getLoginUser().getUser().getGroupUserId());
        return toAjax(userDefinedTagService.insertUserDefinedTag(userDefinedTag));
    }

    /**
     * 修改用户自定义标签
     */
//    @PreAuthorize("@ss.hasPermi('system:userDefinedTag:edit')")
    @Log(title = "用户自定义标签", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody UserDefinedTag userDefinedTag)
    {
        // 验证是否是当前用户的标签
        UserDefinedTag existingTag = userDefinedTagService.selectUserDefinedTagById(userDefinedTag.getId());
        if (existingTag == null || !existingTag.getUserId().equals(getUserId())) {
            return AjaxResult.error("无权修改该标签信息");
        }
        return toAjax(userDefinedTagService.updateUserDefinedTag(userDefinedTag));
    }

    /**
     * 删除用户自定义标签
     */
//    @PreAuthorize("@ss.hasPermi('system:userDefinedTag:remove')")
    @Log(title = "用户自定义标签", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        // 验证是否是当前用户的标签
        for (Long id : ids) {
            UserDefinedTag tag = userDefinedTagService.selectUserDefinedTagById(id);
            if (tag == null || !tag.getUserId().equals(getUserId())) {
                return AjaxResult.error("无权删除该标签信息");
            }
        }
        return toAjax(userDefinedTagService.deleteUserDefinedTagByIds(ids));
    }
}
