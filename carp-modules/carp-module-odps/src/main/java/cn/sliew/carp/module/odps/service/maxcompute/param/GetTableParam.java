package cn.sliew.carp.module.odps.service.maxcompute.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetTableParam {

    @NotNull
    private Long dataSourceId;

    @NotBlank
    private String projectId;

    private String schemaName;

    private String tableName;
}
