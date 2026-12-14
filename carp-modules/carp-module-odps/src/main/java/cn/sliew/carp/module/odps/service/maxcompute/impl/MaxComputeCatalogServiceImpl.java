package cn.sliew.carp.module.odps.service.maxcompute.impl;

import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeCatalogService;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeClientService;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeSdkService;
import cn.sliew.carp.module.odps.service.maxcompute.dto.PageTokenResult;
import cn.sliew.carp.module.odps.service.maxcompute.param.*;
import cn.sliew.milky.common.exception.Rethrower;
import com.aliyun.odps.QuotaIdentifier;
import com.aliyun.odps.catalog.Client;
import com.aliyun.odps.catalog.models.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.apache.commons.lang3.reflect.MethodUtils;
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
            ListTablesResponse response = client.listTables(param.getProjectId(), StringUtils.isBlank(param.getSchemaName()) ? "default" : param.getSchemaName(), param.getPageSize(), param.getPageToken(), param.getView(), param.getQuery());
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
            String namespaceId = resolveNamespaceId(param.getDataSourceId(), param.getProject());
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

    /**
     * 解析 Catalog search 所需的 namespaceId（主账号租户 ID）。
     * 优先取 project meta 的 TenantId；部分项目服务端返回的 TenantId 为空，
     * 真实租户 ID 落在 DefaultQuota 中，SDK 未公开 getDefaultQuota()，
     * 通过反射读取已加载的 meta 兜底（复用同一次 meta 请求，无额外网络开销）。
     */
    private String resolveNamespaceId(Long dataSourceId, String projectName) {
        com.aliyun.odps.Project project = maxComputeSdkService.getProject(dataSourceId, projectName);
        String tenantId = project.getTenantId();
        if (StringUtils.isNotBlank(tenantId)) {
            return tenantId;
        }
        try {
            QuotaIdentifier quota = (QuotaIdentifier) MethodUtils.invokeMethod(project, true,"getDefaultQuota");
            if (Objects.nonNull(quota) && StringUtils.isNotBlank(quota.getTenantId())) {
                return quota.getTenantId();
            }
        } catch (ReflectiveOperationException e) {
            Rethrower.throwAs(e);
        }
        throw new IllegalStateException("无法解析 namespaceId(tenantId), project=" + projectName);
    }

}
