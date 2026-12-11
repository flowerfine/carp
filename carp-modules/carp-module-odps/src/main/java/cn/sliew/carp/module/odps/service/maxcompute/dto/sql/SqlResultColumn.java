package cn.sliew.carp.module.odps.service.maxcompute.dto.sql;

public record SqlResultColumn(String name, String type) {

    public static SqlResultColumn untyped(String name) {
        return new SqlResultColumn(name, "string");
    }
}
