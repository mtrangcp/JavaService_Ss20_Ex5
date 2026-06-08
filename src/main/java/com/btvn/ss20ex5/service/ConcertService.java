package com.btvn.ss20ex5.service;

import com.btvn.ss20ex5.client.QrGeneratorClient;
import com.btvn.ss20ex5.mdel.dto.*;
import com.btvn.ss20ex5.mdel.entity.*;
import com.btvn.ss20ex5.repository.BookingOrderRepository;
import com.btvn.ss20ex5.repository.TicketCategoryRepository;
import com.btvn.ss20ex5.security.CustomFanDetails;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ConcertService {

    private final TicketCategoryRepository ticketCategoryRepository;
    private final BookingOrderRepository orderRepository;
    private final QrGeneratorClient qrGeneratorClient;

    public ConcertService(TicketCategoryRepository ticketCategoryRepository,
                          BookingOrderRepository orderRepository,
                          QrGeneratorClient qrGeneratorClient) {
        this.ticketCategoryRepository = ticketCategoryRepository;
        this.orderRepository = orderRepository;
        this.qrGeneratorClient = qrGeneratorClient;
    }

    // Nghiệp vụ 5.1: Xem danh mục vé đang mở bán sử dụng Collectors.groupingBy
    public List<ConcertTicketsDTO> getAvailableTickets() {
        List<TicketCategory> allTickets = ticketCategoryRepository.findAllWithConcert();

        // Sử dụng Stream API filter và gom nhóm groupingBy theo thực thể Concert
        Map<Concert, List<TicketCategory>> groupedMap = allTickets.stream()
                .filter(tc -> tc.getRemainingQuantity() > 0)
                .collect(Collectors.groupingBy(TicketCategory::getConcert));

        // Biến đổi Map thành cấu trúc DTO trả ra Client bằng Stream
        return groupedMap.entrySet().stream()
                .map(entry -> new ConcertTicketsDTO(
                        entry.getKey().getId(),
                        entry.getKey().getName(),
                        entry.getValue().stream()
                                .map(tc -> new TicketCategoryDTO(tc.getId(), tc.getName(), tc.getPrice(), tc.getRemainingQuantity()))
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }

    // Chốt đơn và Lấy mã QR tích hợp Try-Catch Fallback khi lỗi Feign Client
    @Transactional
    public BookingOrder checkout(CheckoutRequest request) {
        CustomFanDetails details = (CustomFanDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        FanAccount currentFan = details.getFanAccount();

        BookingOrder order = new BookingOrder();
        order.setFanAccount(currentFan);

        List<BookingItem> items = request.items().stream().map(dto -> {
            TicketCategory tc = ticketCategoryRepository.findById(dto.ticketCategoryId())
                    .orElseThrow(() -> new RuntimeException("Ticket category not found: " + dto.ticketCategoryId()));

            if (tc.getRemainingQuantity() < dto.quantity()) {
                throw new RuntimeException("Hạng vé " + tc.getName() + " không đủ số lượng tồn kho!");
            }

            // Trừ kho hàng vé tương ứng
            tc.setRemainingQuantity(tc.getRemainingQuantity() - dto.quantity());
            ticketCategoryRepository.save(tc);

            BookingItem item = new BookingItem();
            item.setBookingOrder(order);
            item.setTicketCategory(tc);
            item.setQuantity(dto.quantity());
            item.setSubTotal(tc.getPrice() * dto.quantity());
            return item;
        }).collect(Collectors.toList());

        // Stream API: Tính tổng số tiền bằng mapToDouble().sum()
        double totalAmount = items.stream()
                .mapToDouble(BookingItem::getSubTotal)
                .sum();

        order.setTotalAmount(totalAmount);
        order.setBookingItems(items);

        // Lưu bản ghi order thô trước để có ID truyền đi sang Feign API đối tác
        BookingOrder savedOrder = orderRepository.save(order);

        // Gọi dịch vụ ngoài bằng OpenFeign bọc trong khối Try-Catch hỗ trợ Fallback lỗi thủ công
        try {
            QRRequest qrRequest = new QRRequest(savedOrder.getId(), currentFan.getEmail());
            QRResponse qrResponse = qrGeneratorClient.generateQrCode(qrRequest);

            savedOrder.setQrCodeUrl(qrResponse.qrUrl());
            savedOrder.setStatus(OrderStatus.SUCCESS);
        } catch (Exception feignException) {
            // Khi sập server đối tác hoặc cấu hình lỗi sai URL -> can thiệp Fallback không rollback giao dịch
            savedOrder.setQrCodeUrl(null);
            savedOrder.setStatus(OrderStatus.PENDING_QR != null ? OrderStatus.PENDING_QR : OrderStatus.PENDING_QR);
        }

        return orderRepository.save(savedOrder);
    }
}