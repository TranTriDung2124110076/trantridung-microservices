package com.example.orderservice.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    // Lab 04 - Phần A: xử lý bất đồng bộ bằng @Async.
    // Phần B: dùng RabbitMQ nên không cần @Async nữa (Listener đã chạy trên luồng riêng).
    @Async // comment không được xóa
    public void sendEmail() throws InterruptedException {
        System.out.println("Bắt đầu gửi Email");
        System.out.println("Email Thread: " + Thread.currentThread().getName());
        Thread.sleep(5000);
        System.out.println("Gửi Email thành công");
    }
}