package cn.sliew.carp.module.odps.controller;

import cn.sliew.carp.framework.common.security.annotations.AnonymousAccess;
import cn.sliew.carp.framework.log.web.annotation.WebLog;
import cn.sliew.carp.framework.web.response.ApiResponseWrapper;
import cn.sliew.carp.module.odps.service.dataworks.DataWorksService;
import cn.sliew.carp.module.odps.service.dataworks.param.DisyncTaskUpdateParam;
import com.aliyun.dataworks_public20200518.models.*;
import com.aliyun.dataworks_public20240518.models.GetProjectResponse;
import com.aliyun.dataworks_public20240518.models.ListBusinessResponse;
import com.aliyun.dataworks_public20240518.models.ListProjectsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@WebLog
@AnonymousAccess
@RestController
@AllArgsConstructor
@ApiResponseWrapper
@RequestMapping("/api/carp/odps/dataworks-public")
@Tag(name = "ODPS管理-DataWorksPublic管理")
public class CarpOdpsDataWorksController {

    @Autowired
    private DataWorksService dataWorksService;

    // ---------- 项目 / 业务流程 ----------

    @GetMapping("projects")
    @Operation(description = "查询-项目列表", summary = "查询-项目列表")
    public ListProjectsResponse listProjects() throws Exception {
        return dataWorksService.listProjects();
    }

    @GetMapping("projects/{projectId}")
    @Operation(description = "查询-项目详情", summary = "查询-项目详情")
    public GetProjectResponse getProject(@PathVariable("projectId") Long projectId) throws Exception {
        return dataWorksService.getProject(projectId);
    }

    @GetMapping("projects/{projectId}/businesses")
    @Operation(description = "查询-业务流程列表", summary = "查询-业务流程列表")
    public ListBusinessResponse listBusinesses(@PathVariable("projectId") Long projectId) throws Exception {
        return dataWorksService.listBusinesses(projectId);
    }

    // ---------- 节点 ----------

    @GetMapping("projects/{projectId}/nodes")
    @Operation(description = "查询-节点列表", summary = "查询-节点列表")
    public ListNodesResponse listNodes(@PathVariable("projectId") Long projectId,
                                       @RequestParam(value = "bizName", required = false) String bizName) throws Exception {
        return dataWorksService.listNodes(projectId, bizName);
    }

    @GetMapping("projects/{projectId}/nodes/by-output")
    @Operation(description = "查询-按产出表查节点", summary = "查询-按产出表查节点")
    public ListNodesByOutputResponse listNodesByOutput(@PathVariable("projectId") Long projectId,
                                                       @RequestParam("outputs") String outputs,
                                                       @RequestParam(value = "projectEnv", required = false) String projectEnv) throws Exception {
        return dataWorksService.listNodesByOutput(outputs, projectEnv);
    }

    @GetMapping("nodes/{nodeId}/code")
    @Operation(description = "查询-节点代码", summary = "查询-节点代码")
    public GetNodeCodeResponse getNodeCode(@PathVariable("nodeId") Long nodeId) throws Exception {
        return dataWorksService.getNodeCode(nodeId);
    }

    // ---------- 元数据（血缘 / 字段） ----------

    @GetMapping("meta-table/lineage")
    @Operation(description = "查询-表血缘", summary = "查询-表血缘")
    public GetMetaTableLineageResponse getMetaTableLineage(@RequestParam("tableGuid") String tableGuid,
                                                           @RequestParam(value = "direction", required = false) String direction,
                                                           @RequestParam(value = "nextPrimaryKey", required = false) String nextPrimaryKey,
                                                           @RequestParam(value = "pageSize", required = false) Integer pageSize) throws Exception {
        return dataWorksService.getMetaTableLineage(tableGuid, direction, nextPrimaryKey, pageSize);
    }

    @GetMapping("meta-table/basicInfo")
    @Operation(description = "查询-表基础信息", summary = "查询-表基础信息")
    public GetMetaTableBasicInfoResponse getMetaTableBasicInfo(@RequestParam("tableGuid") String tableGuid) throws Exception {
        return dataWorksService.getMetaTableBasicInfo(tableGuid);
    }

    @GetMapping("meta-table/fullInfo")
    @Operation(description = "查询-表全信息", summary = "查询-表全信息")
    @Deprecated
    public GetMetaTableFullInfoResponse getMetaTableFullInfo(@RequestParam("tableGuid") String tableGuid) throws Exception {
        return dataWorksService.getMetaTableFullInfo(tableGuid);
    }

    @GetMapping("meta-table/columns")
    @Operation(description = "查询-表字段列表", summary = "查询-表字段列表")
    public GetMetaTableColumnResponse getMetaTableColumn(@RequestParam("tableGuid") String tableGuid,
                                                         @RequestParam(value = "pageNum", required = false) Integer pageNum,
                                                         @RequestParam(value = "pageSize", required = false) Integer pageSize) throws Exception {
        return dataWorksService.getMetaTableColumn(tableGuid, pageNum, pageSize);
    }

    @GetMapping("meta-table/producingTasks")
    @Operation(description = "查询-表产生任务", summary = "查询-表产生任务")
    public GetMetaTableProducingTasksResponse getMetaTableProducingTasks(@RequestParam("tableGuid") String tableGuid) throws Exception {
        return dataWorksService.getMetaTableProducingTasks(tableGuid);
    }

    // ---------- 数据集成任务 ----------

    @GetMapping("projects/{projectId}/files")
    @Operation(description = "查询-任务文件列表", summary = "查询-任务文件列表")
    public ListFilesResponse listFiles(@PathVariable("projectId") Long projectId,
                                       @RequestParam(value = "exactFileName", required = false) String exactFileName,
                                       @RequestParam(value = "fileTypes", required = false) String fileTypes,
                                       @RequestParam(value = "pageNumber", required = false) Integer pageNumber,
                                       @RequestParam(value = "pageSize", required = false) Integer pageSize) throws Exception {
        return dataWorksService.listFiles(projectId, exactFileName, fileTypes, pageNumber, pageSize);
    }

    @GetMapping("projects/{projectId}/files/{fileId}")
    @Operation(description = "查询-任务文件详情", summary = "查询-任务文件详情")
    public GetFileResponse getFile(@PathVariable("projectId") Long projectId,
                                   @PathVariable("fileId") Long fileId) throws Exception {
        return dataWorksService.getFile(fileId, projectId);
    }

    @PutMapping("projects/{projectId}/disync-tasks/{fileId}")
    @Operation(description = "更新-数据集成任务配置", summary = "更新-数据集成任务配置")
    public UpdateDISyncTaskResponse updateDISyncTask(@PathVariable("projectId") Long projectId,
                                                     @PathVariable("fileId") Long fileId,
                                                     @RequestBody DisyncTaskUpdateParam param) throws Exception {
        return dataWorksService.updateDISyncTask(fileId, projectId, param.getTaskType(), param.getTaskContent());
    }

    @PostMapping("projects/{projectId}/files/{fileId}/submit")
    @Operation(description = "提交-任务", summary = "提交-任务")
    public SubmitFileResponse submitFile(@PathVariable("projectId") Long projectId,
                                         @PathVariable("fileId") Long fileId,
                                         @RequestParam(value = "comment", required = false) String comment) throws Exception {
        return dataWorksService.submitFile(fileId, projectId, comment);
    }

    // ---------- 部署 ----------

    @GetMapping("projects/{projectId}/deployments/{deploymentId}")
    @Operation(description = "查询-部署状态", summary = "查询-部署状态")
    public GetDeploymentResponse getDeployment(@PathVariable("projectId") Long projectId,
                                               @PathVariable("deploymentId") Long deploymentId) throws Exception {
        return dataWorksService.getDeployment(projectId, deploymentId);
    }
}
