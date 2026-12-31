package com.ruoyi.vending.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.ISysConfigService;

class InitialPasswordGuardTest
{
    private static final String ADMIN = "admin-new-pass";
    private static final String USER = "user-new-pass";

    private final SysUserMapper userMapper = mock(SysUserMapper.class);
    private final ISysConfigService configService = mock(ISysConfigService.class);

    @BeforeEach
    void seededDatabase()
    {
        user(1L, "admin", "admin123");
        user(2L, "ry", "admin123");
        initPassword("123456");
    }

    @Test
    void replacesEveryPublicPassword()
    {
        run(ADMIN, USER);

        assertThat(SecurityUtils.matchesPassword(ADMIN, savedPassword(1L))).isTrue();
        assertThat(SecurityUtils.matchesPassword(USER, savedPassword(2L))).isTrue();
        ArgumentCaptor<SysConfig> config = ArgumentCaptor.forClass(SysConfig.class);
        verify(configService).updateConfig(config.capture());
        assertThat(config.getValue().getConfigValue()).isEqualTo(USER);
    }

    @Test
    void keepsPasswordsThatWereAlreadyChanged()
    {
        user(1L, "admin", "chosen-by-hand");
        user(2L, "ry", "chosen-by-hand");
        initPassword("chosen-by-hand");

        run("", "");

        verify(userMapper, never()).resetUserPwd(anyLong(), anyString());
        verify(configService, never()).updateConfig(any());
    }

    @Test
    void refusesToStartWithoutUsablePasswords()
    {
        assertThatThrownBy(() -> run("", USER)).hasMessageContaining("VENDING_ADMIN_PASSWORD");
        assertThatThrownBy(() -> run("admin123", USER)).hasMessageContaining("VENDING_ADMIN_PASSWORD");
        assertThatThrownBy(() -> run("a".repeat(21), USER)).hasMessageContaining("VENDING_ADMIN_PASSWORD");
        verify(userMapper, never()).resetUserPwd(eq(1L), anyString());
        assertThatThrownBy(() -> run(ADMIN, " ")).hasMessageContaining("VENDING_USER_PASSWORD");
    }

    private void run(String adminPassword, String userPassword)
    {
        new InitialPasswordGuard(userMapper, configService, adminPassword, userPassword).afterPropertiesSet();
    }

    private void user(Long id, String name, String password)
    {
        SysUser user = new SysUser(id);
        user.setUserName(name);
        user.setPassword(SecurityUtils.encryptPassword(password));
        when(userMapper.selectUserByUserName(name)).thenReturn(user);
    }

    private void initPassword(String value)
    {
        SysConfig config = new SysConfig();
        config.setConfigId(2L);
        config.setConfigKey(InitialPasswordGuard.INIT_PASSWORD_KEY);
        config.setConfigValue(value);
        when(configService.selectConfigList(any())).thenReturn(List.of(config));
    }

    private String savedPassword(Long id)
    {
        ArgumentCaptor<String> password = ArgumentCaptor.forClass(String.class);
        verify(userMapper).resetUserPwd(eq(id), password.capture());
        return password.getValue();
    }
}
