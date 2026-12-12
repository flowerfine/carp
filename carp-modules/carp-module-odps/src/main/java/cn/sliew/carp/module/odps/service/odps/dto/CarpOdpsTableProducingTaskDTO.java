package cn.sliew.carp.module.odps.service.odps.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CarpOdpsTableProducingTaskDTO implements Serializable {

    public String taskId;

    public String taskName;
}
