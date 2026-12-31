package cn.sliew.carp.module.odps.service.maxcompute;

import com.aliyun.maxcompute20220104.models.GetLogviewDownloadUrlResponse;

public interface MaxCompute20220104Service {

    GetLogviewDownloadUrlResponse getLogviewDownloadUrl(Long dataSourceId, String projectName, String instanceId);
}
