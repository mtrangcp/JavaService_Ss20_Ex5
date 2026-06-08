package com.btvn.ss20ex5.client;

import com.btvn.ss20ex5.mdel.dto.QRRequest;
import com.btvn.ss20ex5.mdel.dto.QRResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "qrGeneratorClient", url = "${feign.client.config.qrGeneratorClient.url}")
public interface QrGeneratorClient {

    @PostMapping("/generate-qr")
    QRResponse generateQrCode(@RequestBody QRRequest request);
}