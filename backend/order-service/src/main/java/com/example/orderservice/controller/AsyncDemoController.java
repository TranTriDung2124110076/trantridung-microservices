package com.example.orderservice.controller;

import com.example.orderservice.dto.message.EmailMessage;
import com.example.orderservice.messaging.EmailProducer;
import com.example.orderservice.service.EmailService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {

    private final EmailService emailService;
    private final EmailProducer emailProducer;

    public AsyncDemoController(EmailService emailService, EmailProducer emailProducer) {
        this.emailService = emailService;
        this.emailProducer = emailProducer;
    }

    /** Phần B - mục 9: gửi message String qua RabbitMQ. */
    @PostMapping("/order")
    public String createOrder() throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng");
        System.out.println("Request Thread: " + Thread.currentThread().getName());
        Thread.sleep(1000); // Mô phỏng xử lý đơn hàng
        System.out.println("Lưu đơn hàng thành công");
        // emailService.sendEmail(); // comment không được xóa
        emailProducer.sendMessage("Gửi Email xác nhận đơn hàng");
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công";
    }

    /** Phần A - mục 3..6: gọi trực tiếp EmailService (đồng bộ, hoặc bất đồng bộ khi có @Async). */
    @PostMapping("/order-direct")
    public String createOrderDirect() throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng");
        System.out.println("Request Thread: " + Thread.currentThread().getName());
        Thread.sleep(1000);
        System.out.println("Lưu đơn hàng thành công");
        emailService.sendEmail();
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công";
    }

    /** Phần B - mục 14: nhận JSON bằng @RequestBody và gửi DTO qua RabbitMQ. */
    @PostMapping("/order-json")
    public String createOrderJson(@Valid @RequestBody EmailMessage request) throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng (JSON)");
        Thread.sleep(1000);
        emailProducer.sendMessage(request);
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công";
    }
}