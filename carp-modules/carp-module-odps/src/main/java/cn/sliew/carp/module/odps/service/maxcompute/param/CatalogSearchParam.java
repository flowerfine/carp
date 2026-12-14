package cn.sliew.carp.module.odps.service.maxcompute.param;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CatalogSearchParam extends PageTokenParam {

    private String region;

    @NotBlank
    private String project;

    private String name;

    private String description;

    /**
     * 0: default: 内部存储顺序（默认）
     * 1: create_time asc: 创建时间正序
     * 2: create_time desc: 创建时间倒序
     * 3: last_modified_time asc: 最近修改时间正序
     * 4: last_modified_time desc: 最近修改时间倒序
     */
    private Integer orderType;
}
