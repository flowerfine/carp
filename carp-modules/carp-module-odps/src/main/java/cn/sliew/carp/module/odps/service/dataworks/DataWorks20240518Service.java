package cn.sliew.carp.module.odps.service.dataworks;

import com.aliyun.dataworks_public20240518.models.GetProjectResponse;
import com.aliyun.dataworks_public20240518.models.ListBusinessResponse;
import com.aliyun.dataworks_public20240518.models.ListProjectsResponse;

public interface DataWorks20240518Service {

    ListProjectsResponse listProjects() throws Exception;

    GetProjectResponse getProject(Long projectId) throws Exception;

    ListBusinessResponse listBusinesses(Long projectId) throws Exception;

}
