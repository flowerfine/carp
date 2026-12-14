package cn.sliew.carp.module.odps.service.dataworks;

public interface DataWorksClientService {

    com.aliyun.dataworks_public20200518.Client getClientFor20200518(Long dataSourceId);

    com.aliyun.dataworks_public20240518.Client getClientFor20240518(Long dataSourceId);
}
