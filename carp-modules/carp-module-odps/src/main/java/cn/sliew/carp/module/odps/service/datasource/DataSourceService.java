package cn.sliew.carp.module.odps.service.datasource;

import cn.sliew.carp.module.odps.service.datasource.dto.MaxComputeAuthDTO;

public interface DataSourceService {

    MaxComputeAuthDTO getMaxComputeAuth(Long id);
}
