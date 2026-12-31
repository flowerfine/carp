package cn.sliew.carp.module.odps.service.maxcompute.impl;

import cn.sliew.carp.module.odps.service.maxcompute.MaxCompute20220104Service;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeClientService;
import com.aliyun.maxcompute20220104.Client;
import com.aliyun.maxcompute20220104.models.GetLogviewDownloadUrlRequest;
import com.aliyun.maxcompute20220104.models.GetLogviewDownloadUrlResponse;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MaxCompute20220104ServiceImpl implements MaxCompute20220104Service {

    @Autowired
    private MaxComputeClientService maxComputeClientService;

    @Override
    public GetLogviewDownloadUrlResponse getLogviewDownloadUrl(Long dataSourceId, String projectName, String instanceId) {
        try {
            Client client = maxComputeClientService.getMaxCompute20220104Client(dataSourceId);
            GetLogviewDownloadUrlRequest request = new GetLogviewDownloadUrlRequest();
            return client.getLogviewDownloadUrl(projectName, instanceId, request);
        } catch (Exception e) {
            ExceptionUtils.rethrow(e);
            return null;
        }
    }
}
