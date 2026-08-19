package cn.edu.nuc.web.purchase_apply.entity;

import lombok.Data;

@Data
public class ApplyParm {
    private Integer applyId;
    // 0：同意 1：拒绝
    private String type;
    // 审批备注
    private String reason;
    private String approveUser;
}