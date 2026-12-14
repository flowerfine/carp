package cn.sliew.carp.module.odps.service.maxcompute.param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PageTokenParam {

    @NotNull
    private Long dataSourceId;
    private Integer pageSize = 100;
    private String pageToken;
}
