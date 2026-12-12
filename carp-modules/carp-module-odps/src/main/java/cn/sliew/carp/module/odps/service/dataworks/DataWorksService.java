package cn.sliew.carp.module.odps.service.dataworks;

import com.aliyun.dataworks_public20200518.models.*;
import com.aliyun.dataworks_public20240518.models.GetProjectResponse;
import com.aliyun.dataworks_public20240518.models.ListBusinessResponse;
import com.aliyun.dataworks_public20240518.models.ListProjectsResponse;

/**
 * DataWorks统一入口，屏蔽 2020-05-18 与 2024-05-18 两个 OpenAPI 版本的差异。
 */
public interface DataWorksService {

    // ---------- 2024-05-18 ----------

    ListProjectsResponse listProjectsByDataSource(Long dataSourceId) throws Exception;

    ListProjectsResponse listProjects() throws Exception;

    GetProjectResponse getProject(Long projectId) throws Exception;

    ListBusinessResponse listBusinesses(Long projectId) throws Exception;

    // ---------- 2020-05-18：节点 ----------

    ListNodesResponse listNodes(Long projectId, String bizName) throws Exception;

    ListNodesByOutputResponse listNodesByOutput(String outputs, String projectEnv) throws Exception;

    GetNodeCodeResponse getNodeCode(Long nodeId) throws Exception;

    // ---------- 2020-05-18：元数据 ----------

    GetMetaTableLineageResponse getMetaTableLineage(String tableGuid, String direction,
                                                    String nextPrimaryKey, Integer pageSize) throws Exception;

    GetMetaTableBasicInfoResponse getMetaTableBasicInfo(String tableGuid) throws Exception;

    GetMetaTableFullInfoResponse getMetaTableFullInfo(String tableGuid) throws Exception;

    GetMetaTableColumnResponse getMetaTableColumn(String tableGuid, Integer pageNum, Integer pageSize) throws Exception;

    GetMetaTableProducingTasksResponse getMetaTableProducingTasks(String tableGuid) throws Exception;

    // ---------- 2020-05-18：数据集成任务 ----------

    ListFilesResponse listFiles(Long projectId, String exactFileName, String fileTypes,
                                Integer pageNumber, Integer pageSize) throws Exception;

    GetFileResponse getFile(Long fileId, Long projectId) throws Exception;

    CreateDISyncTaskResponse createDISyncTask(Long projectId, String taskType, String taskName, String taskContent) throws Exception;

    UpdateDISyncTaskResponse updateDISyncTask(Long fileId, Long projectId, String taskType, String taskContent) throws Exception;

    SubmitFileResponse submitFile(Long fileId, Long projectId, String comment) throws Exception;

    // ---------- 2020-05-18：部署 ----------

    GetDeploymentResponse getDeployment(Long projectId, Long deploymentId) throws Exception;
}
