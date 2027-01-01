package com.ruoyi.web.controller.monitor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.alibaba.druid.stat.DruidStatManagerFacade;
import com.alibaba.druid.support.http.stat.WebAppStatManager;
import com.ruoyi.common.core.domain.AjaxResult;

/**
 * 数据监控
 * <p>Druid 控制台有自己的账号密码，不受后台的登录与权限控制，所以保持关闭，由这里读出同样的统计。
 * 字段名与 Druid 一致，不含慢 SQL 的实际参数。应用重启后重新统计。
 * 
 * @author vending-ops
 */
@RestController
@RequestMapping("/monitor/druid")
public class DruidStatController
{
    private static final String[] DATA_SOURCE = { "Name", "DbType", "DriverClassName", "InitialSize", "MinIdle",
            "MaxActive", "ActiveCount", "ActivePeak", "ActivePeakTime", "PoolingCount", "PoolingPeak",
            "PoolingPeakTime", "WaitThreadCount", "NotEmptyWaitCount", "NotEmptyWaitMillis", "LogicConnectCount",
            "LogicConnectErrorCount", "PhysicalConnectCount", "PhysicalCloseCount", "PhysicalConnectErrorCount",
            "ExecuteCount", "ErrorCount", "CommitCount", "RollbackCount" };

    private static final String[] SQL = { "ID", "SQL", "ExecuteCount", "TotalTime", "MaxTimespan", "InTransactionCount",
            "ErrorCount", "EffectedRowCount", "FetchRowCount", "RunningCount", "ConcurrentMax", "LastTime" };

    private static final String[] URI = { "URI", "RequestCount", "RequestTimeMillis", "RequestTimeMillisMax",
            "RunningCount", "ConcurrentMax", "ErrorCount", "JdbcExecuteCount", "JdbcExecuteTimeMillis",
            "JdbcFetchRowCount", "JdbcUpdateCount", "LastAccessTime" };

    /**
     * 查询连接池状态
     */
    @PreAuthorize("@ss.hasPermi('monitor:druid:list')")
    @GetMapping("/datasource")
    public AjaxResult dataSource()
    {
        return pick(DruidStatManagerFacade.getInstance().getDataSourceStatDataList(), DATA_SOURCE);
    }

    /**
     * 查询各条 SQL 的执行统计
     */
    @PreAuthorize("@ss.hasPermi('monitor:druid:list')")
    @GetMapping("/sql")
    public AjaxResult sql()
    {
        return pick(DruidStatManagerFacade.getInstance().getSqlStatDataList((Integer) null), SQL);
    }

    /**
     * 查询各个接口的请求统计
     */
    @PreAuthorize("@ss.hasPermi('monitor:druid:list')")
    @GetMapping("/uri")
    public AjaxResult uri()
    {
        return pick(WebAppStatManager.getInstance().getURIStatData(), URI);
    }

    private AjaxResult pick(List<Map<String, Object>> rows, String[] names)
    {
        return AjaxResult.success(rows.stream().map(row -> {
            Map<String, Object> picked = new LinkedHashMap<>();
            for (String name : names)
            {
                picked.put(name, row.get(name));
            }
            return picked;
        }).toList());
    }
}
