package cn.sliew.carp.module.odps.service.maxcompute.dto.sql;

import java.util.List;

public record SqlResultPageResult(List<SqlResultColumn> columns,
                                  List<List<Object>> rows,
                                  long totalRowCount,
                                  Integer pageNum,
                                  Integer pageSize) {
}