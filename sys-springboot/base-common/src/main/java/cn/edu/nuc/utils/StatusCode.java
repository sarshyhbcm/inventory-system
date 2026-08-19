package cn.edu.nuc.utils;

/**
 * 返回状态码
 */
public class StatusCode {
    //返回成功
    public static final int SUCCESS_CODE = 200;
    //错误状态码
    public static final int ERROR_CODE = 500;
    //无权限
    public static final int NO_LOGIN = 600;
    public static final int NO_AUTH = 700;

    // 采购申请状态：0待审批 1已审批 2拒绝
    public static final String APPLAY_WAIT = "0";
    public static final String APPLAY_DO = "1";
    public static final String APPLAY_RETURN = "2";
    // 采购订单入库状态：0未入库 1已入库
    public static final String ORDER_INTO_NO = "0";
    public static final String ORDER_INTO_HAS = "1";
    // 销售订单确定：1已确定
    public static final String SALE_ORDER_CONFIRM = "1";
    // 销售退货审核：1同意
    public static final String RETURN_APPLAY_DO = "1";
}