package cn.sliew.carp.module.odps.service.maxcompute.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SchemaPageParam extends PageTokenParam {

    @NotBlank
    private String projectId;
}
