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
import cn.sliew.carp.module.odps.service.datasource.impl.DataSourceServiceImpl;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeJdbcService;
import cn.sliew.carp.module.odps.vo.ResultSetVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@WebLog
@AnonymousAccess
@RestController
@AllArgsConstructor
@ApiResponseWrapper
@RequestMapping("/api/carp/odps/jdbc")
@Tag(name = "ODPS管理-JDBC管理")
public class CarpOdpsJdbcController {

    private final MaxComputeJdbcService maxComputeJdbcService;

    @GetMapping("catalogs")
    @Operation(summary = "查询-Catalog列表", description = "查询-Catalog列表，也是 project")
    public ResultSetVO listCatalogs() throws Exception {
        return maxComputeJdbcService.listProjects(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
    }

    @GetMapping("schemas")
    @Operation(summary = "查询-Schema列表", description = "查询-Schema列表")
    public ResultSetVO listSchemas(@RequestParam("catalog") String catalog) throws Exception {
        return maxComputeJdbcService.listSchemas(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, catalog);
    }

    @GetMapping("tables")
    @Operation(summary = "查询-Table列表", description = "查询-Table列表")
    public ResultSetVO listTables(@RequestParam("catalog") String catalog, @RequestParam("schema") String schema) throws Exception {
        return maxComputeJdbcService.listTables(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID, catalog, schema);
    }
}
