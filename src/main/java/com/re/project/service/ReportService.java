package com.re.project.service;

import com.re.project.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;

    public Double totalRevenue() {
        return reportRepository.totalRevenue();
    }

    public Long totalConfirmedBookings() {
        return reportRepository.totalConfirmedBookings();
    }

    public Long totalCancelledBookings() {
        return reportRepository.totalCancelledBookings();
    }

    public Object revenueByMovie() {
        return reportRepository.revenueByMovie();
    }
}