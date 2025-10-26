package com.ruoyi.system.controller;

import java.math.BigDecimal;
import java.util.List;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletRequest;

import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.Customer;
import com.ruoyi.system.service.ICustomerService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 客户Controller
 *
 * @author ruoyi
 * @date 2025-09-30
 */
@RestController
@RequestMapping("/system/customer")
public class CustomerController extends BaseController
{
    @Autowired
    private ICustomerService customerService;

    /**
     * 查询客户列表
     */
    @PreAuthorize("@ss.hasPermi('system:customer:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) Integer pageNum,
                             @RequestParam(required = false) Integer pageSize,
                             @RequestParam(required = false) String customerName,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) String batchNo,
                             @RequestParam(required = false) String tags,
                             @RequestParam(required = false) String smsStatus,
                             @RequestParam(required = false) BigDecimal consumptionAmount,
                             @RequestParam(required = false) Long userId,
                             @RequestParam(required = false) Long groupUserId,
                             @RequestParam(required = false) String orderByColumn,
                             @RequestParam(required = false) String isAsc,
                             HttpServletRequest request)
    {
        // 创建Customer对象并设置查询条件
        Customer customer = new Customer();
        if (StringUtils.isNotEmpty(customerName)) {
            customer.setCustomerName(customerName);
        }
        if (StringUtils.isNotEmpty(phone)) {
            customer.setPhone(phone);
        }
        if (StringUtils.isNotEmpty(batchNo)) {
            customer.setBatchNo(batchNo);
        }
        if (StringUtils.isNotEmpty(smsStatus)) {
            customer.setSmsStatus(smsStatus);
        }
        customer.setConsumptionAmount(consumptionAmount);

        // 处理tags参数，直接设置为单个标签值
        if (StringUtils.isNotEmpty(tags)) {
            customer.setTags(tags);
        }

        // 设置userId筛选条件（如果前端传了）
        if (userId != null) {
            customer.setUserId(userId);
        }

        // 设置排序参数
        if (StringUtils.isNotEmpty(orderByColumn) && StringUtils.isNotEmpty(isAsc)) {
            String orderBy = com.ruoyi.common.utils.StringUtils.toUnderScoreCase(orderByColumn) + " " + isAsc;
            customer.getParams().put("orderBy", orderBy);
        }

        // 数据权限控制：根据当前登录用户的角色过滤客户数据
        Long currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin(currentUserId);

        if (!isAdmin) {
            // 非超级管理员需要根据角色过滤数据
            customer = customerService.applyDataPermission(customer, currentUserId, userId);
        }
        // 超级管理员可以看到所有客户，不需要额外设置

        startPage();
        List<Customer> list = customerService.selectCustomerList(customer);
        return getDataTable(list);
    }

    /**
     * 导出客户列表
     */
    @PreAuthorize("@ss.hasPermi('system:customer:export')")
    @Log(title = "客户管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response,
                      @RequestParam(required = false) String customerName,
                      @RequestParam(required = false) String phone,
                      @RequestParam(required = false) String batchNo,
                      @RequestParam(required = false) String tags,
                      @RequestParam(required = false) String smsStatus,
                      @RequestParam(required = false) BigDecimal consumptionAmount,
                      @RequestParam(required = false) Long userId,
                      @RequestParam(required = false) Long groupUserId,
                      @RequestParam(required = false) String orderByColumn,
                      @RequestParam(required = false) String isAsc)
    {
        // 创建Customer对象并设置查询条件
        Customer customer = new Customer();
        if (StringUtils.isNotEmpty(customerName)) {
            customer.setCustomerName(customerName);
        }
        if (StringUtils.isNotEmpty(phone)) {
            customer.setPhone(phone);
        }
        if (StringUtils.isNotEmpty(batchNo)) {
            customer.setBatchNo(batchNo);
        }
        if (StringUtils.isNotEmpty(smsStatus)) {
            customer.setSmsStatus(smsStatus);
        }
        customer.setConsumptionAmount(consumptionAmount);

        // 处理tags参数
        if (StringUtils.isNotEmpty(tags)) {
            customer.setTags(tags);
        }

        // 设置userId筛选条件
        if (userId != null) {
            customer.setUserId(userId);
        }

        // 设置排序参数
        if (StringUtils.isNotEmpty(orderByColumn) && StringUtils.isNotEmpty(isAsc)) {
            String orderBy = com.ruoyi.common.utils.StringUtils.toUnderScoreCase(orderByColumn) + " " + isAsc;
            customer.getParams().put("orderBy", orderBy);
        }

        // 数据权限控制
        Long currentUserId = SecurityUtils.getUserId();
        boolean isAdmin = SecurityUtils.isAdmin(currentUserId);

        if (!isAdmin) {
            customer = customerService.applyDataPermission(customer, currentUserId, userId);
        }

        List<Customer> list = customerService.selectCustomerList(customer);
        ExcelUtil<Customer> util = new ExcelUtil<Customer>(Customer.class);
        util.exportExcel(response, list, "客户数据");
    }

    /**
     * 下载导入模板
     */
//    @PreAuthorize("@ss.hasPermi('system:customer:import')")
    @GetMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<Customer> util = new ExcelUtil<Customer>(Customer.class);
        util.importTemplateExcel(response, "客户数据导入模板");
    }

    /**
     * 导入客户数据
     */
//    @PreAuthorize("@ss.hasPermi('system:customer:import')")
    @Log(title = "客户管理", businessType = BusinessType.IMPORT)
    @PostMapping("/import")
    public AjaxResult importCustomer(MultipartFile file)
    {
        try
        {
            // 获取当前登录用户ID，如果获取失败则返回错误提示
            Long currentUserId = null;
            try {
                currentUserId = SecurityUtils.getUserId();
            } catch (Exception e) {
                return AjaxResult.error("用户未登录或登录已过期，请重新登录");
            }

            if (currentUserId == null) {
                return AjaxResult.error("无法获取当前用户信息，请重新登录");
            }

            ExcelUtil<Customer> util = new ExcelUtil<Customer>(Customer.class);
            List<Customer> customerList = util.importExcel(file.getInputStream());

            // 批量插入客户数据
            int successNum = 0;
            int skipNum = 0;
            int errorNum = 0;
            StringBuilder errorMsg = new StringBuilder();

            for (int i = 0; i < customerList.size(); i++)
            {
                Customer customer = customerList.get(i);
                int rowNum = i + 2; // Excel行号从2开始（第1行是标题）

                // 检查必填字段：批次号、客户名称、手机号
                StringBuilder rowError = new StringBuilder();
                if (StringUtils.isEmpty(customer.getBatchNo()))
                {
                    rowError.append("批次号不能为空；");
                }
                if (StringUtils.isEmpty(customer.getCustomerName()))
                {
                    rowError.append("客户名称不能为空；");
                }
                if (StringUtils.isEmpty(customer.getPhone()))
                {
                    rowError.append("手机号不能为空；");
                }

                // 如果有必填字段为空，记录错误
                if (rowError.length() > 0)
                {
                    errorNum++;
                    errorMsg.append("第").append(rowNum).append("行：").append(rowError.toString()).append(" ");
                    continue;
                }

                // 获取当前客户的姓名和批次号
                String customerName = customer.getCustomerName();
                String batchNo = customer.getBatchNo();

                // 查询数据库中是否存在相同姓名和批次号的客户，并且标签不等于"未拨号"
                boolean exists = false;
                Customer searchCondition = new Customer();
                searchCondition.setCustomerName(customerName);
                searchCondition.setBatchNo(batchNo);
                searchCondition.setUserId(currentUserId);
                searchCondition.setPhone(customer.getPhone());
                List<Customer> existingCustomers = customerService.selectCustomerList(searchCondition);

                // 检查是否存在相同姓名和批次号的客户
                if (!existingCustomers.isEmpty())
                {
                    exists = true;
                    // 检查标签是否不等于"未拨号"
                    for (Customer existingCustomer : existingCustomers)
                    {
                        String existingTags = existingCustomer.getTags();
                        if (StringUtils.isEmpty(existingTags) || !existingTags.contains("未拨号"))
                        {
                            // 如果存在相同姓名和批次号但标签不等于"未拨号"的客户，则不跳过
                            exists = false;
                            break;
                        }
                    }
                }

                if (exists)
                {
                    // 存在相同姓名和批次号且标签等于"未拨号"的客户，跳过
                    skipNum++;
                }
                else
                {
                    // 设置所属用户为当前登录用户
                    customer.setUserId(currentUserId);

                    // 设置所属集团用户（公司管理员）
                    Long groupUserId = customerService.getGroupUserIdForCurrentUser(currentUserId);
                    customer.setGroupUserId(groupUserId);

                    // 不存在相同姓名和批次号的客户，或者存在但标签不等于"未拨号"，新增客户
                    customerService.insertCustomer(customer);
                    successNum++;
                }
            }

            // 构建返回消息
            StringBuilder resultMsg = new StringBuilder();
            resultMsg.append("导入完成！成功导入").append(successNum).append("条数据");
            if (skipNum > 0)
            {
                resultMsg.append("，跳过").append(skipNum).append("条重复数据");
            }
            if (errorNum > 0)
            {
                resultMsg.append("，").append(errorNum).append("条数据导入失败。失败原因：").append(errorMsg.toString());
                return AjaxResult.warn(resultMsg.toString());
            }

            return AjaxResult.success(resultMsg.toString());
        }
        catch (Exception e)
        {
            return AjaxResult.error("导入失败：" + e.getMessage());
        }
    }

    /**
     * 获取客户详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:customer:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(customerService.selectCustomerById(id));
    }

    /**
     * 新增客户
     */
//    @PreAuthorize("@ss.hasPermi('system:customer:add')")
    @Log(title = "客户", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Customer customer)
    {
        // 设置所属用户为当前登录用户
        Long currentUserId = SecurityUtils.getUserId();
        customer.setUserId(currentUserId);

        // 设置所属集团用户（公司管理员）
        Long groupUserId = customerService.getGroupUserIdForCurrentUser(currentUserId);
        customer.setGroupUserId(groupUserId);

        return toAjax(customerService.insertCustomer(customer));
    }

    /**
     * 修改客户
     */
//    @PreAuthorize("@ss.hasPermi('system:customer:edit')")
    @Log(title = "客户", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Customer customer)
    {
        return toAjax(customerService.updateCustomer(customer));
    }

    /**
     * 删除客户
     */
    @PreAuthorize("@ss.hasPermi('system:customer:remove')")
    @Log(title = "客户", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(customerService.deleteCustomerByIds(ids));
    }
}
