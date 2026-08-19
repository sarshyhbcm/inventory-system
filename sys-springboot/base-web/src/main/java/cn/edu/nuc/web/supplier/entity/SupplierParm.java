package cn.edu.nuc.web.supplier.entity;

import lombok.Data;

@Data
public class SupplierParm {
    private Long currentPage;
    private Long pageSize;
    private String supplierName;
    private String linkUser;
    private String linkPhone;
}