package cn.sliew.carp.module.odps.service.dataworks.impl;

import cn.sliew.carp.module.odps.service.datasource.impl.DataSourceServiceImpl;
import cn.sliew.carp.module.odps.service.dataworks.DataWorks20200518Service;
import cn.sliew.carp.module.odps.service.dataworks.DataWorksClientService;
import com.aliyun.dataworks_public20200518.Client;
import com.aliyun.dataworks_public20200518.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DataWorks20200518ServiceImpl implements DataWorks20200518Service {

    private static final String DEFAULT_PROJECT_ENV = "PROD";
    private static final String DEFAULT_LINEAGE_DIRECTION = "DOWN";
    private static final String DEFAULT_DI_FILE_TYPES = "23";
    private static final String DEFAULT_DI_TASK_TYPE = "DI_OFFLINE";

    @Autowired
    private DataWorksClientService dataWorksClientService;

    @Override
    public GetInstanceLogResponse getInstanceLog(Long instanceId) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        GetInstanceLogRequest request = new GetInstanceLogRequest();
        request.setProjectEnv(DEFAULT_PROJECT_ENV);
        request.setInstanceId(instanceId);
        return client.getInstanceLog(request);
    }

    @Override
    public ListNodesResponse listNodes(Long projectId, String bizName) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        ListNodesRequest request = new ListNodesRequest();
        request.setProjectId(projectId);
        request.setProjectEnv(DEFAULT_PROJECT_ENV);
        request.setBizName(bizName);
        request.setPageNumber(1);
        request.setPageSize(100);
        return client.listNodes(request);
    }

    @Override
    public GetNodeCodeResponse getNodeCode(Long nodeId) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        GetNodeCodeRequest request = new GetNodeCodeRequest();
        request.setNodeId(nodeId);
        request.setProjectEnv(DEFAULT_PROJECT_ENV);
        return client.getNodeCode(request);
    }

    @Override
    public ListNodesByOutputResponse listNodesByOutput(String outputs, String projectEnv) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        ListNodesByOutputRequest request = new ListNodesByOutputRequest();
        request.setOutputs(outputs);
        request.setProjectEnv(StringUtils.hasText(projectEnv) ? projectEnv : DEFAULT_PROJECT_ENV);
        return client.listNodesByOutput(request);
    }

    @Override
    public GetMetaTableLineageResponse getMetaTableLineage(String tableGuid, String direction,
                                                           String nextPrimaryKey, Integer pageSize) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        GetMetaTableLineageRequest request = new GetMetaTableLineageRequest();
        request.setTableGuid(tableGuid);
        request.setDirection(StringUtils.hasText(direction) ? direction : DEFAULT_LINEAGE_DIRECTION);
        request.setNextPrimaryKey(nextPrimaryKey);
        request.setPageSize(pageSize != null ? pageSize : 100);
        return client.getMetaTableLineage(request);
    }

    @Override
    public GetMetaTableBasicInfoResponse getMetaTableBasicInfo(String tableGuid) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        GetMetaTableBasicInfoRequest request = new GetMetaTableBasicInfoRequest();
        request.setTableGuid(tableGuid);
        return client.getMetaTableBasicInfo(request);
    }

    @Override
    public GetMetaTableFullInfoResponse getMetaTableFullInfo(String tableGuid) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        GetMetaTableFullInfoRequest request = new GetMetaTableFullInfoRequest();
        request.setTableGuid(tableGuid);
        request.setPageNum(1);
        request.setPageSize(10);
        return client.getMetaTableFullInfo(request);
    }

    @Override
    public GetMetaTableColumnResponse getMetaTableColumn(String tableGuid, Integer pageNum, Integer pageSize) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        GetMetaTableColumnRequest request = new GetMetaTableColumnRequest();
        request.setTableGuid(tableGuid);
        request.setPageNum(pageNum != null ? pageNum : 1);
        request.setPageSize(pageSize != null ? pageSize : 500);
        return client.getMetaTableColumn(request);
    }

    @Override
    public GetMetaTableProducingTasksResponse getMetaTableProducingTasks(String tableGuid) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        GetMetaTableProducingTasksRequest request = new GetMetaTableProducingTasksRequest();
        request.setTableGuid(tableGuid);
        return client.getMetaTableProducingTasks(request);
    }

    @Override
    public ListFilesResponse listFiles(Long projectId, String exactFileName, String fileTypes,
                                       Integer pageNumber, Integer pageSize) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        ListFilesRequest request = new ListFilesRequest();
        request.setProjectId(projectId);
        request.setExactFileName(exactFileName);
        request.setFileTypes(StringUtils.hasText(fileTypes) ? fileTypes : DEFAULT_DI_FILE_TYPES);
        request.setNeedContent(true);
        request.setNeedAbsoluteFolderPath(true);
        request.setPageNumber(pageNumber != null ? pageNumber : 1);
        request.setPageSize(pageSize != null ? pageSize : 100);
        return client.listFiles(request);
    }

    @Override
    public GetFileResponse getFile(Long fileId, Long projectId) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        GetFileRequest request = new GetFileRequest();
        request.setFileId(fileId);
        request.setProjectId(projectId);
        return client.getFile(request);
    }

    @Override
    public CreateDISyncTaskResponse createDISyncTask(Long projectId, String taskType, String taskName, String taskContent) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        CreateDISyncTaskRequest request = new CreateDISyncTaskRequest();
        request.setProjectId(projectId);
        request.setTaskType(taskType);
        request.setTaskName(taskName);
        request.setTaskContent(taskContent);
        return client.createDISyncTask(request);
    }

    @Override
    public UpdateDISyncTaskResponse updateDISyncTask(Long fileId, Long projectId, String taskType, String taskContent) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        UpdateDISyncTaskRequest request = new UpdateDISyncTaskRequest();
        request.setFileId(fileId);
        request.setProjectId(projectId);
        request.setTaskType(StringUtils.hasText(taskType) ? taskType : DEFAULT_DI_TASK_TYPE);
        request.setTaskContent(taskContent);
        return client.updateDISyncTask(request);
    }

    @Override
    public SubmitFileResponse submitFile(Long fileId, Long projectId, String comment) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        SubmitFileRequest request = new SubmitFileRequest();
        request.setFileId(fileId);
        request.setProjectId(projectId);
        request.setComment(comment);
        return client.submitFile(request);
    }

    @Override
    public GetDeploymentResponse getDeployment(Long projectId, Long deploymentId) throws Exception {
        Client client = dataWorksClientService.getClientFor20200518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        GetDeploymentRequest request = new GetDeploymentRequest();
        request.setProjectId(projectId);
        request.setDeploymentId(deploymentId);
        return client.getDeployment(request);
    }
}
