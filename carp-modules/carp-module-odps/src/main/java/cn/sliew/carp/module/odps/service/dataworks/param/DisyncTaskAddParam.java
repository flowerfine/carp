package cn.sliew.carp.module.odps.service.dataworks.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "DisyncTaskAddParam", description = "数据集成任务新增参数")
public class DisyncTaskAddParam extends DisyncTaskUpdateParam {

    @Schema(description = "任务名称")
    private String taskName;
}
