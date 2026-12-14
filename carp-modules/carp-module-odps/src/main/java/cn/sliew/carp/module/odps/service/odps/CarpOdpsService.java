package cn.sliew.carp.module.odps.service.odps;

import cn.sliew.carp.module.odps.service.odps.dto.CarpOdpsProjectDTO;
import cn.sliew.carp.module.odps.service.odps.dto.CarpOdpsTableProducingTaskDTO;
import cn.sliew.carp.module.odps.service.odps.dto.CarpOdpsTaskCodeDTO;
import cn.sliew.carp.module.odps.service.odps.param.CarpOdpsParam;
import cn.sliew.carp.module.odps.service.odps.param.CarpOdpsProjectParam;
import cn.sliew.carp.module.odps.service.odps.param.CarpOdpsTableParam;
import cn.sliew.carp.module.odps.service.odps.param.CarpOdpsTaskCodeParam;

import java.util.List;

public interface CarpOdpsService {

    List<CarpOdpsProjectDTO> listProjects(CarpOdpsParam param);

    CarpOdpsProjectDTO getProject(CarpOdpsProjectParam param);

    List<CarpOdpsTableProducingTaskDTO> getTableProducingTasks(CarpOdpsTableParam param);

    CarpOdpsTaskCodeDTO getTaskCode(CarpOdpsTaskCodeParam param);

}
