package cn.sliew.carp.module.odps.service.dataworks.impl;

import cn.sliew.carp.module.odps.service.dataworks.DataWorksOpenAPIService;
import com.aliyun.odps.Client;
import com.aliyun.odps.models.Config;
import com.aliyun.odps.models.OpenApiRequest;
import com.aliyun.odps.models.Params;
import com.aliyun.teautil.models.RuntimeOptions;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DataWorksOpenAPIServiceImpl implements DataWorksOpenAPIService {

    private static final String accessId = "my_access_key";
    private static final String accessKey = "my_access_key";
    private static final String endPoint = "service.cn-hangzhou.maxcompute.aliyun.com";

    public static Client getClient() throws Exception {
        Config config = new Config();
        config.setAccessKeyId(accessId);
        config.setAccessKeySecret(accessKey);
        config.setRegionId("cn-hangzhou");
        return new Client(config);
    }

    @Override
    public Map<String, ?> listProjects() throws Exception {
        Client client = getClient();
        Params params = new Params();
        params.setVersion("2020-05-18");
        params.setAction("ListProjectIds");
        params.setMethod("POST");
        params.setProtocol("HTTPS");
        params.setPathname("/");
        OpenApiRequest request = new OpenApiRequest();
        Map<String, String> headers = new HashMap<>();
        headers.put("host", endPoint);
        request.setHeaders(headers);
        Map<String, String> query = new HashMap<>();
//        query.put("NodeId", PROJECT_ID);
//        query.put("ProjectId", PROJECT_ID);
//        query.put("ProjectEnv", PROJECT_ENV);
        request.setQuery(query);
        RuntimeOptions options = new RuntimeOptions();
        return client.doRequest(params, request, options);
    }
}
