package cn.sliew.carp.module.odps.service.odps.impl;

import cn.sliew.carp.module.odps.service.dataworks.DataWorksService;
import cn.sliew.carp.module.odps.service.odps.CarpOdpsService;
import cn.sliew.carp.module.odps.service.odps.dto.CarpOdpsProjectDTO;
import cn.sliew.carp.module.odps.service.odps.dto.CarpOdpsTableProducingTaskDTO;
import cn.sliew.carp.module.odps.service.odps.dto.CarpOdpsTaskCodeDTO;
import cn.sliew.carp.module.odps.service.odps.param.CarpOdpsParam;
import cn.sliew.carp.module.odps.service.odps.param.CarpOdpsProjectParam;
import cn.sliew.carp.module.odps.service.odps.param.CarpOdpsTableParam;
import cn.sliew.carp.module.odps.service.odps.param.CarpOdpsTaskCodeParam;
import cn.sliew.milky.common.exception.Rethrower;
import com.aliyun.dataworks_public20200518.models.GetMetaTableProducingTasksResponse;
import com.aliyun.dataworks_public20200518.models.GetMetaTableProducingTasksResponseBody;
import com.aliyun.dataworks_public20200518.models.GetNodeCodeResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CarpOdpsServiceImpl implements CarpOdpsService {

    private final DataWorksService dataWorksService;

    @Override
    public List<CarpOdpsProjectDTO> listProjects(CarpOdpsParam param) {
        return List.of();
    }

    @Override
    public CarpOdpsProjectDTO getProject(CarpOdpsProjectParam param) {
        return null;
    }

    @Override
    public List<CarpOdpsTableProducingTaskDTO> getTableProducingTasks(CarpOdpsTableParam param) {
        try {
            String tableGuid = String.format("odps.%s.%s", param.getProject(),  param.getTableName());
            GetMetaTableProducingTasksResponse response = dataWorksService.getMetaTableProducingTasks(tableGuid);
            List<GetMetaTableProducingTasksResponseBody.GetMetaTableProducingTasksResponseBodyData> datas = Optional.ofNullable(response.getBody()).map(GetMetaTableProducingTasksResponseBody::getData).orElseThrow();
            return datas.stream()
                    .map(data -> {
                        CarpOdpsTableProducingTaskDTO dto = new CarpOdpsTableProducingTaskDTO();
                        dto.setTaskId(data.getTaskId());
                        dto.setTaskName(data.getTaskName());
                        return dto;
                    }).toList();
        } catch (Exception e) {
            Rethrower.throwAs(e);
            return null;
        }
    }

    @Override
    public CarpOdpsTaskCodeDTO getTaskCode(CarpOdpsTaskCodeParam param) {
        try {
            GetNodeCodeResponse response = dataWorksService.getNodeCode(NumberUtils.toLong(param.getTaskId()));
            CarpOdpsTaskCodeDTO dto = new CarpOdpsTaskCodeDTO();
            dto.setCode(response.getBody().getData());
            return dto;
        } catch (Exception e) {
            Rethrower.throwAs(e);
            return null;
        }
    }
}
