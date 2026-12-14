package cn.sliew.carp.module.odps.service.maxcompute.dto;

import lombok.Data;

import java.util.List;

@Data
public class PageTokenResult<T> {

    private List<T> data;
    private String pageToken;
}
