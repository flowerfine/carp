package cn.sliew.carp.module.odps.service.maxcompute.impl;

import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeCatalogService;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeClientService;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeSdkService;
import cn.sliew.carp.module.odps.service.maxcompute.dto.PageTokenResult;
import cn.sliew.carp.module.odps.service.maxcompute.param.*;
import com.aliyun.odps.catalog.Client;
import com.aliyun.odps.catalog.models.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class MaxComputeCatalogServiceImpl implements MaxComputeCatalogService {

    @Autowired
    private MaxComputeClientService maxComputeClientService;
    @Autowired
    private MaxComputeSdkService maxComputeSdkService;

    @Override
    public PageTokenResult<Project> listProjects(ProjectPageParam param) {
        try {
            Client client = maxComputeClientService.getCatalogClient(param.getDataSourceId());
            ListProjectsResponse response = client.listProjects(param.getPageSize(), param.getPageToken());
            PageTokenResult<Project> result = new PageTokenResult<>();
            result.setData(response.getProjects());
            result.setPageToken(response.getNextPageToken());
            return result;
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }

    @Override
    public Project getProject(Long dataSourceId, String project) {
        try {
            Client client = maxComputeClientService.getCatalogClient(dataSourceId);
            return client.getProject(project, null);
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }

    @Override
    public PageTokenResult<Schema> listSchemas(SchemaPageParam param) {
        try {
            Client client = maxComputeClientService.getCatalogClient(param.getDataSourceId());
            ListSchemasResponse response = client.listSchemas(param.getProjectId(), param.getPageSize(), param.getPageToken());
            PageTokenResult<Schema> result = new PageTokenResult<>();
            result.setData(response.getSchemas());
            result.setPageToken(response.getNextPageToken());
            return result;
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }

    @Override
    public PageTokenResult<Table> listTables(TablePageParam param) {
        try {
            Client client = maxComputeClientService.getCatalogClient(param.getDataSourceId());
            ListTablesResponse response = client.listTables(param.getProjectId(), StringUtils.isBlank(param.getSchemaName()) ? "default": param.getSchemaName(), param.getPageSize(), param.getPageToken(), param.getView(), param.getQuery());
            PageTokenResult<Table> result = new PageTokenResult<>();
            result.setData(response.getTables());
            result.setPageToken(response.getNextPageToken());
            return result;
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }

    @Override
    public Table getTable(GetTableParam param) {
        try {
            Client client = maxComputeClientService.getCatalogClient(param.getDataSourceId());
            Table query = new Table();
            query.setProjectId(param.getProjectId());
            query.setSchemaName(param.getSchemaName());
            query.setTableName(param.getTableName());
            return client.getTable(query);
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }

    @Override
    public PageTokenResult<Partition> listPartitions(PartitionPageParam param) {
        try {
            Client client = maxComputeClientService.getCatalogClient(param.getDataSourceId());
            ListPartitionsResponse response = client.listPartitions(param.getProjectId(), param.getSchemaName(), param.getTableName(), param.getPageSize(), param.getPageToken(), param.getView(), param.getQuery());
            PageTokenResult<Partition> result = new PageTokenResult<>();
            result.setData(response.getPartitions());
            result.setPageToken(response.getNextPageToken());
            return result;
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }

    @Override
    public PageTokenResult<SearchResultEntry> searchTable(CatalogSearchParam param) {

        try {
            com.aliyun.odps.Project project = maxComputeSdkService.getProject(param.getDataSourceId(), param.getProject());
            String namespaceId = project.getTenantId();
            Client client = maxComputeClientService.getCatalogClient(param.getDataSourceId());
            String orderBy = "default";
            if (Objects.nonNull(param.getOrderType())) {
                orderBy = switch (param.getOrderType()) {
                    case 0 -> "default";
                    case 1 -> "create_time asc";
                    case 2 -> "create_time desc";
                    case 3 -> "last_modified_time asc";
                    case 4 -> "last_modified_time desc";
                    default -> "default";
                };
            }
            String query = "type=TABLE";
            if (StringUtils.isNotBlank(param.getRegion()) && StringUtils.isNotBlank(param.getProject())) {
                throw new UnsupportedOperationException("region and project must not exist together");
            }
            if (StringUtils.isNotBlank(param.getRegion())) {
                query = query + ",region=" + param.getRegion();
            }
            if (StringUtils.isNotBlank(param.getProject())) {
                query = query + ",project=" + param.getProject();
            }
            if (StringUtils.isNotBlank(param.getName())) {
                query = query + ",name:" + param.getName();
            }
            if (StringUtils.isNotBlank(param.getDescription())) {
                query = query + ",description:" + param.getDescription();
            }
            SearchResponse response = client.search(namespaceId, query, Math.min(param.getPageSize(), 100), param.getPageToken(), orderBy);
            PageTokenResult<SearchResultEntry> result = new PageTokenResult<>();
            result.setData(response.getEntries());
            result.setPageToken(response.getNextPageToken());
            return result;
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }

}
