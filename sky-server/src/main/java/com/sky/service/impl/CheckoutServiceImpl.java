package com.sky.service.impl;

import com.sky.dto.CheckoutSubmitDTO;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.Prescription;
import com.sky.entity.VoucherOrder;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.*;
import com.sky.service.CheckoutService;
import com.sky.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CheckoutServiceImpl implements CheckoutService {

    private static final String SHOP_STATUS = "SHOP_STATUS";

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private CheckoutMapper checkoutMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private PrescriptionMapper prescriptionMapper;

    @Autowired
    private VoucherMapper voucherMapper;

    @Autowired
    private VoucherOrderMapper voucherOrderMapper;

    @Autowired
    private RedisTemplate redisTemplate;

    @Override
    public CheckoutPreviewVO preview(Long userId, Long storeId) {
        List<CartItemVO> items = cartMapper.listByUser(userId, storeId);
        if (items.isEmpty()) {
            throw new OrderBusinessException("购物车为空，先去挑选药品");
        }

        BigDecimal total = items.stream()
                .map(i -> i.getAmount() == null ? BigDecimal.ZERO : i.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Object status = redisTemplate.opsForValue().get(SHOP_STATUS);

        CheckoutPreviewVO vo = new CheckoutPreviewVO();
        vo.setItems(items);
        vo.setTotalAmount(total);
        vo.setDeliveryFee(BigDecimal.ZERO);
        vo.setPayAmount(total);
        vo.setShopOpen(status != null && Integer.valueOf(1).equals(status) ? 1 : 0);
        vo.setStoreId(storeId);
        vo.setNeedPrescription(items.stream().anyMatch(i -> i.getRxFlag() != null && i.getRxFlag() == 1));
        vo.setAvailableVouchers(availableVouchers(userId, total));
        return vo;
    }

    /**
     * 本单可用的券：未使用、未过期、且满足门槛，按面额从大到小
     */
    private List<MyVoucherVO> availableVouchers(Long userId, BigDecimal total) {
        LocalDateTime now = LocalDateTime.now();
        return voucherOrderMapper.listByUser(userId).stream()
                .filter(v -> Integer.valueOf(0).equals(v.getStatus()))
                .filter(v -> v.getEndTime() == null || v.getEndTime().isAfter(now))
                .filter(v -> v.getPayValue() == null || total.compareTo(v.getPayValue()) >= 0)
                .sorted(Comparator.comparing(MyVoucherVO::getActualValue).reversed())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CheckoutResultVO submit(Long userId, CheckoutSubmitDTO dto) {
        Long storeId = dto.getStoreId() == null ? 1L : dto.getStoreId();
        int deliveryType = dto.getDeliveryType() == null ? 1 : dto.getDeliveryType();

        List<CartItemVO> items = cartMapper.listByUser(userId, storeId);
        if (items.isEmpty()) {
            throw new OrderBusinessException("购物车为空");
        }

        if (deliveryType == 1) {
            if (isBlank(dto.getConsignee()) || isBlank(dto.getPhone()) || isBlank(dto.getAddress())) {
                throw new OrderBusinessException("请填写完整的收货信息");
            }
        }

        // 含处方药时，必须提供已审核通过的处方
        boolean hasRx = items.stream().anyMatch(i -> i.getRxFlag() != null && i.getRxFlag() == 1);
        if (hasRx) {
            if (dto.getPrescriptionId() == null) {
                throw new OrderBusinessException("本单含处方药，请先上传处方");
            }
            Prescription rx = prescriptionMapper.getById(dto.getPrescriptionId());
            if (rx == null || !rx.getUserId().equals(userId)) {
                throw new OrderBusinessException("处方不存在");
            }
            if (rx.getStatus() == null || rx.getStatus() != 1) {
                throw new OrderBusinessException("处方尚未通过药师审核，暂不能下单");
            }
        }

        BigDecimal total = BigDecimal.ZERO;
        for (CartItemVO item : items) {
            total = total.add(item.getAmount() == null ? BigDecimal.ZERO : item.getAmount());
        }

        // ---------- 用券 ----------
        BigDecimal discount = BigDecimal.ZERO;
        Long voucherId = null;
        Long voucherOrderId = dto.getVoucherOrderId();

        if (voucherOrderId != null) {
            VoucherOrder vo = voucherOrderMapper.getById(voucherOrderId);
            if (vo == null || !userId.equals(vo.getUserId())) {
                throw new OrderBusinessException("优惠券不存在");
            }
            if (!Integer.valueOf(0).equals(vo.getStatus())) {
                throw new OrderBusinessException("该券已使用或已失效");
            }

            VoucherVO voucher = voucherMapper.getById(vo.getVoucherId());
            if (voucher == null) {
                throw new OrderBusinessException("优惠券不存在");
            }
            if (voucher.getEndTime() != null && voucher.getEndTime().isBefore(LocalDateTime.now())) {
                throw new OrderBusinessException("该券已过期");
            }
            if (voucher.getPayValue() != null && total.compareTo(voucher.getPayValue()) < 0) {
                throw new OrderBusinessException("未满 " + voucher.getPayValue().stripTrailingZeros().toPlainString() + " 元，不能使用该券");
            }

            // 抵扣不能超过订单金额
            discount = voucher.getActualValue() == null ? BigDecimal.ZERO : voucher.getActualValue().min(total);
            voucherId = vo.getVoucherId();

            int used = voucherOrderMapper.markUsed(voucherOrderId);
            if (used == 0) {
                throw new OrderBusinessException("该券已被使用");
            }
        }

        BigDecimal payAmount = total.subtract(discount);

        // 先扣库存（条件更新，失败即回滚整单）
        for (CartItemVO item : items) {
            int rows = checkoutMapper.deductStock(storeId, item.getMedicineId(), item.getNumber());
            if (rows == 0) {
                throw new OrderBusinessException("「" + item.getName() + "」库存不足，请调整数量");
            }
        }

        Orders order = new Orders();
        order.setNumber(genOrderNumber());
        order.setStatus(1);
        order.setUserId(userId);
        order.setOrderTime(LocalDateTime.now());
        order.setPayMethod(dto.getPayMethod() == null ? 1 : dto.getPayMethod());
        order.setPayStatus(0);
        order.setAmount(payAmount);
        order.setRemark(dto.getRemark());
        order.setDeliveryType(deliveryType);
        order.setStoreId(storeId);
        order.setDiscountAmount(discount);
        order.setVoucherId(voucherId);
        order.setVoucherOrderId(voucherOrderId);
        order.setPrescriptionId(dto.getPrescriptionId());

        if (deliveryType == 1) {
            order.setConsignee(dto.getConsignee());
            order.setPhone(dto.getPhone());
            order.setAddress(dto.getAddress());
        } else {
            order.setConsignee(dto.getConsignee());
            order.setPhone(dto.getPhone());
            order.setPickupCode(genPickupCode());
            order.setAddress("门店自取");
        }

        checkoutMapper.insertOrder(order);

        List<OrderDetail> details = new ArrayList<>();
        for (CartItemVO item : items) {
            OrderDetail d = new OrderDetail();
            d.setName(item.getName());
            d.setImage(item.getImage());
            d.setOrderId(order.getId());
            d.setDishId(item.getMedicineId());
            d.setNumber(item.getNumber());
            d.setAmount(item.getAmount());
            details.add(d);
        }
        orderDetailMapper.insertBatch(details);

        cartMapper.deleteByUser(userId);

        log.info("下单成功：number={}, userId={}, 原价={}, 抵扣={}, 应付={}",
                order.getNumber(), userId, total, discount, payAmount);

        return new CheckoutResultVO(order.getId(), order.getNumber(), order.getPickupCode(), payAmount);
    }

    @Override
    public void pay(Long userId, String orderNumber) {
        Orders order = checkoutMapper.getByNumber(orderNumber);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new OrderBusinessException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new OrderBusinessException("该订单当前状态不可支付");
        }
        checkoutMapper.paySuccess(orderNumber);
        log.info("模拟支付成功：number={}", orderNumber);
    }

    @Override
    public OrderDetailVO detail(Long userId, Long orderid) {
        Orders orders = checkoutMapper.getById(orderid);
        if (orders == null || !Objects.equals(orders.getUserId(), userId)) {
            throw new OrderBusinessException("订单不存在！");
        }
        List<OrderDetail> list = orderDetailMapper.getByOrderId(orderid);
        OrderDetailVO orderDetailVO = new OrderDetailVO();
        BeanUtils.copyProperties(orders, orderDetailVO);
        orderDetailVO.setOrderDetailList(list);
        return orderDetailVO;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String genOrderNumber() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return time + String.format("%04d", new Random().nextInt(10000));
    }

    private String genPickupCode() {
        return String.format("%06d", new Random().nextInt(1000000));
    }
}
