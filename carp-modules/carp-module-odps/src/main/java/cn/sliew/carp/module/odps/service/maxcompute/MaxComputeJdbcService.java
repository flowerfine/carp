package cn.sliew.carp.module.odps.service.maxcompute;

import cn.sliew.carp.module.odps.vo.ResultSetVO;

public interface MaxComputeJdbcService {

    ResultSetVO listProjects(Long dataSourceId);

    ResultSetVO listSchemas(Long dataSourceId, String catalog);

    ResultSetVO listTables(Long dataSourceId, String catalog, String schema);
}
