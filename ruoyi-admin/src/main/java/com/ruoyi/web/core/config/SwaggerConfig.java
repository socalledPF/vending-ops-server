package com.ruoyi.web.core.config;

import java.lang.annotation.Annotation;
import java.util.List;
import org.springdoc.core.customizers.PropertyCustomizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.config.RuoYiConfig;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.servers.ServerVariable;
import io.swagger.v3.oas.models.servers.ServerVariables;

/**
 * 接口文档的标题、地址与登录方式；各接口的细节见 ApiDocCustomizer
 * 
 * @author ruoyi
 */
@Configuration
public class SwaggerConfig
{
    /** 系统基础配置 */
    @Autowired
    private RuoYiConfig ruoyiConfig;

    @Bean
    public OpenAPI customOpenApi()
    {
        return new OpenAPI()
            .info(getApiInfo())
            .externalDocs(new ExternalDocumentation().description("使用说明：接入、登录、业务规则与共用约定")
                .url("https://github.com/socalledPF/vending-ops-server/blob/main/docs/api.md"))
            .servers(List.of(
                new Server().url("http://localhost:8080").description("用 Docker Compose 启动后的本机地址"),
                new Server().url("https://{host}/api").description("部署到服务器后的地址，只对允许的来源开放").variables(
                    new ServerVariables().addServerVariable("host", new ServerVariable()._default("example.com").description(".env 里的 SITE_ADDRESS")))))
            .components(new Components().addSecuritySchemes("token", securityScheme()))
            .addSecurityItem(new SecurityRequirement().addList("token"));
    }

    /** 实际的日期格式不是 RFC 3339，用示例标出 */
    @Bean
    public PropertyCustomizer dateFormatExample()
    {
        return (property, type) -> {
            Annotation[] annotations = type.getCtxAnnotations();
            for (Annotation annotation : annotations == null ? new Annotation[0] : annotations)
            {
                if (annotation instanceof JsonFormat format)
                {
                    property.setExample("2026-01-31 18:00:00".substring(0, format.pattern().length()));
                }
            }
            return property;
        };
    }

    private SecurityScheme securityScheme()
    {
        return new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").description("登录接口返回的 token");
    }

    private Info getApiInfo()
    {
        return new Info()
            .title("智能售货柜运营接口")
            .description("基于 RuoYi-Vue " + ruoyiConfig.getVersion() + " 的示例后端，业务与数据均为虚构。\n\n"
                + "HTTP 状态码总是 200，结果看返回内容里的 code；日期为北京时间，格式 yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss。")
            .version(ruoyiConfig.getVersion());
    }
}
