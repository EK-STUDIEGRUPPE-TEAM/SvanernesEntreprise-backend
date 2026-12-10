package com.example.svanernesentreprisebackend.service;

import com.example.svanernesentreprisebackend.dto.TradeGroupResponse;
import com.example.svanernesentreprisebackend.model.TradeGroup;
import com.example.svanernesentreprisebackend.repository.TradeGroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TradeGroupService {

    @Autowired
    private TradeGroupRepository tradeGroupRepository;

    // Henter alle faggrupper og deres timepriser
    public List<TradeGroupResponse> getAllTradeGroups() {

        List<TradeGroupResponse> responses = new ArrayList<>();

        for (TradeGroup tradeGroup : tradeGroupRepository.findAll()) {
            responses.add(toResponse(tradeGroup));
        }

        return responses;
    }

    // Opdaterer timeprisen for en bestemt faggruppe
    public TradeGroupResponse updateHourlyRate(Long id, double hourlyRate) {

        TradeGroup tradeGroup =
                tradeGroupRepository.findById(id).orElse(null);

        if (tradeGroup == null) {
            return null;
        }

        tradeGroup.setHourlyRate(hourlyRate);
        tradeGroupRepository.save(tradeGroup);

        return toResponse(tradeGroup);
    }

    private TradeGroupResponse toResponse(TradeGroup tradeGroup) {

        TradeGroupResponse response = new TradeGroupResponse();
        response.setId(tradeGroup.getId());
        response.setName(tradeGroup.getName());
        response.setHourlyRate(tradeGroup.getHourlyRate());

        return response;
    }
}