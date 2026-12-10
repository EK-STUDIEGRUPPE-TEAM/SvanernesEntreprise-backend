package com.example.svanernesentreprisebackend.controller;

import com.example.svanernesentreprisebackend.dto.TradeGroupRequest;
import com.example.svanernesentreprisebackend.dto.TradeGroupResponse;
import com.example.svanernesentreprisebackend.service.TradeGroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/trade-groups")
@CrossOrigin
public class AdminTradeGroupController {

    @Autowired
    private TradeGroupService tradeGroupService;

    // Henter alle faggrupper
    @GetMapping
    public ResponseEntity<List<TradeGroupResponse>> getAllTradeGroups() {

        return ResponseEntity.ok(tradeGroupService.getAllTradeGroups());
    }

    // Ændrer timeprisen for en faggruppe
    @PutMapping("/{id}")
    public ResponseEntity<TradeGroupResponse> updateHourlyRate(
            @PathVariable Long id,
            @RequestBody TradeGroupRequest request) {

        // Kontrollerer, at timeprisen er gyldig
        if (request.getHourlyRate() == null
                || !Double.isFinite(request.getHourlyRate())
                || request.getHourlyRate() <= 0) {
            return ResponseEntity.badRequest().build();
        }

        TradeGroupResponse response =
                tradeGroupService.updateHourlyRate(id, request.getHourlyRate());

        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }
}