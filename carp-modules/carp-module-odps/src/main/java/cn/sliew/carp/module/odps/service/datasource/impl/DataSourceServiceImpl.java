package cn.sliew.carp.module.odps.service.datasource.impl;

import cn.sliew.carp.module.odps.service.datasource.DataSourceService;
import cn.sliew.carp.module.odps.service.datasource.dto.MaxComputeAuthDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DataSourceServiceImpl implements DataSourceService {

    public static final Long DEFAULT_MAXCOMPUTE_AUTH_ID = -1L;

    @Value("${odps.access_id}")
    private String accessId;
    @Value("${odps.access_key}")
    private String accessKey;
    @Value("${odps.region_id:cn-hangzhou}")
    private String regionId;

    @Override
    public MaxComputeAuthDTO getMaxComputeAuth(Long id) {
        MaxComputeAuthDTO authDTO = new MaxComputeAuthDTO();
        authDTO.setAccessId(accessId);
        authDTO.setAccessKey(accessKey);
        authDTO.setRegionId(regionId);
        return authDTO;
    }
}
