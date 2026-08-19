package cn.edu.nuc.web.pay.controller;

import cn.edu.nuc.web.pay.config.AliPayConfig;
import cn.edu.nuc.web.sale_order.entity.SaleOrder;
import cn.edu.nuc.web.sale_order.service.SaleOrderService;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/alipay")
public class AliPayController {

    // 支付宝沙箱网关地址
    private static final String GATEWAY_URL = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private static final String FORMAT = "JSON";
    private static final String CHARSET = "UTF-8";
    // 签名方式
    private static final String SIGN_TYPE = "RSA2";

    @Autowired
    private AliPayConfig aliPayConfig;

    @Autowired
    private SaleOrderService saleOrderService;

    // 电脑网站支付：返回支付宝支付页面（浏览器直接访问这个地址）
    @GetMapping("/pay")
    public void pay(String orderNo, HttpServletResponse httpResponse) throws Exception {
        SaleOrder order = saleOrderService.getById(orderNo);
        if (order == null) {
            httpResponse.setContentType("text/plain;charset=" + CHARSET);
            httpResponse.getWriter().write("订单不存在");
            return;
        }
        if (!"1".equals(order.getStatus())) {
            httpResponse.setContentType("text/plain;charset=" + CHARSET);
            httpResponse.getWriter().write("订单未确认，不能收款");
            return;
        }
        if ("1".equals(order.getPayStatus())) {
            httpResponse.setContentType("text/plain;charset=" + CHARSET);
            httpResponse.getWriter().write("该订单已完成支付，请勿重复支付");
            return;
        }
        AlipayClient alipayClient = new DefaultAlipayClient(GATEWAY_URL,
                aliPayConfig.getAppId(),
                aliPayConfig.getAppPrivateKey(),
                FORMAT, CHARSET,
                aliPayConfig.getAlipayPublicKey(),
                SIGN_TYPE);
        AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
        request.setNotifyUrl(aliPayConfig.getNotifyUrl());
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", order.getOrderId());
        bizContent.put("total_amount", order.getSalePrice().toString());
        bizContent.put("subject", "销售订单-" + order.getOrderId());
        bizContent.put("product_code", "FAST_INSTANT_TRADE_PAY");
        request.setBizContent(bizContent.toString());
        // 支付完成后浏览器跳回前端销售订单页
        request.setReturnUrl("http://localhost:8081/sale");

        String form;
        try {
            form = alipayClient.pageExecute(request).getBody();
        } catch (AlipayApiException e) {
            e.printStackTrace();
            return;
        }
        httpResponse.setContentType("text/html;charset=" + CHARSET);
        httpResponse.getWriter().write(form);
        httpResponse.getWriter().flush();
        httpResponse.getWriter().close();
    }

    // 支付宝异步通知：验签通过后更新订单支付状态，必须返回 success
    @PostMapping("/notify")
    public String payNotify(HttpServletRequest request) throws Exception {
        Map<String, String> params = new HashMap<>();
        Map<String, String[]> requestParams = request.getParameterMap();
        for (String name : requestParams.keySet()) {
            params.put(name, request.getParameter(name));
        }

        String tradeStatus = params.get("trade_status");
        // 非成功交易直接返回 success，避免支付宝一直重试
        if (!"TRADE_SUCCESS".equals(tradeStatus) && !"TRADE_FINISHED".equals(tradeStatus)) {
            return "success";
        }

        // 验签
        String sign = params.get("sign");
        String content = AlipaySignature.getSignCheckContentV1(params);
        boolean checkSignature = AlipaySignature.rsa256CheckContent(
                content, sign, aliPayConfig.getAlipayPublicKey(), CHARSET);
        if (!checkSignature) {
            return "failure";
        }

        String orderId = params.get("out_trade_no");
        String alipayTradeNo = params.get("trade_no");
        String payTime = params.get("gmt_payment");
        String totalAmount = params.get("total_amount");

        SaleOrder order = saleOrderService.getById(orderId);
        if (order == null) {
            return "failure";
        }
        // 金额校验：支付宝返回的金额必须和订单实际销售金额一致
        if (order.getSalePrice() == null
                || order.getSalePrice().compareTo(new BigDecimal(totalAmount)) != 0) {
            return "failure";
        }
        // 幂等：已经支付过就直接返回 success（支付宝会重复通知）
        if ("1".equals(order.getPayStatus())) {
            return "success";
        }

        // 更新订单支付状态
        SaleOrder update = new SaleOrder();
        update.setOrderId(orderId);
        update.setPayStatus("1");
        update.setPayTradeNo(alipayTradeNo);
        update.setPayTime(payTime);
        saleOrderService.updateById(update);

        System.out.println("订单 " + orderId + " 支付成功，支付宝交易号：" + alipayTradeNo);
        return "success";
    }
}
