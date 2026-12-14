package cn.sliew.carp.module.odps.service.maxcompute;

import cn.sliew.carp.module.odps.service.maxcompute.dto.sql.SqlResultDownloadResult;
import cn.sliew.carp.module.odps.service.maxcompute.dto.sql.SqlResultPageResult;
import com.aliyun.odps.*;

import java.util.List;

public interface MaxComputeSdkService {

    Project getProject(Long dataSourceId, String project);

    List<Schema> listSchemas(Long dataSourceId, String project);

    List<Table> listTables(Long dataSourceId, String project);

    Table getTable(Long dataSourceId, String project, String tableName);

    String getTableDDL(Long dataSourceId, String project, String tableName);

    Instance asyncSubmitSql(Long dataSourceId, String project, String sql);

    Instance cancelSql(Long dataSourceId, String project, String instanceId);

    Instance getInstance(Long dataSourceId, String project, String instanceId);

    String getLogView(Long dataSourceId, String project, String instanceId);

    SqlResultPageResult getSqlResult(Long dataSourceId, String project, String instanceId, Integer pageNum, Integer pageSize);

    String asyncDownloadSqlResult(Long dataSourceId, String project, String instanceId);

    String asyncDownloadSqlResultStatus(Long dataSourceId, String project, String instanceId);

    SqlResultDownloadResult getAsyncDownloadSqlResultFile(Long dataSourceId, String project, String instanceId);
}
