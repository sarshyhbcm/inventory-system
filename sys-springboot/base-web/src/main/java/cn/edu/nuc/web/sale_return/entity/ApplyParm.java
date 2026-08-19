package cn.edu.nuc.web.sale_return.entity;

import lombok.Data;
import org.apache.ibatis.type.Alias;

@Data
@Alias("saleReturnApplyParm")
public class ApplyParm {
    private String returnId;
    // 1同意 2拒绝
    private String type;
    private String applyUser;
    private String applyDesc;
}
