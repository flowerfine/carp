package cn.sliew.carp.module.odps.service.dataworks.impl;

import cn.sliew.carp.module.odps.service.datasource.DataSourceService;
import cn.sliew.carp.module.odps.service.datasource.dto.MaxComputeAuthDTO;
import cn.sliew.carp.module.odps.service.dataworks.DataWorksClientService;
import com.aliyun.teaopenapi.models.Config;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DataWorksClientServiceImpl implements DataWorksClientService {

    private Map<Long, com.aliyun.dataworks_public20200518.Client> client20200518Cache = new HashMap<>();
    private Map<Long, com.aliyun.dataworks_public20240518.Client> client20240518Cache = new HashMap<>();

    @Autowired
    private DataSourceService dataSourceService;

    @Override
    public com.aliyun.dataworks_public20200518.Client getClientFor20200518(Long dataSourceId) {
        return client20200518Cache.computeIfAbsent(dataSourceId, this::buildClient20200518);
    }

    @Override
    public com.aliyun.dataworks_public20240518.Client getClientFor20240518(Long dataSourceId) {
        return client20240518Cache.computeIfAbsent(dataSourceId, this::buildClient20240518);
    }

    private com.aliyun.dataworks_public20200518.Client buildClient20200518(Long dataSourceId) {
        try {
            MaxComputeAuthDTO maxComputeAuth = dataSourceService.getMaxComputeAuth(dataSourceId);
            Config config = new Config();
            config.setAccessKeyId(maxComputeAuth.getAccessId());
            config.setAccessKeySecret(maxComputeAuth.getAccessKey());
            config.setRegionId(maxComputeAuth.getRegionId());
            return new com.aliyun.dataworks_public20200518.Client(config);
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }

    private com.aliyun.dataworks_public20240518.Client buildClient20240518(Long dataSourceId) {
        try {
            MaxComputeAuthDTO maxComputeAuth = dataSourceService.getMaxComputeAuth(dataSourceId);
            Config config = new Config();
            config.setAccessKeyId(maxComputeAuth.getAccessId());
            config.setAccessKeySecret(maxComputeAuth.getAccessKey());
            config.setRegionId(maxComputeAuth.getRegionId());
            return new com.aliyun.dataworks_public20240518.Client(config);
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }
}
