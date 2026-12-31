package cn.sliew.carp.module.odps.service.maxcompute;

import com.aliyun.odps.Odps;
import com.aliyun.odps.catalog.Client;

import javax.sql.DataSource;

public interface MaxComputeClientService {

    Odps getOdps(Long dataSourceId, String project);

    Client getCatalogClient(Long dataSourceId);

    com.aliyun.maxcompute20220104.Client getMaxCompute20220104Client(Long dataSourceId);

    DataSource getDataSource(Long dataSourceId);
}
