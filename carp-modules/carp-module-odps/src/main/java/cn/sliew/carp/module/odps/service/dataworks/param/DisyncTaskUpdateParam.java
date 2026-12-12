package cn.sliew.carp.module.odps.service.dataworks.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "DisyncTaskUpdateParam", description = "数据集成任务更新参数")
public class DisyncTaskUpdateParam {

    @Schema(description = "任务类型，默认 DI_OFFLINE")
    private String taskType;

    @Schema(description = "完整的任务配置 JSON")
    private String taskContent;
}
