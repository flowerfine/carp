package cn.sliew.carp.module.odps.service.dataworks.impl;

import cn.sliew.carp.module.odps.service.dataworks.DataWorks20200518Service;
import cn.sliew.carp.module.odps.service.dataworks.DataWorks20240518Service;
import cn.sliew.carp.module.odps.service.dataworks.DataWorksService;
import com.aliyun.dataworks_public20200518.models.*;
import com.aliyun.dataworks_public20240518.models.GetProjectResponse;
import com.aliyun.dataworks_public20240518.models.ListBusinessResponse;
import com.aliyun.dataworks_public20240518.models.ListProjectsResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DataWorksServiceImpl implements DataWorksService {

    @Autowired
    private DataWorks20200518Service service20200518;
    @Autowired
    private DataWorks20240518Service service20240518;

    @Override
    public ListProjectsResponse listProjectsByDataSource(Long dataSourceId) throws Exception {
        return listProjects();
    }

    @Override
    public ListProjectsResponse listProjects() throws Exception {
        return service20240518.listProjects();
    }

    @Override
    public GetProjectResponse getProject(Long projectId) throws Exception {
        return service20240518.getProject(projectId);
    }

    @Override
    public ListBusinessResponse listBusinesses(Long projectId) throws Exception {
        return service20240518.listBusinesses(projectId);
    }

    @Override
    public ListNodesResponse listNodes(Long projectId, String bizName) throws Exception {
        return service20200518.listNodes(projectId, bizName);
    }

    @Override
    public ListNodesByOutputResponse listNodesByOutput(String outputs, String projectEnv) throws Exception {
        return service20200518.listNodesByOutput(outputs, projectEnv);
    }

    @Override
    public GetNodeCodeResponse getNodeCode(Long nodeId) throws Exception {
        return service20200518.getNodeCode(nodeId);
    }

    @Override
    public GetMetaTableLineageResponse getMetaTableLineage(String tableGuid, String direction,
                                                           String nextPrimaryKey, Integer pageSize) throws Exception {
        return service20200518.getMetaTableLineage(tableGuid, direction, nextPrimaryKey, pageSize);
    }

    @Override
    public GetMetaTableBasicInfoResponse getMetaTableBasicInfo(String tableGuid) throws Exception {
        return service20200518.getMetaTableBasicInfo(tableGuid);
    }

    @Override
    public GetMetaTableFullInfoResponse getMetaTableFullInfo(String tableGuid) throws Exception {
        return service20200518.getMetaTableFullInfo(tableGuid);
    }

    @Override
    public GetMetaTableColumnResponse getMetaTableColumn(String tableGuid, Integer pageNum, Integer pageSize) throws Exception {
        return service20200518.getMetaTableColumn(tableGuid, pageNum, pageSize);
    }

    @Override
    public GetMetaTableProducingTasksResponse getMetaTableProducingTasks(String tableGuid) throws Exception {
        return service20200518.getMetaTableProducingTasks(tableGuid);
    }

    @Override
    public ListFilesResponse listFiles(Long projectId, String exactFileName, String fileTypes,
                                       Integer pageNumber, Integer pageSize) throws Exception {
        return service20200518.listFiles(projectId, exactFileName, fileTypes, pageNumber, pageSize);
    }

    @Override
    public GetFileResponse getFile(Long fileId, Long projectId) throws Exception {
        return service20200518.getFile(fileId, projectId);
    }

    @Override
    public CreateDISyncTaskResponse createDISyncTask(Long projectId, String taskType, String taskName, String taskContent) throws Exception {
        return service20200518.createDISyncTask(projectId, taskType, taskName, taskContent);
    }

    @Override
    public UpdateDISyncTaskResponse updateDISyncTask(Long fileId, Long projectId, String taskType, String taskContent) throws Exception {
        return service20200518.updateDISyncTask(fileId, projectId, taskType, taskContent);
    }

    @Override
    public SubmitFileResponse submitFile(Long fileId, Long projectId, String comment) throws Exception {
        return service20200518.submitFile(fileId, projectId, comment);
    }

    @Override
    public GetDeploymentResponse getDeployment(Long projectId, Long deploymentId) throws Exception {
        return service20200518.getDeployment(projectId, deploymentId);
    }
}
