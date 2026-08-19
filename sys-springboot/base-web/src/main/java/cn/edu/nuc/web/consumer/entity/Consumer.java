package cn.edu.nuc.web.consumer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("consumer")
public class Consumer implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "consumer_id", type = IdType.AUTO)
    private Integer consumerId;
    private String consumerName;
    private String address;
    private String linkUser;
    private String linkPhone;
    private String email;
    private String postalCode;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date createTime;
}