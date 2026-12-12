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

import cn.sliew.carp.framework.common.security.annotations.AnonymousAccess;
import cn.sliew.carp.framework.log.web.annotation.WebLog;
import cn.sliew.carp.framework.web.response.ApiResponseWrapper;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeCatalogService;
import cn.sliew.carp.module.odps.service.maxcompute.dto.PageTokenResult;
import cn.sliew.carp.module.odps.service.maxcompute.param.CatalogSearchParam;
import cn.sliew.carp.module.odps.service.maxcompute.param.GetTableParam;
import cn.sliew.carp.module.odps.service.maxcompute.param.PartitionPageParam;
import cn.sliew.carp.module.odps.service.maxcompute.param.ProjectPageParam;
import cn.sliew.carp.module.odps.service.maxcompute.param.SchemaPageParam;
import cn.sliew.carp.module.odps.service.maxcompute.param.TablePageParam;
import com.aliyun.odps.catalog.models.Partition;
import com.aliyun.odps.catalog.models.Project;
import com.aliyun.odps.catalog.models.Schema;
import com.aliyun.odps.catalog.models.SearchResultEntry;
import com.aliyun.odps.catalog.models.Table;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@WebLog
@AnonymousAccess
@RestController
@AllArgsConstructor
@ApiResponseWrapper
@RequestMapping("/api/carp/odps/catalog")
@Tag(name = "ODPS管理-Catalog管理")
public class CarpOdpsCatalogController {

    @Autowired
    private MaxComputeCatalogService maxComputeCatalogService;

    @GetMapping("projects")
    @Operation(summary = "查询-项目列表", description = "查询-项目列表")
    public PageTokenResult<Project> listProjects(@Valid ProjectPageParam param) {
        return maxComputeCatalogService.listProjects(param);
    }

    @GetMapping("schemas")
    @Operation(summary = "查询-Schema列表", description = "查询-Schema列表")
    public PageTokenResult<Schema> listSchemas(@Valid SchemaPageParam param) {
        return maxComputeCatalogService.listSchemas(param);
    }

    @GetMapping("tables")
    @Operation(summary = "查询-Table列表", description = "查询-Table列表")
    public PageTokenResult<Table> listTables(@Valid TablePageParam param) {
        return maxComputeCatalogService.listTables(param);
    }

    @GetMapping("tables/detail")
    @Operation(summary = "查询-Table详情", description = "查询-Table详情")
    public Table getTable(@Valid GetTableParam param) {
        return maxComputeCatalogService.getTable(param);
    }

    @GetMapping("partitions")
    @Operation(summary = "查询-分区列表", description = "查询-分区列表")
    public PageTokenResult<Partition> listPartitions(@Valid PartitionPageParam param) {
        return maxComputeCatalogService.listPartitions(param);
    }

    @GetMapping("search")
    @Operation(summary = "查询-Table搜索", description = "搜索Catalog中的Table")
    public PageTokenResult<SearchResultEntry> searchTable(@Valid CatalogSearchParam param) {
        return maxComputeCatalogService.searchTable(param);
    }
}
