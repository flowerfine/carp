/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package cn.sliew.carp.module.odps.controller;

import cn.hutool.core.io.FileUtil;
import cn.sliew.carp.framework.common.security.annotations.AnonymousAccess;
import cn.sliew.carp.framework.log.web.annotation.WebLog;
import cn.sliew.carp.framework.web.response.ApiResponseWrapper;
import cn.sliew.carp.module.odps.service.datasource.impl.DataSourceServiceImpl;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeSdkService;
import cn.sliew.carp.module.odps.service.maxcompute.dto.sql.SqlResultDownloadResult;
import cn.sliew.carp.module.odps.service.maxcompute.dto.sql.SqlResultPageResult;
import com.aliyun.odps.Instance;
import com.aliyun.odps.Project;
import com.aliyun.odps.Schema;
import com.aliyun.odps.Table;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

@WebLog
@AnonymousAccess
@RestController
@AllArgsConstructor
@ApiResponseWrapper
@RequestMapping("/api/carp/odps/sdk")
@Tag(name = "ODPS管理-SDK管理")
public class CarpOdpsSdkController {

    private final MaxComputeSdkService maxComputeSdkService;

    @GetMapping("projects/{project}")
    @Operation(summary = "查询-项目详情", description = "查询-项目详情")
    public String getProject(@PathVariable("project") String project) {
        Project project1 = maxComputeSdkService.getProject(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project);
        System.out.println(project1.getTenantId());
        return project1.getName();
    }

    @GetMapping("schemas")
    @Operation(summary = "查询-Schema列表", description = "查询-Schema列表")
    public List<Schema> listSchemas(@RequestParam("project") String project) {
        return maxComputeSdkService.listSchemas(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project);
    }

    @GetMapping("tables")
    @Operation(summary = "查询-Table列表", description = "查询-Table列表")
    public List<Table> listTables(@RequestParam("project") String project) {
        return maxComputeSdkService.listTables(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project);
    }

    @GetMapping("tables/{tableName}")
    @Operation(summary = "查询-Table详情", description = "查询-Table详情")
    public Table getTable(@RequestParam("project") String project,
                          @PathVariable("tableName") String tableName) {
        return maxComputeSdkService.getTable(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project, tableName);
    }

    @GetMapping("tables/{tableName}/ddl")
    @Operation(summary = "查询-Table DDL", description = "查询-Table DDL")
    public String getTableDDL(@RequestParam("project") String project,
                              @PathVariable("tableName") String tableName) {
        return maxComputeSdkService.getTableDDL(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project, tableName);
    }

    @PostMapping("sql")
    @Operation(summary = "提交-SQL作业", description = "异步提交 SQL 作业")
    public Instance asyncSubmitSql(@RequestParam("project") String project,
                                   @RequestParam("sql") String sql) {
        return maxComputeSdkService.asyncSubmitSql(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project, sql);
    }

    @PostMapping("instances/{instanceId}/cancel")
    @Operation(summary = "取消-作业", description = "取消作业并返回作业实际终态")
    public Instance cancelSql(@RequestParam("project") String project,
                              @PathVariable("instanceId") String instanceId) {
        return maxComputeSdkService.cancelSql(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project, instanceId);
    }

    @GetMapping("instances/{instanceId}")
    @Operation(summary = "查询-作业详情", description = "查询-作业详情")
    public Instance getInstance(@RequestParam("project") String project,
                                @PathVariable("instanceId") String instanceId) {
        return maxComputeSdkService.getInstance(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project, instanceId);
    }

    @GetMapping("instances/{instanceId}/logview")
    @Operation(summary = "查询-LogView", description = "生成作业 LogView 地址")
    public String getLogView(@RequestParam("project") String project,
                             @PathVariable("instanceId") String instanceId) {
        return maxComputeSdkService.getLogView(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project, instanceId);
    }

    @GetMapping("instances/{instanceId}/result")
    @Operation(summary = "查询-作业结果", description = "分页查询作业结果")
    public SqlResultPageResult getSqlResult(@RequestParam("project") String project,
                                            @PathVariable("instanceId") String instanceId,
                                            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                            @RequestParam(value = "pageSize", defaultValue = "100000") Integer pageSize) {
        return maxComputeSdkService.getSqlResult(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project, instanceId, pageNum, pageSize);
    }

    @PostMapping("instances/{instanceId}/download")
    @Operation(summary = "异步导出-作业结果", description = "异步导出作业结果为 CSV 文件")
    public String asyncDownloadSqlResult(@RequestParam("project") String project,
                                         @PathVariable("instanceId") String instanceId) {
        return maxComputeSdkService.asyncDownloadSqlResult(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project, instanceId);
    }

    @GetMapping("instances/{instanceId}/download/status")
    @Operation(summary = "查询-异步导出状态", description = "查询异步导出状态，status 取值：process、success、error、not found")
    public String asyncDownloadSqlResultStatus(@RequestParam("project") String project,
                                               @PathVariable("instanceId") String instanceId) {
        return maxComputeSdkService.asyncDownloadSqlResultStatus(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project, instanceId);
    }

    @GetMapping("instances/{instanceId}/download/file")
    @Operation(summary = "查询-异步导出文件", description = "查询异步导出文件地址")
    public void getAsyncDownloadSqlResultFile(@RequestParam("project") String project,
                                              @PathVariable("instanceId") String instanceId,
                                              HttpServletResponse response) throws IOException {
        SqlResultDownloadResult result = maxComputeSdkService.getAsyncDownloadSqlResultFile(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, project, instanceId);
        try (ServletOutputStream outputStream = response.getOutputStream()) {
            BufferedInputStream inputStream = FileUtil.getInputStream(result.filePath());
            StreamUtils.copy(inputStream, outputStream);
            response.setCharacterEncoding("utf-8");// 设置字符编码
            response.setHeader("Content-disposition", "attachment;filename=" + URLEncoder.encode(result.fileName(), "UTF-8")); // 设置响应头
        } catch (Exception e) {
            throw e;
        }
    }
}
