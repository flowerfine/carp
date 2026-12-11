package cn.sliew.carp.module.odps.service.maxcompute;

import cn.sliew.carp.module.odps.service.maxcompute.dto.PageTokenResult;
import cn.sliew.carp.module.odps.service.maxcompute.param.*;
import com.aliyun.odps.catalog.models.*;

public interface MaxComputeCatalogService {

    PageTokenResult<Project> listProjects(ProjectPageParam param);

    PageTokenResult<Schema> listSchemas(SchemaPageParam param);

    PageTokenResult<Table> listTables(TablePageParam param);

    Table getTable(GetTableParam param);

    PageTokenResult<Partition> listPartitions(PartitionPageParam param);

    PageTokenResult<SearchResultEntry> searchTable(CatalogSearchParam param);
}

