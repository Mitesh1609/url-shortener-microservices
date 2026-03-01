package com.example.service;

import com.example.model.Click;
import com.example.repository.ClickRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class AnalyticsService {

    @Autowired
    private ClickRepository clickRepository;

    @Transactional
    public void saveClicksBatch(List<Click> clicks) {
        clickRepository.saveAll(clicks);
        log.info("Saved {} clicks to database", clicks.size());
    }

    public Long getClickCount(String shortCode) {
        return clickRepository.countByShortCode(shortCode);
    }
}