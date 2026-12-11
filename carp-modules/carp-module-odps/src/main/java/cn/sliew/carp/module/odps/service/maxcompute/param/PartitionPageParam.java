package cn.sliew.carp.module.odps.service.maxcompute.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PartitionPageParam extends PageTokenParam {

    @NotBlank
    private String projectId;

    private String schemaName;

    private String tableName;

    private String view;

    private String query;
}
