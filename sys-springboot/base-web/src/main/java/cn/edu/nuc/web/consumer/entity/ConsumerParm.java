package cn.edu.nuc.web.consumer.entity;

import lombok.Data;

@Data
public class ConsumerParm {
    private Long currentPage;
    private Long pageSize;
    private String consumerName;
    private String linkUser;
    private String linkPhone;
}