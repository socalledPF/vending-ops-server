package com.ruoyi.vending.config;

import java.util.List;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.ISysConfigService;

/**
 * 替换初始化脚本里公开的默认密码。
 *
 * 在 Web 端口打开之前执行；仍在使用默认密码、又没有配置新密码时，应用拒绝启动。
 * 已经改过的密码不会被覆盖。
 */
@Component
@Profile("prod")
public class InitialPasswordGuard implements InitializingBean
{
    static final String INIT_PASSWORD_KEY = "sys.user.initPassword";

    /** 初始化脚本里两个账号的密码，以及新建用户的初始密码 */
    static final List<String> PUBLIC_PASSWORDS = List.of("admin123", "123456");

    /** 上限与 RuoYi 登录时的校验一致，更长的密码无法登录 */
    static final int MIN_LENGTH = 10;
    static final int MAX_LENGTH = 20;

    private final SysUserMapper userMapper;
    private final ISysConfigService configService;
    private final String adminPassword;
    private final String userPassword;

    public InitialPasswordGuard(SysUserMapper userMapper, ISysConfigService configService,
            @Value("${vending.admin-password:}") String adminPassword,
            @Value("${vending.user-password:}") String userPassword)
    {
        this.userMapper = userMapper;
        this.configService = configService;
        this.adminPassword = adminPassword;
        this.userPassword = userPassword;
    }

    @Override
    public void afterPropertiesSet()
    {
        replaceAccount("admin", adminPassword, "VENDING_ADMIN_PASSWORD");
        replaceAccount("ry", userPassword, "VENDING_USER_PASSWORD");
        replaceInitPassword();
    }

    private void replaceAccount(String userName, String password, String variable)
    {
        SysUser user = userMapper.selectUserByUserName(userName);
        if (user == null || PUBLIC_PASSWORDS.stream().noneMatch(p -> SecurityUtils.matchesPassword(p, user.getPassword())))
        {
            return;
        }
        userMapper.resetUserPwd(user.getUserId(), SecurityUtils.encryptPassword(checked(password, variable)));
    }

    private void replaceInitPassword()
    {
        SysConfig query = new SysConfig();
        query.setConfigKey(INIT_PASSWORD_KEY);
        for (SysConfig config : configService.selectConfigList(query))
        {
            if (INIT_PASSWORD_KEY.equals(config.getConfigKey()) && PUBLIC_PASSWORDS.contains(config.getConfigValue()))
            {
                config.setConfigValue(checked(userPassword, "VENDING_USER_PASSWORD"));
                configService.updateConfig(config);
            }
        }
    }

    private static String checked(String password, String variable)
    {
        if (StringUtils.isBlank(password) || password.length() < MIN_LENGTH || password.length() > MAX_LENGTH)
        {
            throw new IllegalStateException("数据库仍在使用公开的默认密码。请把环境变量 " + variable + " 设为 "
                    + MIN_LENGTH + " 到 " + MAX_LENGTH + " 个字符的新密码后再启动。");
        }
        return password;
    }
}
