package com.btvn.ss20ex5.config;

import com.btvn.ss20ex5.mdel.entity.Concert;
import com.btvn.ss20ex5.mdel.entity.TicketCategory;
import com.btvn.ss20ex5.repository.TicketCategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TicketCategoryRepository ticketCategoryRepository;

    public DataInitializer(TicketCategoryRepository ticketCategoryRepository) {
        this.ticketCategoryRepository = ticketCategoryRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (ticketCategoryRepository.count() == 0) {
            Concert concert = new Concert();
            concert.setName("Born Pink World Tour");
            concert.setShowDate(LocalDateTime.now().plusDays(30));
            concert.setLocation("Sân vận động Mỹ Đình");

            TicketCategory vvip = new TicketCategory();
            vvip.setConcert(concert); vvip.setName("VVIP"); vvip.setPrice(350.0); vvip.setRemainingQuantity(10);

            TicketCategory vip = new TicketCategory();
            vip.setConcert(concert); vip.setName("VIP"); vip.setPrice(200.0); vip.setRemainingQuantity(50);

            TicketCategory ga = new TicketCategory();
            ga.setConcert(concert); ga.setName("GA"); ga.setPrice(80.0); ga.setRemainingQuantity(0); // Hết vé, không hiển thị khi gom nhóm

            ticketCategoryRepository.saveAll(List.of(vvip, vip, ga));
        }
    }
}