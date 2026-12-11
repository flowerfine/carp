package cn.sliew.carp.module.odps.service.maxcompute.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TablePageParam extends PageTokenParam {

    @NotBlank
    private String projectId;

    private String schemaName;

    private String view;

    private String query;
}
