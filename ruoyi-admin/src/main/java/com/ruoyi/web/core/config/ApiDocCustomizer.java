package com.ruoyi.web.core.config;

import static java.util.Map.entry;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springdoc.core.customizers.GlobalOperationComponentsCustomizer;
import org.springdoc.core.utils.SpringDocAnnotationsUtils;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.TreeSelect;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.domain.entity.SysDictType;
import com.ruoyi.common.core.domain.entity.SysMenu;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.domain.SysNotice;
import com.ruoyi.system.domain.SysPost;
import com.ruoyi.system.domain.vo.RouterVo;
import com.ruoyi.vending.domain.Cabinet;
import com.ruoyi.vending.domain.Inspector;
import com.ruoyi.vending.domain.Photo;
import com.ruoyi.vending.domain.Recognition;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.SpecVersion;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;

/**
 * 补全接口文档里无法从方法签名得到的内容：查询条件、返回内容、所需权限、文件的收发格式。
 *
 * 接口与字段的说明仍写在 Java 注释里。查询条件以 Mapper 的 SQL 为准，返回内容以控制器的代码为准，
 * 两张表由 scripts/smoke.py 用真实请求核对。
 */
@Component
public class ApiDocCustomizer implements GlobalOperationComponentsCustomizer, GlobalOpenApiCustomizer
{
    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private static final Pattern PERMISSION = Pattern.compile("hasPermi\\('([^']+)'\\)");

    private static final List<String> ANONYMOUS = List.of("SysLoginController.login", "CaptchaController.getCode");

    /**
     * 列表与导出支持的查询条件，按参数的类型查找，个别接口按方法查找。
     * ~ 包含即匹配，.. 是 params[beginX] 与 params[endX] 的范围，! 必填，其余为完全匹配。
     */
    private static final Map<String, String> FILTERS = Map.ofEntries(
            entry("Cabinet", "cabinetCode~ cabinetName~ cabinetType areaName status validUntil.."),
            entry("Inspector", "inspectorCode~ inspectorName~ phone~ areaName status"),
            entry("Photo", "cabinetCode~ reviewStatus shotTime.. fillRate.. confidence.."),
            entry("Recognition", "cabinetType"),
            entry("SysUser", "userId userName~ phonenumber~ status deptId createTime.."),
            entry("SysRole", "roleId roleName~ roleKey~ status createTime.."),
            entry("SysPost", "postCode~ postName~ status"),
            entry("SysDictType", "dictName~ dictType~ status createTime.."),
            entry("SysDictData", "dictType dictLabel~ status"),
            entry("SysConfig", "configName~ configKey~ configType createTime.."),
            entry("SysNotice", "noticeTitle~ noticeType createBy~"),
            entry("SysMenu", "menuName~ visible status"),
            entry("SysDept", "deptId parentId deptName~ status"),
            entry("SysRoleController.allocatedList", "roleId! userName~ phonenumber~"),
            entry("SysRoleController.unallocatedList", "roleId! userName~ phonenumber~"));

    /** 返回内容里 code 与 msg 以外的字段；没有列出的接口只返回 code 与 msg */
    private static final Map<String, List<Field>> RESULTS = Map.ofEntries(
            entry("CabinetController.getInfo", one(Cabinet.class)),
            entry("InspectorController.getInfo", one(Inspector.class)),
            entry("PhotoController.getInfo", one(Photo.class)),
            entry("RecognitionController.getInfo", one(Recognition.class)),
            entry("SysUserController.getInfo", List.of(
                    new Field("data?", SysUser.class, "用户；路径里没有用户ID时不返回"),
                    new Field("postIds?", Long[].class, "用户现有的岗位ID；路径里没有用户ID时不返回"),
                    new Field("roleIds?", Long[].class, "用户现有的角色ID；路径里没有用户ID时不返回"),
                    new Field("posts", SysPost[].class, "可选的岗位"),
                    new Field("roles", SysRole[].class, "可选的角色"))),
            entry("SysUserController.authRole", List.of(
                    new Field("user", SysUser.class, "用户"),
                    new Field("roles", SysRole[].class, "可选的角色，flag 为 true 的是现有角色"))),
            entry("SysUserController.deptTree", list(TreeSelect.class)),
            entry("SysProfileController.profile", List.of(
                    new Field("data", SysUser.class, "当前用户"),
                    new Field("roleGroup", String.class, "角色名称，多个用逗号分隔"),
                    new Field("postGroup", String.class, "岗位名称，多个用逗号分隔"))),
            entry("SysProfileController.avatar", List.of(new Field("imgUrl", String.class, "头像路径"))),
            entry("SysRoleController.getInfo", one(SysRole.class)),
            entry("SysRoleController.optionselect", list(SysRole.class)),
            entry("SysRoleController.deptTree", List.of(
                    new Field("checkedKeys", Long[].class, "角色已有数据权限的部门ID"),
                    new Field("depts", TreeSelect[].class, "部门树"))),
            entry("SysPostController.getInfo", one(SysPost.class)),
            entry("SysPostController.optionselect", list(SysPost.class)),
            entry("SysMenuController.getInfo", one(SysMenu.class)),
            entry("SysMenuController.list", list(SysMenu.class)),
            entry("SysMenuController.treeselect", list(TreeSelect.class)),
            entry("SysMenuController.roleMenuTreeselect", List.of(
                    new Field("checkedKeys", Long[].class, "角色已有的菜单ID"),
                    new Field("menus", TreeSelect[].class, "菜单树"))),
            entry("SysDeptController.getInfo", one(SysDept.class)),
            entry("SysDeptController.list", list(SysDept.class)),
            entry("SysDeptController.excludeChild", list(SysDept.class)),
            entry("SysDictTypeController.getInfo", one(SysDictType.class)),
            entry("SysDictTypeController.optionselect", list(SysDictType.class)),
            entry("SysDictDataController.getInfo", one(SysDictData.class)),
            entry("SysDictDataController.dictType", list(SysDictData.class)),
            entry("SysConfigController.getInfo", one(SysConfig.class)),
            entry("SysNoticeController.getInfo", one(SysNotice.class)),
            entry("SysNoticeController.listTop", List.of(
                    new Field("data", SysNotice[].class, "公告，isRead 表示当前用户是否已读"),
                    new Field("unreadCount", Long.class, "其中未读的条数"))),
            entry("CaptchaController.getCode", List.of(
                    new Field("captchaEnabled", Boolean.class, "是否开启验证码；关闭时不返回另外两个字段"),
                    new Field("uuid?", String.class, "验证码标识，登录时原样传回"),
                    new Field("img?", String.class, "JPG 图片的 Base64，不带 data: 前缀"))),
            entry("SysLoginController.login", List.of(new Field("token", String.class, "令牌，放在请求头 Authorization: Bearer 之后"))),
            entry("SysLoginController.getInfo", List.of(
                    new Field("user", SysUser.class, "当前用户"),
                    new Field("roles", String[].class, "角色的权限字符"),
                    new Field("permissions", String[].class, "权限标识，*:*:* 表示全部"),
                    new Field("isDefaultModifyPwd", Boolean.class, "是否应提醒修改初始密码"),
                    new Field("isPasswordExpired", Boolean.class, "密码是否已过期"))),
            entry("SysLoginController.getRouters", list(RouterVo.class)),
            entry("CommonController.uploadFile", List.of(
                    new Field("fileName", String.class, "文件路径，以 /profile/ 开头；业务字段保存这个值"),
                    new Field("url", String.class, "后端按收到的请求拼出的完整地址，经过代理时可能无法访问"),
                    new Field("newFileName", String.class, "保存后的文件名"),
                    new Field("originalFilename", String.class, "原文件名"))),
            entry("CommonController.uploadFiles", List.of(
                    new Field("fileNames", String.class, "各文件的路径，用逗号分隔"),
                    new Field("urls", String.class, "各文件的完整地址，用逗号分隔"),
                    new Field("newFileNames", String.class, "保存后的文件名，用逗号分隔"),
                    new Field("originalFilenames", String.class, "原文件名，用逗号分隔"))));

    /** 以 Map 接收的请求体里的字段，都是必填的字符串 */
    private static final Map<String, List<String>> BODIES = Map.of(
            "SysProfileController.updatePwd", List.of("oldPassword", "newPassword"),
            "SysDeptController.updateSort", List.of("deptIds", "orderNums"),
            "SysMenuController.updateSort", List.of("menuIds", "orderNums"));

    /** 不对应实体字段的参数 */
    private static final Map<String, String> PARAMETERS = Map.ofEntries(
            entry("file", "文件，不超过 10 MB"),
            entry("files", "多个文件，每个不超过 10 MB，合计不超过 20 MB"),
            entry("avatarfile", "头像图片"),
            entry("updateSupport", "已存在的记录是否更新；不传为 false，这些行会导入失败"),
            entry("fileName", "文件名"),
            entry("delete", "下载后是否删除文件"),
            entry("resource", "上传接口返回的 fileName"),
            entry("ids", "公告ID，多个用逗号分隔"),
            entry("oldPassword", "旧密码"),
            entry("newPassword", "新密码"),
            entry("deptIds", "部门ID，多个用逗号分隔"),
            entry("menuIds", "菜单ID，多个用逗号分隔"),
            entry("orderNums", "显示顺序，与前面的 ID 一一对应，用逗号分隔"));

    /** 名称以 ? 结尾表示不一定返回 */
    private record Field(String name, Class<?> type, String description)
    {
    }

    private static List<Field> one(Class<?> type)
    {
        return List.of(new Field("data?", type, "记录不存在时不返回"));
    }

    private static List<Field> list(Class<?> type)
    {
        return List.of(new Field("data", type.arrayType(), null));
    }

    @Override
    public Operation customize(Operation operation, HandlerMethod handler)
    {
        return operation;
    }

    @Override
    public Operation customize(Operation operation, Components components, HandlerMethod handler)
    {
        Method method = handler.getMethod();
        String controller = handler.getBeanType().getSimpleName();
        String key = controller + "." + method.getName();
        // 默认的 list_3、getInfo_2 会随接口的增减变化
        operation.setOperationId(StringUtils.uncapitalize(controller.replace("Controller", "")) + StringUtils.capitalize(method.getName()));
        describeAccess(operation, method, key);
        describeQuery(operation, components, method, key);
        describeBody(operation, method, key);
        describeResult(operation, components, method, key);
        return operation;
    }

    @Override
    public void customise(OpenAPI api)
    {
        if (api.getPaths().containsKey("/login"))
        {
            // 由 Spring Security 的过滤器处理，没有对应的控制器
            api.path("/logout", new PathItem().post(new Operation().operationId("logout").summary("退出登录")
                    .description("令牌立即失效。没有登录时同样返回成功。").addTagsItem("sys-login-controller")
                    .responses(responses(MediaType.APPLICATION_JSON_VALUE, new Schema<>().$ref("AjaxResult")))));
        }
        // 默认生成的是 isSuccess() 等方法，而不是实际返回的字段
        api.getComponents().addSchemas("AjaxResult", result(api.getComponents(), List.of()).description("只有结果、没有数据的返回内容"));
        Map<String, Schema> schemas = api.getComponents().getSchemas();
        schemas.remove("TableDataInfo");
        api.getPaths().values().stream().flatMap(path -> path.readOperations().stream())
                .filter(operation -> operation.getParameters() != null)
                .flatMap(operation -> operation.getParameters().stream())
                .filter(parameter -> parameter.getDescription() == null)
                .forEach(parameter -> parameter.setDescription(descriptionOf(parameter.getName(), schemas.values())));
    }

    private static void describeAccess(Operation operation, Method method, String key)
    {
        PreAuthorize rule = method.getAnnotation(PreAuthorize.class);
        Matcher permission = PERMISSION.matcher(rule == null ? "" : rule.value());
        String access = "登录后即可访问。";
        if (ANONYMOUS.contains(key))
        {
            operation.setSecurity(List.of());
            access = "不需要登录。";
        }
        else if (permission.find())
        {
            operation.addExtension("x-permission", permission.group(1));
            access = "需要权限 `" + permission.group(1) + "`。";
        }
        // Java 注释里 <p> 之前是标题，之后是补充说明
        String comment = Objects.toString(operation.getDescription(), "");
        String details = comment.contains("<p>") ? comment.substring(comment.indexOf("<p>") + 3).strip() + "\n\n" : "";
        operation.setDescription(details.replaceAll("\\s*<p>\\s*", "\n\n") + access);
        operation.setSummary(operation.getSummary() == null ? null : operation.getSummary().strip());
    }

    private static void describeQuery(Operation operation, Components components, Method method, String key)
    {
        List<Parameter> query = new ArrayList<>();
        for (java.lang.reflect.Parameter argument : method.getParameters())
        {
            String filters = FILTERS.getOrDefault(key, FILTERS.get(argument.getType().getSimpleName()));
            if (filters == null || argument.isAnnotationPresent(RequestBody.class))
            {
                continue;
            }
            operation.getParameters().removeIf(parameter -> argument.getName().equals(parameter.getName()));
            schemaOf(argument.getType(), components);
            Map<String, Schema> fields = components.getSchemas().get(argument.getType().getSimpleName()).getProperties();
            for (String filter : filters.split(" "))
            {
                query.addAll(filter(filter, fields));
            }
        }
        if (method.isAnnotationPresent(PostMapping.class))
        {
            if (!query.isEmpty())
            {
                Schema<?> form = schema("object");
                query.forEach(parameter -> form.addProperty(parameter.getName(), parameter.getSchema().description(parameter.getDescription())));
                operation.setRequestBody(body(MediaType.APPLICATION_FORM_URLENCODED_VALUE, form).required(false));
            }
            return;
        }
        if (method.getReturnType() == TableDataInfo.class)
        {
            query.add(query("pageNum", schema("integer").example(1), "页码，从 1 开始，不传为 1；超过最后一页时返回最后一页"));
            query.add(query("pageSize", schema("integer").example(10), "每页条数，不传为 10"));
            query.add(query("orderByColumn", schema("string"), "排序字段，写返回内容里的字段名；字段不存在时返回 500"));
            Schema<Object> order = schema("string");
            order.setEnum(List.of("asc", "desc", "ascending", "descending"));
            query.add(query("isAsc", order, "排序方向，不传为 asc"));
        }
        query.forEach(operation::addParametersItem);
    }

    private static List<Parameter> filter(String filter, Map<String, Schema> fields)
    {
        String name = filter.replaceAll("\\W+$", "");
        Schema<?> field = fields.get(name);
        String label = Objects.toString(field.getDescription(), name);
        if (!filter.endsWith(".."))
        {
            return List.of(query(name, like(field), label + (filter.endsWith("~") ? "，包含即匹配" : "")).required(filter.endsWith("!")));
        }
        // 上游的模块按创建时间筛选时，参数固定叫 beginTime 与 endTime，可以只传一个
        boolean created = name.equals("createTime");
        String suffix = created ? "Time" : StringUtils.capitalize(name);
        String begin = "params[begin" + suffix + "]";
        String end = "params[end" + suffix + "]";
        return List.of(
                query(begin, like(field), label + "的起始值（含）" + (created ? "，按天比较" : "，与 " + end + " 同时传才生效")),
                query(end, like(field), label + "的结束值（含）" + (created ? "，按天比较" : "，与 " + begin + " 同时传才生效")));
    }

    private static void describeBody(Operation operation, Method method, String key)
    {
        if (BODIES.containsKey(key))
        {
            Schema<?> body = schema("object");
            BODIES.get(key).forEach(name -> body.addProperty(name, schema("string").description(PARAMETERS.get(name))));
            body.setRequired(BODIES.get(key));
            operation.setRequestBody(body(MediaType.APPLICATION_JSON_VALUE, body).required(true));
            return;
        }
        Schema<?> form = schema("object");
        for (java.lang.reflect.Parameter argument : method.getParameters())
        {
            RequestParam named = argument.getAnnotation(RequestParam.class);
            String name = named == null || named.value().isEmpty() ? argument.getName() : named.value();
            if (argument.getType() == MultipartFile.class)
            {
                form.addProperty(name, file().description(PARAMETERS.get(name)));
                form.addRequiredItem(name);
            }
            else if (argument.getParameterizedType().getTypeName().contains(MultipartFile.class.getName()))
            {
                form.addProperty(name, schema("array").items(file()).description(PARAMETERS.get(name)));
                form.addRequiredItem(name);
            }
            else if (argument.getType() == boolean.class)
            {
                form.addProperty(name, schema("boolean").description(PARAMETERS.get(name)));
            }
        }
        if (form.getRequired() != null)
        {
            operation.setParameters(null);
            operation.setRequestBody(body(MediaType.MULTIPART_FORM_DATA_VALUE, form).required(true));
        }
    }

    private static void describeResult(Operation operation, Components components, Method method, String key)
    {
        Class<?> type = method.getReturnType();
        if (type == TableDataInfo.class)
        {
            // 列表返回的类型与查询条件的类型相同
            operation.setResponses(responses(MediaType.APPLICATION_JSON_VALUE, result(components, List.of(
                    new Field("total", Long.class, "总条数"),
                    new Field("rows", method.getParameterTypes()[0].arrayType(), "当前页的记录")))));
        }
        else if (type == AjaxResult.class)
        {
            List<Field> fields = RESULTS.get(key);
            operation.setResponses(responses(MediaType.APPLICATION_JSON_VALUE,
                    fields == null ? new Schema<>().$ref("AjaxResult") : result(components, fields)));
        }
        else if (type == void.class)
        {
            operation.setResponses(responses(key.startsWith("CommonController") ? MediaType.APPLICATION_OCTET_STREAM_VALUE : XLSX, file()));
        }
    }

    private static Schema<?> result(Components components, List<Field> fields)
    {
        Map<String, Schema> properties = new LinkedHashMap<>();
        properties.put("code", schema("integer").example(200)
                .description("200 成功；401 没有登录或登录已过期；403 没有权限；500 校验或业务错误；601 警告"));
        properties.put("msg", schema("string").description("提示信息，code 不是 200 时直接展示给用户").example("操作成功"));
        List<String> required = new ArrayList<>(properties.keySet());
        for (Field field : fields)
        {
            String name = field.name().replace("?", "");
            Schema<?> property = schemaOf(field.type(), components);
            properties.put(name, field.description() == null ? property : property.description(field.description()));
            if (name.equals(field.name()))
            {
                required.add(name);
            }
        }
        Schema<?> schema = schema("object");
        schema.setProperties(properties);
        schema.setRequired(required);
        return schema;
    }

    private static ApiResponses responses(String mediaType, Schema<?> schema)
    {
        String description = schema.getFormat() == null ? "HTTP 状态码总是 200，结果看 code"
                : "文件内容；没有登录、没有权限或出错时改为返回 JSON（AjaxResult）";
        return new ApiResponses().addApiResponse("200", new ApiResponse().description(description).content(content(mediaType, schema)));
    }

    private static io.swagger.v3.oas.models.parameters.RequestBody body(String mediaType, Schema<?> schema)
    {
        return new io.swagger.v3.oas.models.parameters.RequestBody().content(content(mediaType, schema));
    }

    private static Content content(String mediaType, Schema<?> schema)
    {
        return new Content().addMediaType(mediaType, new io.swagger.v3.oas.models.media.MediaType().schema(schema));
    }

    private static Parameter query(String name, Schema<?> schema, String description)
    {
        return new Parameter().in("query").name(name).schema(schema).description(description).required(false);
    }

    /** 路径参数等没有写说明时，借用同名字段的说明：cabinetIds 取 cabinetId 的 */
    private static String descriptionOf(String name, Collection<Schema> schemas)
    {
        if (PARAMETERS.containsKey(name))
        {
            return PARAMETERS.get(name);
        }
        if (name.endsWith("s"))
        {
            String single = descriptionOf(name.substring(0, name.length() - 1), schemas);
            return single == null ? null : single + "，多个用逗号分隔";
        }
        return schemas.stream().map(schema -> (Map<String, Schema>) schema.getProperties()).filter(Objects::nonNull)
                .map(properties -> properties.get(name)).filter(Objects::nonNull)
                .map(Schema::getDescription).filter(Objects::nonNull).findFirst().orElse(null);
    }

    /** 实体放进 components 并返回引用，基本类型直接返回 */
    private static Schema<?> schemaOf(Class<?> type, Components components)
    {
        return SpringDocAnnotationsUtils.extractSchema(components, type, null, null, SpecVersion.V31);
    }

    /** 与字段类型相同，但不带长度、必填等只用于保存的限制 */
    private static Schema<?> like(Schema<?> field)
    {
        Schema<Object> schema = schema(Objects.requireNonNullElseGet(field.getType(), () -> field.getTypes().iterator().next()));
        if (field.getExample() != null)
        {
            schema.setExample(field.getExample());
        }
        return schema;
    }

    private static Schema<?> file()
    {
        return schema("string").format("binary");
    }

    /** OpenAPI 3.1 输出的是 types，旧版本输出的是 type，两个都设置 */
    private static Schema<Object> schema(String type)
    {
        Schema<Object> schema = new Schema<>();
        schema.setType(type);
        schema.addType(type);
        return schema;
    }
}
