package cn.sliew.carp.module.odps.service.maxcompute;

import java.util.List;

public interface MaxComputeJdbcService {

    List<String> listProjects(Long dataSourceId);
}
