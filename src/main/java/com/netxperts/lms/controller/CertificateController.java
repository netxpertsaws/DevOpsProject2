package com.netxperts.lms.controller;

import com.netxperts.lms.model.Certificate;
import com.netxperts.lms.service.CertificateService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/verify-certificate")
    public String verifyForm() {
        return "verify-certificate";
    }

    @GetMapping("/verify-certificate/{code}")
    public String verifyCertificate(@PathVariable String code, Model model) {
        Optional<Certificate> certificate = certificateService.findByVerificationCode(code);
        
        if (certificate.isEmpty()) {
            certificate = certificateService.findByCertificateNumber(code);
        }
        
        if (certificate.isPresent()) {
            model.addAttribute("certificate", certificate.get());
            model.addAttribute("verified", true);
        } else {
            model.addAttribute("verified", false);
            model.addAttribute("error", "Certificate not found. Please check the verification code.");
        }
        
        return "verify-certificate";
    }

    @PostMapping("/verify-certificate")
    public String verifyCertificatePost(@RequestParam String code) {
        return "redirect:/verify-certificate/" + code;
    }
}
