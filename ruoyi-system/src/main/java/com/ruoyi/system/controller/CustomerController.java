package com.ruoyi.system.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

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
                             @RequestParam(required = false) String[] tags)
    {
        // 创建Customer对象并设置查询条件
        Customer customer = new Customer();
        if (StringUtils.isNotEmpty(customerName)) {
            customer.setCustomerName(customerName);
        }
        if (StringUtils.isNotEmpty(phone)) {
            customer.setPhone(phone);
        }
        // 处理tags参数，将数组转为逗号分隔的字符串
        if (tags != null && tags.length > 0) {
            customer.setTags(String.join(",", tags));
        }
        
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
    public void export(HttpServletResponse response, Customer customer)
    {
        List<Customer> list = customerService.selectCustomerList(customer);
        ExcelUtil<Customer> util = new ExcelUtil<Customer>(Customer.class);
        util.exportExcel(response, list, "客户数据");
    }

    /**
     * 下载导入模板
     */
    @PreAuthorize("@ss.hasPermi('system:customer:import')")
    @GetMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<Customer> util = new ExcelUtil<Customer>(Customer.class);
        util.importTemplateExcel(response, "客户数据导入模板");
    }

    /**
     * 导入客户数据
     */
    @PreAuthorize("@ss.hasPermi('system:customer:import')")
    @Log(title = "客户管理", businessType = BusinessType.IMPORT)
    @PostMapping("/import")
    public AjaxResult importCustomer(MultipartFile file)
    {
        try
        {
            ExcelUtil<Customer> util = new ExcelUtil<Customer>(Customer.class);
            List<Customer> customerList = util.importExcel(file.getInputStream());

            // 批量插入客户数据
            int successNum = 0;
            for (Customer customer : customerList)
            {
                // 检查必填字段
                if (StringUtils.isNotEmpty(customer.getCustomerName()) && StringUtils.isNotEmpty(customer.getPhone()))
                {
                    customerService.insertCustomer(customer);
                    successNum++;
                }
            }

            return AjaxResult.success("导入成功，共导入" + successNum + "条有效数据");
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
    @PreAuthorize("@ss.hasPermi('system:customer:add')")
    @Log(title = "客户", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Customer customer)
    {
        customer.setUserId(SecurityUtils.getUserId());
        return toAjax(customerService.insertCustomer(customer));
    }

    /**
     * 修改客户
     */
    @PreAuthorize("@ss.hasPermi('system:customer:edit')")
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
