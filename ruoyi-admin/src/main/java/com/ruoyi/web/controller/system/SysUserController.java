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

    /**
     * 获取用户列表
     */
    @PreAuthorize("@ss.hasPermi('system:user:list')")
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

            if (isSubAdmin)
            {
                // 子管理员：查看subAdminUserId = 当前用户ID的所有用户
                user.setSubAdminUserId(currentUserId);
            }
            else if (isCompanyManager)
            {
                // 公司管理员：查看自己公司下的所有用户（companyUserId = 当前用户ID）
                user.setCompanyUserId(currentUserId);
            }
            else
            {
                // 部长或业务员：查看自己所属公司下的所有用户
                if (currentUser.getCompanyUserId() != null)
                {
                    user.setCompanyUserId(currentUser.getCompanyUserId());
                }
                else
                {
                    // 如果没有所属公司，只能看到自己
                    user.setUserId(currentUserId);
                }
            }
        }
        startPage();
        List<SysUser> list = userService.selectUserList(user);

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
    @PreAuthorize("@ss.hasPermi('system:user:export')")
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

            if (isSubAdmin)
            {
                // 子管理员：导出subAdminUserId = 当前用户ID的所有用户
                user.setSubAdminUserId(currentUserId);
            }
            else if (isCompanyManager)
            {
                // 公司管理员：导出自己公司下的所有用户
                user.setCompanyUserId(currentUserId);
            }
            else
            {
                // 部长或业务员：导出自己所属公司下的所有用户
                if (currentUser.getCompanyUserId() != null)
                {
                    user.setCompanyUserId(currentUser.getCompanyUserId());
                }
                else
                {
                    // 如果没有所属公司，只能导出自己
                    user.setUserId(currentUserId);
                }
            }
        }

        List<SysUser> list = userService.selectUserList(user);
        ExcelUtil<SysUser> util = new ExcelUtil<SysUser>(SysUser.class);
        util.exportExcel(response, list, "用户数据");
    }

    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('system:user:import')")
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
    @PreAuthorize("@ss.hasPermi('system:user:query')")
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

        List<SysRole> roles = roleService.selectRoleAll();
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

        ajax.put("roles", filteredRoles);
        ajax.put("posts", postService.selectPostAll());
        return ajax;
    }

    /**
     * 新增用户
     */
    @PreAuthorize("@ss.hasPermi('system:user:add')")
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

        // 根据当前用户角色自动设置subAdminUserId和companyUserId
        if (isAdmin)
        {
            // 超级管理员新增用户
            if (isNewUserSubAdmin || isNewUserCompanyManager)
            {
                // 新增子管理员或公司管理员：subAdminUserId和companyUserId都为null
                user.setSubAdminUserId(null);
                user.setCompanyUserId(null);
                // 不再强制清空parentUserId，允许公司管理员选择子管理员作为上级
            }
            else if (isNewUserMinister)
            {
                // 新增部长：需要选择所属公司管理员
                if (user.getCompanyUserId() == null)
                {
                    return error("新增用户'" + user.getUserName() + "'失败，部长角色必须选择所属公司管理员");
                }
                user.setSubAdminUserId(null);
                // 不再强制清空parentUserId，允许部长选择上级

                // 检查公司管理员的人数限制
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
            else if (isNewUserSalesman)
            {
                // 新增业务员：需要选择所属公司
                if (user.getCompanyUserId() == null)
                {
                    return error("新增用户'" + user.getUserName() + "'失败，业务员角色必须选择所属公司");
                }
                user.setSubAdminUserId(null);

                // 检查公司管理员的人数限制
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
        else if (isSubAdmin)
        {
            // 子管理员新增用户：所有新增用户的subAdminUserId都设为当前子管理员ID
            user.setSubAdminUserId(currentUserId);

            if (isNewUserCompanyManager)
            {
                // 新增公司管理员
                user.setCompanyUserId(null);
                user.setParentUserId(null);
            }
            else if (isNewUserMinister)
            {
                // 新增部长：需要选择所属公司管理员
                if (user.getCompanyUserId() == null)
                {
                    return error("新增用户'" + user.getUserName() + "'失败，部长角色必须选择所属公司管理员");
                }
                user.setParentUserId(null);

                // 检查公司管理员的人数限制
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
            else if (isNewUserSalesman)
            {
                // 新增业务员：需要选择所属公司
                if (user.getCompanyUserId() == null)
                {
                    return error("新增用户'" + user.getUserName() + "'失败，业务员角色必须选择所属公司");
                }

                // 检查公司管理员的人数限制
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
        else if (isCompanyManager)
        {
            // 公司管理员新增用户：继承subAdminUserId，设置companyUserId为当前用户ID
            user.setSubAdminUserId(currentUser.getSubAdminUserId());
            user.setCompanyUserId(currentUserId);

            if (isNewUserMinister)
            {
                // 新增部长
                user.setParentUserId(null);
            }
            else if (isNewUserSalesman)
            {
                // 新增业务员：上级为可选项
                // 不强制要求选择上级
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
            // 部长新增用户：只能新增业务员，继承subAdminUserId和companyUserId
            if (!isNewUserSalesman)
            {
                return error("新增用户'" + user.getUserName() + "'失败，部长只能新增业务员");
            }

            user.setSubAdminUserId(currentUser.getSubAdminUserId());
            user.setCompanyUserId(currentUser.getCompanyUserId());
            user.setParentUserId(currentUserId); // 上级设为当前部长

            // 检查公司管理员的人数限制
            if (currentUser.getCompanyUserId() != null)
            {
                SysUser companyUser = userService.selectUserById(currentUser.getCompanyUserId());
                if (companyUser != null && companyUser.getMaxUserCount() != null && companyUser.getMaxUserCount() > 0)
                {
                    SysUser queryUser = new SysUser();
                    queryUser.setCompanyUserId(currentUser.getCompanyUserId());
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
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SysUser user)
    {
        userService.checkUserAllowed(user);
        userService.checkUserDataScope(user.getUserId());
        roleService.checkRoleDataScope(user.getRoleIds());

        // 检查角色
        Long[] roleIds = user.getRoleIds();
        boolean isCompanyManager = false;
        boolean isMinister = false;
        boolean isSalesman = false;

        if (roleIds != null && roleIds.length > 0)
        {
            for (Long roleId : roleIds)
            {
                if (roleId == 102L) // 公司管理员
                {
                    isCompanyManager = true;
                    break;
                }
                else if (roleId == 101L) // 部长
                {
                    isMinister = true;
                    break;
                }
                else if (roleId == 2L) // 业务员
                {
                    isSalesman = true;
                    break;
                }
            }
        }

        // 根据角色设置公司和上级关系
        if (isCompanyManager)
        {
            // 公司管理员：清空companyUserId，但保留parentUserId（可以选择子管理员作为上级）
            user.setCompanyUserId(null);
            // 不再强制清空parentUserId，允许公司管理员选择子管理员作为上级
        }
        else if (isMinister)
        {
            // 部长：必须选择所属公司
//            if (user.getCompanyUserId() == null)
//            {
//                return error("修改用户'" + user.getUserName() + "'失败，部长角色必须选择所属公司");
//            }

            SysUser companyUser = userService.selectUserById(user.getCompanyUserId());
            if (companyUser == null)
            {
                return error("修改用户'" + user.getUserName() + "'失败，所属公司用户不存在");
            }

            // 不再强制清空parentUserId，允许部长选择上级（公司管理员或其他部长）
        }
        else if (isSalesman)
        {
            // 业务员：必须选择所属公司和上级
            if (user.getCompanyUserId() == null)
            {
                return error("修改用户'" + user.getUserName() + "'失败，业务员角色必须选择所属公司");
            }
//            if (user.getParentUserId() == null)
//            {
//                return error("修改用户'" + user.getUserName() + "'失败，业务员角色必须选择上级");
//            }

//            SysUser parentUser = userService.selectUserById(user.getParentUserId());
//            if (parentUser == null)
//            {
//                return error("修改用户'" + user.getUserName() + "'失败，上级用户不存在");
//            }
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
    @PreAuthorize("@ss.hasPermi('system:user:remove')")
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
    @PreAuthorize("@ss.hasPermi('system:user:resetPwd')")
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
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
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
    @PreAuthorize("@ss.hasPermi('system:user:query')")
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
    @PreAuthorize("@ss.hasPermi('system:user:edit')")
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
    @PreAuthorize("@ss.hasPermi('system:user:list')")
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
    @PreAuthorize("@ss.hasPermi('system:user:list')")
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
    @PreAuthorize("@ss.hasPermi('system:user:list')")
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
    @PreAuthorize("@ss.hasPermi('system:user:list')")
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
    @PreAuthorize("@ss.hasPermi('system:user:list')")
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
