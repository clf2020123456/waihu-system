package com.ruoyi.framework.web.service;

import java.util.Date;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.UserStatus;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.MessageUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysUserService;

/**
 * 用户验证处理
 *
 * @author ruoyi
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService
{
    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Autowired
    private ISysUserService userService;
    
    @Autowired
    private SysPasswordService passwordService;

    @Autowired
    private SysPermissionService permissionService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        SysUser user = userService.selectUserByUserName(username);
        if (StringUtils.isNull(user))
        {
            log.info("登录用户：{} 不存在.", username);
            throw new ServiceException(MessageUtils.message("user.not.exists"));
        }
        else if (UserStatus.DELETED.getCode().equals(user.getDelFlag()))
        {
            log.info("登录用户：{} 已被删除.", username);
            throw new ServiceException(MessageUtils.message("user.password.delete"));
        }
        else if (UserStatus.DISABLE.getCode().equals(user.getStatus()))
        {
            log.info("登录用户：{} 已被停用.", username);
            throw new ServiceException(MessageUtils.message("user.blocked"));
        }

        passwordService.validate(user);

        LoginUser loginUser = createLoginUser(user);
        
        // 检查账号到期状态并设置警告信息
        String expiryWarning = checkAccountExpiry(user);
        loginUser.setExpiryWarning(expiryWarning);

        return loginUser;
    }

    /**
     * 检查账号到期状态
     * 
     * @param user 用户信息
     * @return 到期警告信息，如果没有警告则返回null
     */
    private String checkAccountExpiry(SysUser user)
    {
        SysUser companyUser = null;
        
        // 如果是公司管理员，检查自己的到期时间
        if (user.getCompanyUserId() == null)
        {
            // 查询该用户是否有角色102（公司管理员）
            companyUser = user;
        }
        else
        {
            // 如果有所属公司，查询公司管理员信息
            companyUser = userService.selectUserById(user.getCompanyUserId());
        }
        
        // 检查公司管理员的到期时间
        if (companyUser != null && companyUser.getExpiryDate() != null)
        {
            Date now = new Date();
            Date expiryDate = companyUser.getExpiryDate();
            
            // 如果已经到期，抛出异常不允许登录
            if (now.after(expiryDate))
            {
                log.info("登录用户：{} 所属公司账号已到期.", user.getUserName());
                throw new ServiceException("账号已到期，请联系管理员续费");
            }
            
            // 计算剩余天数
            long diffInMillies = expiryDate.getTime() - now.getTime();
            long diffInDays = diffInMillies / (1000 * 60 * 60 * 24);
            
            // 如果剩余天数小于等于7天，返回警告信息
            if (diffInDays <= 7)
            {
                log.info("登录用户：{} 所属公司账号还有{}天到期.", user.getUserName(), diffInDays);
                return "您的账号还有" + diffInDays + "天到期，请及时联系管理员续费";
            }
        }
        
        return null;
    }

    public LoginUser createLoginUser(SysUser user)
    {
        return new LoginUser(user.getUserId(), user.getDeptId(), user, permissionService.getMenuPermission(user));
    }
}
