package com.projeto.backend.services;

import com.projeto.backend.dto.DashboardQuery;
import com.projeto.backend.dto.DashboardResponse;
import java.util.UUID;

public interface DashboardService {

    DashboardResponse getDashboard(UUID userId, DashboardQuery query);
}
