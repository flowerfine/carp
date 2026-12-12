package cn.sliew.carp.module.odps.service.dataworks.impl;

import cn.sliew.carp.module.odps.service.datasource.impl.DataSourceServiceImpl;
import cn.sliew.carp.module.odps.service.dataworks.DataWorks20240518Service;
import cn.sliew.carp.module.odps.service.dataworks.DataWorksClientService;
import com.aliyun.dataworks_public20240518.Client;
import com.aliyun.dataworks_public20240518.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DataWorks20240518ServiceImpl implements DataWorks20240518Service {

    @Autowired
    private DataWorksClientService dataWorksClientService;

    @Override
    public ListProjectsResponse listProjects() throws Exception {
        Client client = dataWorksClientService.getClientFor20240518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        ListProjectsRequest request = new ListProjectsRequest();
        return client.listProjects(request);
    }

    @Override
    public GetProjectResponse getProject(Long projectId) throws Exception {
        Client client = dataWorksClientService.getClientFor20240518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        GetProjectRequest request = new GetProjectRequest();
        request.setId(projectId);
        return client.getProject(request);
    }

    @Override
    public ListBusinessResponse listBusinesses(Long projectId) throws Exception {
        Client client = dataWorksClientService.getClientFor20240518(DataSourceServiceImpl.DEFAULT_MAXCOMPUTE_AUTH_ID);
        ListBusinessRequest request = new ListBusinessRequest();
        request.setProjectId(projectId);
        request.setPageNumber(1);
        request.setPageSize(10);
        return client.listBusiness(request);
    }
}
