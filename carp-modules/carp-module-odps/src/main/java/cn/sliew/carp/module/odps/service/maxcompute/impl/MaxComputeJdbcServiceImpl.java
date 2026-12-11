package cn.sliew.carp.module.odps.service.maxcompute.impl;

import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeClientService;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeJdbcService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class MaxComputeJdbcServiceImpl implements MaxComputeJdbcService {

    @Autowired
    private MaxComputeClientService maxComputeClientService;

    @Override
    public List<String> listProjects(Long dataSourceId) {
        DataSource dataSource = maxComputeClientService.getDataSource(dataSourceId);
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            List<String> projects = new ArrayList<>();
            try (ResultSet catalogs = metaData.getCatalogs()) {
                while (catalogs.next()) {
                    projects.add(catalogs.getString("TABLE_CAT"));
                }
            }
            return projects;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            ExceptionUtils.rethrow(e);
            return null;
        }
    }
}
