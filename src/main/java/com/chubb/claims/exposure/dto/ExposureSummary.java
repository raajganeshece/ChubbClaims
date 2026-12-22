package com.chubb.claims.exposure.dto;

import java.util.List;

public record ExposureSummary(List<MarketExposureView> markets) {
}
