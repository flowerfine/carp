package cn.sliew.carp.module.odps.service.maxcompute.impl;

import cn.sliew.carp.module.odps.service.datasource.DataSourceService;
import cn.sliew.carp.module.odps.service.datasource.dto.MaxComputeAuthDTO;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeClientService;
import com.alibaba.druid.pool.DruidDataSource;
import com.aliyun.odps.Odps;
import com.aliyun.odps.account.AliyunAccount;
import com.aliyun.odps.catalog.Client;
import com.aliyun.odps.models.Config;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class MaxComputeClientServiceImpl implements MaxComputeClientService {

    private Map<String, Odps> odpsCache = new HashMap<>();
    private Map<Long, Client> clientCache = new HashMap<>();
    private Map<Long, com.aliyun.maxcompute20220104.Client> maxCompute20220104clientCache = new HashMap<>();
    private Map<Long, DataSource> dataSourceCache = new HashMap<>();

    @Autowired
    private DataSourceService dataSourceService;

    @Override
    public Odps getOdps(Long dataSourceId, String project) {
        return odpsCache.computeIfAbsent(dataSourceId + project, (key) -> buildOdps(dataSourceId, project));
    }

    @Override
    public Client getCatalogClient(Long dataSourceId) {
        return clientCache.computeIfAbsent(dataSourceId, this::buildClient);
    }

    @Override
    public com.aliyun.maxcompute20220104.Client getMaxCompute20220104Client(Long dataSourceId) {
        return maxCompute20220104clientCache.computeIfAbsent(dataSourceId, this::buildMaxCompute20220104Client);
    }

    @Override
    public DataSource getDataSource(Long dataSourceId) {
        return dataSourceCache.computeIfAbsent(dataSourceId, this::buildDataSource);
    }

    private Odps buildOdps(Long dataSourceId, String project) {
        MaxComputeAuthDTO maxComputeAuth = dataSourceService.getMaxComputeAuth(dataSourceId);
        Odps odps = new Odps(new AliyunAccount(maxComputeAuth.getAccessId(), maxComputeAuth.getAccessKey(), maxComputeAuth.getRegionId()));
        if (StringUtils.isNotBlank(project)) {
            odps.setDefaultProject(project);
        }
        return odps;
    }

    private Client buildClient(Long dataSourceId) {
        try {
            MaxComputeAuthDTO maxComputeAuth = dataSourceService.getMaxComputeAuth(dataSourceId);
            Config config = new Config();
            config.setAccessKeyId(maxComputeAuth.getAccessId());
            config.setAccessKeySecret(maxComputeAuth.getAccessKey());
            config.setRegionId(maxComputeAuth.getRegionId());
            // 直接连接 catalogapi 服务
//            config.setEndpoint(String.format("catalogapi.%s.maxcompute.aliyun.com", maxComputeAuth.getRegionId()));
            // SDK 自动通过路由 API 获取 CatalogAPI 接入点
//            config.setOdpsEndpoint(String.format("service.%s.maxcompute.aliyun.com", maxComputeAuth.getRegionId()));
            config.setOdpsEndpoint("service.odps.aliyun.com");
            return new Client(config);
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }

    private com.aliyun.maxcompute20220104.Client buildMaxCompute20220104Client(Long dataSourceId) {
        try {
            MaxComputeAuthDTO maxComputeAuth = dataSourceService.getMaxComputeAuth(dataSourceId);
            com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config();
            config.setAccessKeyId(maxComputeAuth.getAccessId());
            config.setAccessKeySecret(maxComputeAuth.getAccessKey());
            config.setRegionId(maxComputeAuth.getRegionId());
            config.setEndpoint("maxcompute.cn-hangzhou.aliyuncs.com");
            return new com.aliyun.maxcompute20220104.Client(config);
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }

    private DataSource buildDataSource(Long dataSourceId) {
        try {
            MaxComputeAuthDTO maxComputeAuth = dataSourceService.getMaxComputeAuth(dataSourceId);
            DruidDataSource instance = new DruidDataSource();
            instance.setDriverClassName("com.aliyun.odps.jdbc.OdpsDriver");
            instance.setUrl("jdbc:odps:http://service.odps.aliyun.com/api?project=yj_new_dw");
            instance.setUsername(maxComputeAuth.getAccessId());
            instance.setPassword(maxComputeAuth.getAccessKey());
            instance.setMinIdle(1);
            instance.setInitialSize(1);
            instance.setMaxActive(10);
            instance.setAsyncInit(true);
            instance.setMaxWait(Duration.ofSeconds(6L).toMillis());
            instance.setKeepAlive(true);
            instance.setPoolPreparedStatements(true);
            instance.setMaxOpenPreparedStatements(20);
            instance.setValidationQuery("SELECT 1");
            instance.setTestOnBorrow(false);
            instance.setTestOnReturn(false);
            instance.setTestWhileIdle(true);
            // 配置间隔多久才进行一次检测，检测需要关闭的空闲连接，单位是毫秒
            instance.setTimeBetweenEvictionRunsMillis(Duration.ofMinutes(1L).toMillis());
            // 配置一个连接在池中最小生存的时间，单位是毫秒
            instance.setMinEvictableIdleTimeMillis(Duration.ofMinutes(5L).toMillis());
            instance.setMaxEvictableIdleTimeMillis(Duration.ofHours(1L).toMillis());

            instance.init();
            return instance;
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }
}
