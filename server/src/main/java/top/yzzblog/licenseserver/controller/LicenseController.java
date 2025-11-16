package top.yzzblog.licenseserver.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import top.yzzblog.licenseserver.dto.LicenseVerifyRequest;
import top.yzzblog.licenseserver.dto.LicenseVerifyResponse;
import top.yzzblog.licenseserver.service.LicenseService;

import javax.validation.Valid;

@RestController
@RequestMapping("/license")
@CrossOrigin(origins = "*")
@Validated
public class LicenseController {

    @Autowired
    private LicenseService licenseService;

    @PostMapping("/verify")
    public ResponseEntity<LicenseVerifyResponse> verifyLicense(@Valid @RequestBody LicenseVerifyRequest request) {
        LicenseVerifyResponse response = licenseService.verifyLicense(request);
        return ResponseEntity.ok(response);
    }
}

