package cn.sliew.carp.module.odps.service.maxcompute.dto.sql;

import com.aliyun.odps.data.AbstractChar;
import com.aliyun.odps.data.Binary;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public enum SqlResultValueUtil {
    ;

    public static Object normalize(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof byte[] bytes) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
        if (value instanceof AbstractChar<?> character) {
            return character.getValue();
        }
        if (value instanceof Binary binary) {
            return Base64.getEncoder().encodeToString(binary.data());
        }
        return value;
    }
}
