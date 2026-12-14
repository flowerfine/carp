package cn.sliew.carp.module.odps.service.maxcompute.impl;

import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeClientService;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeJdbcService;
import cn.sliew.carp.module.odps.vo.ResultSetVO;
import cn.sliew.milky.common.exception.Rethrower;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;

@Slf4j
@Service
public class MaxComputeJdbcServiceImpl implements MaxComputeJdbcService {

    @Autowired
    private MaxComputeClientService maxComputeClientService;

    @Override
    public ResultSetVO listProjects(Long dataSourceId) {
        DataSource dataSource = maxComputeClientService.getDataSource(dataSourceId);
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet rs = metaData.getCatalogs()) {
                return new ResultSetVO(rs, false);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            Rethrower.throwAs(e);
            return null;
        }
    }

    @Override
    public ResultSetVO listSchemas(Long dataSourceId, String catalog) {
        DataSource dataSource = maxComputeClientService.getDataSource(dataSourceId);
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet rs = metaData.getSchemas(catalog, null)) {
                return new ResultSetVO(rs, false);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            Rethrower.throwAs(e);
            return null;
        }
    }

    @Override
    public ResultSetVO listTables(Long dataSourceId, String catalog, String schema) {
        DataSource dataSource = maxComputeClientService.getDataSource(dataSourceId);
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet rs = metaData.getTables(catalog, schema, null, new String[]{"TABLE", "VIEW"})) {
                return new ResultSetVO(rs, false);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            Rethrower.throwAs(e);
            return null;
        }
    }
}
