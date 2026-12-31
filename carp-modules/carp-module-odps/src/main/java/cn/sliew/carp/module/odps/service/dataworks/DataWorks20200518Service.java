package cn.sliew.carp.module.odps.service.dataworks;

import com.aliyun.dataworks_public20200518.models.*;

public interface DataWorks20200518Service {

    GetInstanceLogResponse getInstanceLog(Long instanceId) throws Exception;



    ListNodesResponse listNodes(Long projectId, String bizName) throws Exception;

    GetNodeCodeResponse getNodeCode(Long nodeId) throws Exception;

    /**
     * 根据产出表查调度节点（GetNodeCode 之前用）。
     *
     * @param outputs    产出表名，多个用逗号分隔，如 {@code project.table} 或 {@code PROD.table}
     * @param projectEnv 环境，PROD / DEV，默认 PROD
     */
    ListNodesByOutputResponse listNodesByOutput(String outputs, String projectEnv) throws Exception;

    // ---------- 元数据 ----------

    /**
     * 查询表血缘。
     *
     * @param tableGuid      表唯一标识，如 {@code odps.project.table}
     * @param direction      UP / DOWN，默认 DOWN
     * @param nextPrimaryKey 分页游标，首页传 null
     * @param pageSize       每页大小，默认 100
     */
    GetMetaTableLineageResponse getMetaTableLineage(String tableGuid, String direction,
                                                    String nextPrimaryKey, Integer pageSize) throws Exception;

    GetMetaTableBasicInfoResponse getMetaTableBasicInfo(String tableGuid) throws Exception;

    /**
     * 查询表完整信息。
     *
     * @param tableGuid 表唯一标识，如 {@code odps.project.table}
     */
    GetMetaTableFullInfoResponse getMetaTableFullInfo(String tableGuid) throws Exception;

    /**
     * 查询表字段列表。
     *
     * @param tableGuid 表唯一标识，如 {@code odps.project.table}
     * @param pageNum   页码，默认 1
     * @param pageSize  每页大小，默认 500
     */
    GetMetaTableColumnResponse getMetaTableColumn(String tableGuid, Integer pageNum, Integer pageSize) throws Exception;

    GetMetaTableProducingTasksResponse getMetaTableProducingTasks(String tableGuid) throws Exception;

    // ---------- 数据集成任务 ----------

    /**
     * 查询任务文件列表。
     *
     * @param projectId     项目 ID
     * @param exactFileName 任务名精确匹配，可为 null
     * @param fileTypes     文件类型，23 表示数据集成任务，默认 23
     * @param pageNumber    页码，默认 1
     * @param pageSize      每页大小，默认 100
     */
    ListFilesResponse listFiles(Long projectId, String exactFileName, String fileTypes,
                                Integer pageNumber, Integer pageSize) throws Exception;

    GetFileResponse getFile(Long fileId, Long projectId) throws Exception;

    /**
     * 创建数据集成任务（不提交）。
     *
     * @param taskType    任务类型，DI_OFFLINE 表示离线数据集成
     * @param taskName    任务名称
     * @param taskContent 完整的任务配置 JSON
     */
    CreateDISyncTaskResponse createDISyncTask(Long projectId, String taskType, String taskName, String taskContent) throws Exception;

    /**
     * 更新数据集成任务（只改配置，不提交）。
     *
     * @param taskType    任务类型，DI_OFFLINE 表示离线数据集成
     * @param taskContent 完整的任务配置 JSON
     */
    UpdateDISyncTaskResponse updateDISyncTask(Long fileId, Long projectId, String taskType, String taskContent) throws Exception;

    /**
     * 提交任务（提交后线上调度使用新配置）。
     */
    SubmitFileResponse submitFile(Long fileId, Long projectId, String comment) throws Exception;

    // ---------- 部署 ----------

    /**
     * 查询部署状态：0 就绪，1 成功，2 失败。
     */
    GetDeploymentResponse getDeployment(Long projectId, Long deploymentId) throws Exception;
}
