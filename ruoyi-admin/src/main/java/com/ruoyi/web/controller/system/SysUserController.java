package com.ruoyi.web.controller.system;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.service.ISysDeptService;
import com.ruoyi.system.service.ISysPostService;
import com.ruoyi.system.service.ISysRoleService;
import com.ruoyi.system.service.ISysUserService;

/**
 * 用户信息
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/user")
public class SysUserController extends BaseController
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private ISysRoleService roleService;

    @Autowired
    private ISysDeptService deptService;

    @Autowired
    private ISysPostService postService;
    
    @Autowired
    private com.ruoyi.system.mapper.SysRoleMapper roleMapper;
    
    @Autowired
    private com.ruoyi.system.mapper.SysUserMapper userMapper;

    /**
     * 获取用户列表
     */
//    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysUser user)
    {

        // 获取当前登录用户
        Long currentUserId = getUserId();
        SysUser currentUser = userService.selectUserById(currentUserId);
        boolean isAdmin = SysUser.isAdmin(currentUserId);

        // 根据当前用户角色过滤数据
        if (!isAdmin)
        {
            List<SysRole> roles = currentUser.getRoles();
            boolean isSubAdmin = roles.stream().anyMatch(role -> role.getRoleId() == 103L);
            boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);
            boolean isMinister = roles.stream().anyMatch(role -> role.getRoleId() == 101L);

            if (isSubAdmin)
            {
                // 子管理员：查看subAdminUserId = 当前用户ID的所有用户
                user.setSubAdminUserId(currentUserId);
            }
            else if (isCompanyManager)
            {
                // 公司管理员：查看自己公司下的所有用户（使用递归查询从自己开始）
                user.setCompanyUserId(currentUserId);
            }
            else if (isMinister)
            {
                // 部长：只能看到自己和自己的下级业务员（使用递归查询从自己开始）
                user.setCompanyUserId(currentUserId);
            }
            else
            {
                // 业务员：只能看到自己
                user.setUserId(currentUserId);
            }
        }
        startPage();
        // 直接使用 Mapper 查询，绕过 Service 的数据权限过滤
        // 因为我们已经通过 parent_user_id 递归查询来控制权限了
        List<SysUser> list = userMapper.selectUserList(user);

        // 为每个用户添加角色名称
        for (SysUser u : list) {
            List<SysRole> roles = u.getRoles();
            if (roles != null && !roles.isEmpty()) {
                // 获取第一个角色的名称
                u.setRoleName(roles.get(0).getRoleName());
            }
        }

        return getDataTable(list);
    }

    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
//    @PreAuthorize("@ss.hasPermi('system:user:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysUser user)
    {
        // 获取当前登录用户
        Long currentUserId = getUserId();
        SysUser currentUser = userService.selectUserById(currentUserId);
        boolean isAdmin = SysUser.isAdmin(currentUserId);

        // 根据当前用户角色过滤数据
        if (!isAdmin)
        {
            List<SysRole> roles = currentUser.getRoles();
            boolean isSubAdmin = roles.stream().anyMatch(role -> role.getRoleId() == 103L);
            boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);
            boolean isMinister = roles.stream().anyMatch(role -> role.getRoleId() == 101L);

            if (isSubAdmin)
            {
                // 子管理员：导出subAdminUserId = 当前用户ID的所有用户
                user.setSubAdminUserId(currentUserId);
            }
            else if (isCompanyManager)
            {
                // 公司管理员：导出自己公司下的所有用户（使用递归查询从自己开始）
                user.setCompanyUserId(currentUserId);
            }
            else if (isMinister)
            {
                // 部长：只能导出自己和自己的下级业务员（使用递归查询从自己开始）
                user.setCompanyUserId(currentUserId);
            }
            else
            {
                // 业务员：只能导出自己
                user.setUserId(currentUserId);
            }
        }

        // 直接使用 Mapper 查询，绕过 Service 的数据权限过滤
        List<SysUser> list = userMapper.selectUserList(user);
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        util.exportExcel(response, list, "用户数据");
    }

    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
//    @PreAuthorize("@ss.hasPermi('system:user:import')")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        List<SysUser> userList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = userService.importUser(userList, updateSupport, operName);
        return success(message);
    }

    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        util.importTemplateExcel(response, "用户数据");
    }

    /**
     * 根据用户编号获取详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping(value = { "/", "/{userId}" })
    public AjaxResult getInfo(@PathVariable(value = "userId", required = false) Long userId)
    {
        AjaxResult ajax = AjaxResult.success();
        if (StringUtils.isNotNull(userId))
        {
            userService.checkUserDataScope(userId);
            SysUser sysUser = userService.selectUserById(userId);
            ajax.put(AjaxResult.DATA_TAG, sysUser);
            ajax.put("postIds", postService.selectPostListByUserId(userId));
            ajax.put("roleIds", sysUser.getRoles().stream().map(SysRole::getRoleId).collect(Collectors.toList()));
        }

        // 获取当前登录用户
        Long currentUserId = getUserId();
        SysUser currentUser = userService.selectUserById(currentUserId);
        boolean isAdmin = SysUser.isAdmin(currentUserId);

        // 直接从数据库查询所有角色，不使用数据权限过滤
        List<SysRole> roles = roleMapper.selectRoleAll();
        List<SysRole> filteredRoles = new ArrayList<>();

        // 根据当前用户角色过滤可选角色列表
        if (isAdmin)
        {
            // 超级管理员：可以新增子管理员(103)、公司管理员(102)、部长(101)、业务员(2)，但过滤掉超级管理员(1)
            filteredRoles = roles.stream()
                .filter(r -> r.getRoleId() == 103L || r.getRoleId() == 102L || r.getRoleId() == 101L || r.getRoleId() == 2L)
                .collect(Collectors.toList());
        }
        else
        {
            // 获取当前用户的角色
            List<SysRole> currentRoles = currentUser.getRoles();
            
            // 添加空值检查
            if (currentRoles != null && !currentRoles.isEmpty())
            {
                boolean isSubAdmin = currentRoles.stream().anyMatch(role -> role.getRoleId() == 103L);
                boolean isCompanyManager = currentRoles.stream().anyMatch(role -> role.getRoleId() == 102L);
                boolean isMinister = currentRoles.stream().anyMatch(role -> role.getRoleId() == 101L);

                if (isSubAdmin)
                {
                    // 子管理员：只能新增公司管理员(102)、部长(101)、业务员(2)
                    filteredRoles = roles.stream()
                        .filter(r -> r.getRoleId() == 102L || r.getRoleId() == 101L || r.getRoleId() == 2L)
                        .collect(Collectors.toList());
                }
                else if (isCompanyManager)
                {
                    // 公司管理员：只能新增部长(101)、业务员(2)
                    filteredRoles = roles.stream()
                        .filter(r -> r.getRoleId() == 101L || r.getRoleId() == 2L)
                        .collect(Collectors.toList());
                }
                else if (isMinister)
                {
                    // 部长：只能新增业务员(2)
                    filteredRoles = roles.stream()
                        .filter(r -> r.getRoleId() == 2L)
                        .collect(Collectors.toList());
                }
                // 业务员没有新增用户权限，返回空列表
            }
        }

        ajax.put("roles", filteredRoles);
        ajax.put("posts", postService.selectPostAll());
        return ajax;
    }

    /**
     * 新增用户
     */
//    @PreAuthorize("@ss.hasPermi('system:user:add')")
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SysUser user)
    {
        // 获取当前登录用户
        Long currentUserId = getUserId();
        SysUser currentUser = userService.selectUserById(currentUserId);
        boolean isAdmin = SysUser.isAdmin(currentUserId);

        // 获取当前用户角色
        List<SysRole> currentRoles = currentUser.getRoles();
        boolean isSubAdmin = currentRoles.stream().anyMatch(role -> role.getRoleId() == 103L);
        boolean isCompanyManager = currentRoles.stream().anyMatch(role -> role.getRoleId() == 102L);
        boolean isMinister = currentRoles.stream().anyMatch(role -> role.getRoleId() == 101L);

        // 检查新增用户的角色
        Long[] roleIds = user.getRoleIds();
        Long newUserRoleId = (roleIds != null && roleIds.length > 0) ? roleIds[0] : null;
        if (newUserRoleId == null)
        {
            return error("新增用户'" + user.getUserName() + "'失败，请选择角色");
        }

        boolean isNewUserSubAdmin = newUserRoleId == 103L;
        boolean isNewUserCompanyManager = newUserRoleId == 102L;
        boolean isNewUserMinister = newUserRoleId == 101L;
        boolean isNewUserSalesman = newUserRoleId == 2L;

        // 根据上级用户自动设置companyUserId和subAdminUserId
        if (user.getParentUserId() != null)
        {
            // 获取上级用户信息
            SysUser parentUser = userService.selectUserById(user.getParentUserId());
            if (parentUser == null)
            {
                return error("新增用户'" + user.getUserName() + "'失败，上级用户不存在");
            }

            // 获取上级用户的角色
            List<SysRole> parentRoles = parentUser.getRoles();
            if (parentRoles != null && !parentRoles.isEmpty())
            {
                Long parentRoleId = parentRoles.get(0).getRoleId();

                // 根据上级角色设置companyUserId和subAdminUserId
                if (parentRoleId == 1L) // 上级是超级管理员
                {
                    // 只有子管理员的上级才能是超级管理员
                    user.setSubAdminUserId(null); // 子管理员的subAdminUserId为null，表示直接归属于超级管理员
                    user.setCompanyUserId(null);
                }
                else if (parentRoleId == 103L) // 上级是子管理员
                {
                    user.setSubAdminUserId(user.getParentUserId());
                    user.setCompanyUserId(null);
                }
                else if (parentRoleId == 102L) // 上级是公司管理员
                {
                    user.setSubAdminUserId(parentUser.getSubAdminUserId());
                    user.setCompanyUserId(user.getParentUserId());
                }
                else if (parentRoleId == 101L || parentRoleId == 2L) // 上级是部长或业务员
                {
                    user.setSubAdminUserId(parentUser.getSubAdminUserId());
                    user.setCompanyUserId(parentUser.getCompanyUserId());
                }
            }
        }
        else
        {
            // 如果没有选择上级，根据当前用户角色自动设置
            if (isAdmin)
            {
                // 超级管理员新增用户，未选择上级
                if (isNewUserSubAdmin || isNewUserCompanyManager)
                {
                    user.setSubAdminUserId(null);
                    user.setCompanyUserId(null);
                }
                else if (isNewUserMinister || isNewUserSalesman)
                {
                    // 部长和业务员必须选择上级
                    return error("新增用户'" + user.getUserName() + "'失败，必须选择上级");
                }
            }
        }

        // 检查公司管理员的人数限制
        if (user.getCompanyUserId() != null)
        {
            SysUser companyUser = userService.selectUserById(user.getCompanyUserId());
            if (companyUser != null && companyUser.getMaxUserCount() != null && companyUser.getMaxUserCount() > 0)
            {
                SysUser queryUser = new SysUser();
                queryUser.setCompanyUserId(user.getCompanyUserId());
                List<SysUser> existingUsers = userService.selectUserList(queryUser);
                if (existingUsers.size() >= companyUser.getMaxUserCount())
                {
                    return error("新增用户'" + user.getUserName() + "'失败，该公司已达到最大用户数限制：" + companyUser.getMaxUserCount());
                }
            }
        }

        // 处理超级管理员新增的特殊情况
        if (isAdmin)
        {
            // 超级管理员新增子管理员：子管理员的上级默认为超级管理员，subAdminUserId为null
            if (isNewUserSubAdmin)
            {
                user.setParentUserId(currentUserId); // 上级为超级管理员
                user.setSubAdminUserId(null); // 子管理员的subAdminUserId为null
                user.setCompanyUserId(null);
            }
            else if (isNewUserCompanyManager)
            {
                // 新增公司管理员：已在上面处理
            }
        }
        else if (isSubAdmin)
        {
            // 子管理员新增用户：companyUserId和subAdminUserId已在上面根据parentUserId设置
            // 如果没有选择上级，则需要处理
            if (user.getParentUserId() == null)
            {
                if (isNewUserCompanyManager)
                {
                    // 新增公司管理员，未选择上级，则subAdminUserId设为当前子管理员ID
                    user.setSubAdminUserId(currentUserId);
                    user.setCompanyUserId(null);
                }
                else
                {
                    return error("新增用户'" + user.getUserName() + "'失败，必须选择上级");
                }
            }
        }
        else if (isCompanyManager)
        {
            // 公司管理员新增用户：companyUserId和subAdminUserId已在上面根据parentUserId设置
            // 如果没有选择上级，部长和业务员都必须选择上级
            if (user.getParentUserId() == null)
            {
                return error("新增用户'" + user.getUserName() + "'失败，必须选择上级");
            }

            // 检查当前公司管理员的人数限制
            if (currentUser.getMaxUserCount() != null && currentUser.getMaxUserCount() > 0)
            {
                SysUser queryUser = new SysUser();
                queryUser.setCompanyUserId(currentUserId);
                List<SysUser> existingUsers = userService.selectUserList(queryUser);
                if (existingUsers.size() >= currentUser.getMaxUserCount())
                {
                    return error("新增用户'" + user.getUserName() + "'失败，该公司已达到最大用户数限制：" + currentUser.getMaxUserCount());
                }
            }
        }
        else if (isMinister)
        {
            // 部长新增用户：只能新增业务员
            if (!isNewUserSalesman)
            {
                return error("新增用户'" + user.getUserName() + "'失败，部长只能新增业务员");
            }

            // 如果没有选择上级，则上级默认为当前部长自己
            if (user.getParentUserId() == null)
            {
                user.setParentUserId(currentUserId);
                user.setSubAdminUserId(currentUser.getSubAdminUserId());
                user.setCompanyUserId(currentUser.getCompanyUserId());
            }

            // 检查公司管理员的人数限制
            if (user.getCompanyUserId() != null)
            {
                SysUser companyUser = userService.selectUserById(user.getCompanyUserId());
                if (companyUser != null && companyUser.getMaxUserCount() != null && companyUser.getMaxUserCount() > 0)
                {
                    SysUser queryUser = new SysUser();
                    queryUser.setCompanyUserId(user.getCompanyUserId());
                    List<SysUser> existingUsers = userService.selectUserList(queryUser);
                    if (existingUsers.size() >= companyUser.getMaxUserCount())
                    {
                        return error("新增用户'" + user.getUserName() + "'失败，该公司已达到最大用户数限制：" + companyUser.getMaxUserCount());
                    }
                }
            }
        }
        else
        {
            return error("新增用户'" + user.getUserName() + "'失败，当前用户没有新增用户的权限");
        }

        // 如果指定了部门，检查部门权限
        if (user.getDeptId() != null)
        {
            deptService.checkDeptDataScope(user.getDeptId());
        }
        roleService.checkRoleDataScope(user.getRoleIds());
        if (!userService.checkUserNameUnique(user))
        {
            return error("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
        }
        else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user))
        {
            return error("新增用户'" + user.getUserName() + "'失败，手机号码已存在");
        }
        else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user))
        {
            return error("新增用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setCreateBy(getUsername());
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        return toAjax(userService.insertUser(user));
    }

    /**
     * 修改用户
     */
//    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        roleService.checkRoleDataScope(user.getRoleIds());
        
        // 获取当前登录用户ID
        Long currentUserId = getUserId();
        
        // 如果是公司管理员修改自己，不允许修改 maxUserCount 和 expiryDate
        if (user.getUserId().equals(currentUserId))
        {
            // 获取原始用户数据
            SysUser originalUser = userService.selectUserById(user.getUserId());
            if (originalUser != null)
            {
                // 保持原有的 maxUserCount 和 expiryDate，防止公司管理员修改自己的限制
                user.setMaxUserCount(originalUser.getMaxUserCount());
                user.setExpiryDate(originalUser.getExpiryDate());
            }
        }

        // 检查角色
        Long[] roleIds = user.getRoleIds();
        boolean isCompanyManager = false;

        if (roleIds != null && roleIds.length > 0)
        {
            for (Long roleId : roleIds)
            {
                if (roleId == 102L) // 公司管理员
                {
                    isCompanyManager = true;
                    break;
                }
            }
        }

        // 根据上级用户自动设置companyUserId和subAdminUserId
        if (user.getParentUserId() != null)
        {
            // 获取上级用户信息
            SysUser parentUser = userService.selectUserById(user.getParentUserId());
            if (parentUser == null)
            {
                return error("修改用户'" + user.getUserName() + "'失败，上级用户不存在");
            }

            // 获取上级用户的角色
            List<SysRole> parentRoles = parentUser.getRoles();
            if (parentRoles != null && !parentRoles.isEmpty())
            {
                Long parentRoleId = parentRoles.get(0).getRoleId();

                // 根据上级角色设置companyUserId和subAdminUserId
                if (parentRoleId == 1L) // 上级是超级管理员
                {
                    // 只有子管理员的上级才能是超级管理员
                    user.setSubAdminUserId(null); // 子管理员的subAdminUserId为null
                    user.setCompanyUserId(null);
                }
                else if (parentRoleId == 103L) // 上级是子管理员
                {
                    user.setSubAdminUserId(user.getParentUserId());
                    if (isCompanyManager)
                    {
                        user.setCompanyUserId(null); // 公司管理员的companyUserId为null
                    }
                }
                else if (parentRoleId == 102L) // 上级是公司管理员
                {
                    user.setSubAdminUserId(parentUser.getSubAdminUserId());
                    user.setCompanyUserId(user.getParentUserId());
                }
                else if (parentRoleId == 101L || parentRoleId == 2L) // 上级是部长或业务员
                {
                    user.setSubAdminUserId(parentUser.getSubAdminUserId());
                    user.setCompanyUserId(parentUser.getCompanyUserId());
                }
            }
        }
        else
        {
            // 如果没有选择上级
            if (isCompanyManager)
            {
                // 公司管理员没有上级时，清空companyUserId
                user.setCompanyUserId(null);
            }
            else
            {
                // 部长和业务员没有上级时，保持原有的companyUserId和subAdminUserId不变
                // 不做修改，保留原值
            }
        }

        if (user.getDeptId() != null)
        {
            deptService.checkDeptDataScope(user.getDeptId());
        }

        if (!userService.checkUserNameUnique(user))
        {
            return error("修改用户'" + user.getUserName() + "'失败，登录账号已存在");
        }
        else if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(user))
        {
            return error("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
        }
        else if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(user))
        {
            return error("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setUpdateBy(getUsername());
        return toAjax(userService.updateUser(user));
    }

    /**
     * 删除用户
     */
//    @PreAuthorize("@ss.hasPermi('system:user:remove')")
    @Log(title = "用户管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{userIds}")
    public AjaxResult remove(@PathVariable Long[] userIds)
    {
        if (ArrayUtils.contains(userIds, getUserId()))
        {
            return error("当前用户不能删除");
        }
        return toAjax(userService.deleteUserByIds(userIds));
    }

    /**
     * 重置密码
     */
//    @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/resetPwd")
    public AjaxResult resetPwd(@RequestBody SysUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setPassword(SecurityUtils.encryptPassword(user.getPassword()));
        user.setUpdateBy(getUsername());
        return toAjax(userService.resetPwd(user));
    }

    /**
     * 状态修改
     */
//    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody SysUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        user.setUpdateBy(getUsername());
        return toAjax(userService.updateUserStatus(user));
    }

    /**
     * 根据用户编号获取授权角色
     */
//    @PreAuthorize("@ss.hasPermi('system:user:query')")
    @GetMapping("/authRole/{userId}")
    public AjaxResult authRole(@PathVariable("userId") Long userId)
    {
        AjaxResult ajax = AjaxResult.success();
        SysUser user = userService.selectUserById(userId);
        List<SysRole> roles = roleService.selectRolesByUserId(userId);
        ajax.put("user", user);
        ajax.put("roles", SysUser.isAdmin(userId) ? roles : roles.stream().filter(r -> !r.isAdmin()).collect(Collectors.toList()));
        return ajax;
    }

    /**
     * 用户授权角色
     */
//    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "用户管理", businessType = BusinessType.GRANT)
    @PutMapping("/authRole")
    public AjaxResult insertAuthRole(Long userId, Long[] roleIds)
    {
        userService.checkUserDataScope(userId);
        roleService.checkRoleDataScope(roleIds);
        userService.insertUserAuth(userId, roleIds);
        return success();
    }

    /**
     * 获取部门树列表
     */
//    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/deptTree")
    public AjaxResult deptTree(SysDept dept)
    {
        // 获取当前登录用户
        Long currentUserId = getUserId();
        SysUser currentUser = userService.selectUserById(currentUserId);
        boolean isAdmin = SysUser.isAdmin(currentUserId);

        if (!isAdmin)
        {
            // 非超级管理员：只查看自己公司的部门树
            List<SysRole> roles = currentUser.getRoles();
            boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);

            Long targetDeptId = null;

            if (isCompanyManager && currentUser.getDeptId() != null)
            {
                // 公司管理员：查看自己部门及其所有子部门
                targetDeptId = currentUser.getDeptId();
            }
            else if (currentUser.getCompanyUserId() != null)
            {
                // 部长或业务员：查看所属公司的部门树
                SysUser companyUser = userService.selectUserById(currentUser.getCompanyUserId());
                if (companyUser != null && companyUser.getDeptId() != null)
                {
                    targetDeptId = companyUser.getDeptId();
                }
            }

            if (targetDeptId != null)
            {
                final Long rootDeptId = targetDeptId;

                // 获取根部门信息
                SysDept rootDept = deptService.selectDeptById(rootDeptId);
                if (rootDept != null)
                {
                    // 查询所有部门
                    List<SysDept> allDepts = deptService.selectDeptList(new SysDept());

                    // 过滤：只保留根部门及其子部门（通过ancestors字段判断）
                    List<SysDept> filteredDepts = allDepts.stream()
                        .filter(d -> {
                            if (d.getDeptId().equals(rootDeptId)) {
                                return true; // 根部门本身
                            }
                            if (d.getAncestors() == null || d.getAncestors().isEmpty()) {
                                return false;
                            }
                            String ancestors = d.getAncestors();
                            String targetId = String.valueOf(rootDeptId);
                            // 判断ancestors中是否包含rootDeptId
                            // ancestors格式: "0,100,204" 需要判断rootDeptId是否在其中
                            return ancestors.equals(targetId)
                                || ancestors.startsWith(targetId + ",")
                                || ancestors.contains("," + targetId + ",")
                                || ancestors.endsWith("," + targetId);
                        })
                        .collect(Collectors.toList());

                    // 构建树结构
                    return success(deptService.buildDeptTreeSelect(filteredDepts));
                }
            }

            // 如果没有权限，返回空列表
            return success(new ArrayList<>());
        }

        return success(deptService.selectDeptTreeList(dept));
    }

    /**
     * 获取公司列表（roleId=102的公司管理员用户）
     */
//    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/companyList")
    public AjaxResult getCompanyList()
    {
        // 获取当前登录用户
        SysUser currentUser = userService.selectUserById(getUserId());
        List<SysUser> companyList = new ArrayList<>();

        // 判断当前用户角色
        List<SysRole> roles = currentUser.getRoles();
        boolean isAdmin = SysUser.isAdmin(getUserId());
        boolean isCompanyManager = roles.stream().anyMatch(role -> role.getRoleId() == 102L);
        boolean isMinister = roles.stream().anyMatch(role -> role.getRoleId() == 101L);

        if (isAdmin)
        {
            // 超级管理员：可以查看所有公司管理员
            SysUser query = new SysUser();
            query.setRoleId(102L);
            companyList = userService.selectUserList(query);
        }
        else if (isCompanyManager)
        {
            // 公司管理员：只能看到自己
            companyList.add(currentUser);
        }
        else if (isMinister)
        {
            // 部长：只能看到自己所属的公司
            if (currentUser.getCompanyUserId() != null)
            {
                SysUser companyUser = userService.selectUserById(currentUser.getCompanyUserId());
                if (companyUser != null)
                {
                    companyList.add(companyUser);
                }
            }
        }

        return success(companyList);
    }

    /**
     * 获取子管理员列表（roleId=103的子管理员用户）- 仅超级管理员可用
     */
//    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/subAdminList")
    public AjaxResult getSubAdminList()
    {
        // 只有超级管理员才能查看
        if (!SysUser.isAdmin(getUserId()))
        {
            return error("无权访问");
        }

        // 查询所有子管理员
        SysUser query = new SysUser();
        query.setRoleId(103L);
        List<SysUser> subAdminList = userService.selectUserList(query);

        return success(subAdminList);
    }

    /**
     * 根据公司ID获取部长列表（roleId=101的部长用户）
     */
//    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/ministerList/{companyUserId}")
    public AjaxResult getMinisterList(@PathVariable("companyUserId") Long companyUserId)
    {
        // 查询指定公司下的所有部长
        SysUser query = new SysUser();
        query.setRoleId(101L);
        query.setCompanyUserId(companyUserId);
        List<SysUser> ministerList = userService.selectUserList(query);
        return success(ministerList);
    }

    /**
     * 根据公司ID获取公司下的所有用户（用于选择上级）
     */
//    @PreAuthorize("@ss.hasPermi('system:user:list')")
    @GetMapping("/companyUserList/{companyUserId}")
    public AjaxResult getCompanyUserList(@PathVariable("companyUserId") Long companyUserId)
    {
        // 查询指定公司下的所有用户
        SysUser query = new SysUser();
        query.setCompanyUserId(companyUserId);
        List<SysUser> userList = userService.selectUserList(query);
        return success(userList);
    }

    /**
     * 根据角色ID获取用户列表（用于通话分析筛选）
     * @param roleId 角色ID (103=子管理员, 102=公司管理员, 101=部长, 2=业务员)
     * @param subAdminUserId 子管理员ID（可选）
     * @param companyUserId 公司管理员ID（可选）
     * @param parentUserId 上级用户ID（可选，用于查询部长下的业务员）
     */
    @GetMapping("/roleUserList/{roleId}")
    public AjaxResult getRoleUserList(
            @PathVariable("roleId") Long roleId,
            @RequestParam(required = false) Long subAdminUserId,
            @RequestParam(required = false) Long companyUserId,
            @RequestParam(required = false) Long parentUserId)
    {
        SysUser query = new SysUser();
        query.setRoleId(roleId);

        // 根据传入的参数进行过滤
        if (subAdminUserId != null) {
            query.setSubAdminUserId(subAdminUserId);
        }
        if (companyUserId != null) {
            query.setCompanyUserId(companyUserId);
        }
        if (parentUserId != null) {
            query.setParentUserId(parentUserId);
        }

        List<SysUser> userList = userService.selectUserList(query);
        return success(userList);
    }
}
