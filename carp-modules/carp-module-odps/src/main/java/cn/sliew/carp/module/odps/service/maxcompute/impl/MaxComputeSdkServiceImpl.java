package cn.sliew.carp.module.odps.service.maxcompute.impl;

import cn.sliew.carp.framework.common.nio.FileUtil;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeClientService;
import cn.sliew.carp.module.odps.service.maxcompute.MaxComputeSdkService;
import cn.sliew.carp.module.odps.service.maxcompute.dto.sql.SqlResultColumn;
import cn.sliew.carp.module.odps.service.maxcompute.dto.sql.SqlResultDownloadResult;
import cn.sliew.carp.module.odps.service.maxcompute.dto.sql.SqlResultPageResult;
import cn.sliew.carp.module.odps.service.maxcompute.dto.sql.SqlResultValueUtil;
import cn.sliew.milky.common.exception.Rethrower;
import com.aliyun.odps.*;
import com.aliyun.odps.data.Record;
import com.aliyun.odps.task.SQLTask;
import com.aliyun.odps.tunnel.InstanceTunnel;
import com.aliyun.odps.tunnel.io.TunnelRecordReader;
import com.aliyun.odps.type.TypeInfo;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class MaxComputeSdkServiceImpl implements MaxComputeSdkService {

    private static final long LOGVIEW_HOURS = 8L;

    private Cache<String, SqlResultDownloadResult> sqlResultCache = CacheBuilder.newBuilder()
            .maximumSize(10000L)
            .expireAfterWrite(Duration.ofHours(LOGVIEW_HOURS))
            .removalListener(new RemovalListener<String, SqlResultDownloadResult>() {
                @Override
                public void onRemoval(RemovalNotification<String, SqlResultDownloadResult> notification) {
                    try {
                        FileUtil.deleteFile(Paths.get(notification.getValue().filePath()));
                    } catch (IOException e) {
                        log.error("删除过期数据异常, key: {}, value: {}", notification.getKey(), notification.getValue(), e);
                    }
                }
            })
            .build();

    @Autowired
    private MaxComputeClientService maxComputeClientService;

    @Override
    public Project getProject(Long dataSourceId, String project) {
        try {
            Odps odps = maxComputeClientService.getOdps(dataSourceId, project);
            return odps.projects().get(project);
        } catch (OdpsException e) {
            Rethrower.throwAs(e);
            return null;
        }
    }

    @Override
    public List<Schema> listSchemas(Long dataSourceId, String project) {
        Odps odps = maxComputeClientService.getOdps(dataSourceId, project);
        return Lists.newArrayList(odps.schemas().iterable());
    }

    @Override
    public List<Table> listTables(Long dataSourceId, String project) {
        Odps odps = maxComputeClientService.getOdps(dataSourceId, project);
        return Lists.newArrayList(odps.tables().iterator(project));
    }

    @Override
    public Table getTable(Long dataSourceId, String project, String tableName) {
        Odps odps = maxComputeClientService.getOdps(dataSourceId, project);
        return odps.tables().get(project, tableName);
    }

    @Override
    public String getTableDDL(Long dataSourceId, String project, String tableName) {
        Table table = getTable(dataSourceId, project, tableName);
        return buildTable(table);
    }

    @Override
    public Instance asyncSubmitSql(Long dataSourceId, String project, String sql) {
        try {
            Odps odps = maxComputeClientService.getOdps(dataSourceId, project);
            return SQLTask.run(odps, project, sql, Map.of(), Map.of());
        } catch (OdpsException e) {
            Rethrower.throwAs(e);
            return null;
        }
    }

    @Override
    public Instance cancelSql(Long dataSourceId, String project, String instanceId) {
        try {
            Odps odps = maxComputeClientService.getOdps(dataSourceId, project);
            Instance instance = odps.instances().get(project, instanceId);
            instance.stop();
            // stop() 只是发起取消：作业可能已自然结束。必须 reload 取实际终态，
            // 不能凭 stop() 没抛就报告 cancelled=true。
            instance.reload();
            return instance;
        } catch (OdpsException e) {
            Rethrower.throwAs(e);
            return null;
        }
    }

    @Override
    public Instance getInstance(Long dataSourceId, String project, String instanceId) {
        try {
            Odps odps = maxComputeClientService.getOdps(dataSourceId, project);
            Instance instance = odps.instances().get(project, instanceId);
            instance.reload();
            return instance;
        } catch (OdpsException e) {
            Rethrower.throwAs(e);
            return null;
        }
    }

    @Override
    public String getLogView(Long dataSourceId, String project, String instanceId) {
        try {
            Odps odps = maxComputeClientService.getOdps(dataSourceId, project);
            Instance instance = odps.instances().get(project, instanceId);
            instance.reload();
            return new LogView(odps).generateLogView(instance, LOGVIEW_HOURS);
        } catch (OdpsException e) {
            Rethrower.throwAs(e);
            return null;
        }
    }

    @Override
    public SqlResultPageResult getSqlResult(Long dataSourceId, String project, String instanceId, Integer pageNum, Integer pageSize) {
        try {
            Odps odps = maxComputeClientService.getOdps(dataSourceId, project);
            Instance instance = getInstance(dataSourceId, project, instanceId);
            InstanceTunnel tunnel = new InstanceTunnel(odps);
            InstanceTunnel.DownloadSession session =
                    tunnel.createDownloadSession(instance.getProject(), instance.getId());
            TableSchema schema = session.getSchema();
            List<SqlResultColumn> columns = columnsOf(schema);

            long total = session.getRecordCount();
            long count = Math.min(Math.max(pageSize, 1), 10000L);
            long from = Math.min((Math.max(pageNum, 1) - 1) * count, total);

            List<List<Object>> rows = new ArrayList<>();
            try (TunnelRecordReader reader = session.openRecordReader(from, count)) {
                Record record;
                while (rows.size() < count && (record = reader.read()) != null) {
                    rows.add(valuesOf(record, columns.size()));
                }
            }
            return new SqlResultPageResult(columns, rows, total, pageNum, pageSize);
        } catch (Exception e) {
            Rethrower.throwAs(e);
            return null;
        }
    }

    @Override
    public String asyncDownloadSqlResult(Long dataSourceId, String project, String instanceId) {
        try {
            String fileName = instanceId + ".csv";
            Path file = FileUtil.createFile(Paths.get("/Users/mac/Downloads/"), fileName);
            sqlResultCache.put(instanceId, new SqlResultDownloadResult(fileName, file.toUri().toString(), "process", null));
            CompletableFuture.runAsync(() -> {
                try {
                    Odps odps = maxComputeClientService.getOdps(dataSourceId, project);
                    Instance instance = getInstance(dataSourceId, project, instanceId);
                    InstanceTunnel tunnel = new InstanceTunnel(odps);
                    InstanceTunnel.DownloadSession session =
                            tunnel.createDownloadSession(instance.getProject(), instance.getId());
                    TableSchema schema = session.getSchema();
                    List<SqlResultColumn> columns = columnsOf(schema);

                    long total = session.getRecordCount();

                    CsvMapper csvMapper = new CsvMapper();
                    // Prevent Jackson's writeValue() method calls from closing the stream.
                    csvMapper.getFactory().disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET);
                    csvMapper.registerModule(new JavaTimeModule());

                    OutputStream outputStream = Files.newOutputStream(file, StandardOpenOption.APPEND);

                    CsvSchema csvSchema = buildCsvSchema(columns);
                    ObjectWriter writer = csvMapper.writer(csvSchema);
                    writeCsvCharset(outputStream);
                    writeCsvHeader(writer, outputStream, csvSchema);

                    try (TunnelRecordReader reader = session.openRecordReader(0, total)) {
                        Record record;
                        while ((record = reader.read()) != null) {
                            csvWrite(writer, outputStream, columns, record);
                        }
                    }

                    log.info("导出完成, dataSourceId: {}, project: {}, instanceId: {}, downloadPath: {}",
                            dataSourceId, project, instanceId, sqlResultCache.getIfPresent(instanceId));
                    sqlResultCache.put(instanceId, new SqlResultDownloadResult(fileName, file.toUri().toString(), "success", null));
                } catch (Exception e) {
                    log.error("导出异常, dataSourceId: {}, project: {}, instanceId: {}, downloadPath: {}",
                            dataSourceId, project, instanceId, sqlResultCache.getIfPresent(instanceId), e);
                    sqlResultCache.put(instanceId, new SqlResultDownloadResult(fileName, file.toUri().toString(), "error", e.getMessage()));
                }
            });
            return instanceId;
        } catch (IOException e) {
            Rethrower.throwAs(e);
            return null;
        }
    }

    @Override
    public String asyncDownloadSqlResultStatus(Long dataSourceId, String project, String instanceId) {
        SqlResultDownloadResult result = sqlResultCache.getIfPresent(instanceId);
        if (Objects.nonNull(result)) {
            return result.status();
        }
        return "not found";
    }

    @Override
    public SqlResultDownloadResult getAsyncDownloadSqlResultFile(Long dataSourceId, String project, String instanceId) {
        SqlResultDownloadResult result = sqlResultCache.getIfPresent(instanceId);
        if (Objects.nonNull(result)) {
            return result;
        }
        throw new IllegalStateException("not found");
    }

    private String buildTable(Table table) {
        StringBuilder ddl = new StringBuilder();
        ddl.append("create table if not exists ");
        String project = table.getProject();
        if (StringUtils.isNotBlank(table.getSchemaName())) {
            String tableName = String.format("%s.%s.%s", project, table.getSchemaName(), table.getName());
            ddl.append(tableName);
        } else {
            String tableName = String.format("%s.%s", project, table.getName());
            ddl.append(tableName);
        }
        ddl.append(" (");

        String tableId = table.getTableID();
        String comment = table.getComment();

        String jsonSchema = table.getJsonSchema();
        String metadataJson = table.getMetadataJson();
        List<String> primaryKey = table.getPrimaryKey();

        TableSchema schema = table.getSchema();

        for (Column column : schema.getColumns()) {
            ddl.append("\n    ");
            ddl.append(buildColumn(column));
            ddl.append(",");
        }
        ddl.deleteCharAt(ddl.length() - 1);

        ddl.append("\n)\n");
        if (StringUtils.isNotBlank(comment)) {
            ddl.append("comment '" + comment + "'\n");
        }
        List<Column> partitionColumns = schema.getPartitionColumns();
        if (CollectionUtils.isNotEmpty(partitionColumns)) {
            ddl.append("partitioned by (");
            for (Column column : partitionColumns) {
                ddl.append("\n    ");
                ddl.append(buildColumn(column));
                ddl.append(",");
            }
            ddl.deleteCharAt(ddl.length() - 1);
            ddl.append("\n)\n");
        }
        ddl.append("lifecycle " + table.getLife() + "\n");
        ddl.append(";\n");
        return ddl.toString();
    }

    private String buildColumn(Column column) {
        String name = column.getName();
        String comment = column.getComment();
        TypeInfo typeInfo = column.getTypeInfo();
        OdpsType odpsType = typeInfo.getOdpsType();
        if (StringUtils.isNotBlank(comment)) {
            return String.format("%s %s comment '%s'", name, typeInfo.getTypeName(), comment);
        } else {
            return String.format("%s %s", name, typeInfo.getTypeName());
        }
    }


    private static List<SqlResultColumn> columnsOf(TableSchema schema) {
        List<SqlResultColumn> columns = new ArrayList<>();
        for (Column column : schema.getAllColumns()) {
            columns.add(new SqlResultColumn(column.getName(), column.getTypeInfo().getTypeName()));
        }
        return columns;
    }

    private static List<Object> valuesOf(Record record, int width) {
        List<Object> row = new ArrayList<>(width);
        for (int i = 0; i < width; i++) {
            row.add(SqlResultValueUtil.normalize(record.get(i)));
        }
        return row;
    }

    private CsvSchema buildCsvSchema(List<SqlResultColumn> columns) {
        CsvSchema.Builder builder = CsvSchema.builder();
        for (SqlResultColumn column : columns) {
            builder.addColumn(column.name());
        }
        return builder.build();
    }


    private void writeCsvCharset(OutputStream outputStream) throws IOException {
        outputStream.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
    }

    private void writeCsvHeader(ObjectWriter writer, OutputStream outputStream, CsvSchema csvSchema) throws IOException {
        List<String> headers = new LinkedList<>();
        for (CsvSchema.Column column : csvSchema) {
            headers.add(column.getName());
        }
        writer.writeValue(outputStream, headers);
    }


    private void csvWrite(ObjectWriter writer, OutputStream outputStream, List<SqlResultColumn> columns, Record record) throws IOException {
        Map<String, Object> newData = new HashMap<>();
        for (SqlResultColumn column : columns) {
            newData.put(column.name(), SqlResultValueUtil.normalize(record.get(column.name())));
        }
        writer.writeValue(outputStream, newData);
    }
}
