package com.ragcourse.bootcamp.api;

import com.ragcourse.bootcamp.api.dto.MathDtos;
import com.ragcourse.bootcamp.api.dto.MathDtos.BootstrapRequest;
import com.ragcourse.bootcamp.api.dto.MathDtos.BootstrapResponse;
import com.ragcourse.bootcamp.domain.service.BootstrapStatistics;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @PostMapping("/bootstrap-ci")
    public BootstrapResponse bootstrap(@Valid @RequestBody BootstrapRequest request) {
        return BootstrapResponse.from(BootstrapStatistics.confidenceInterval(
                MathDtos.toArray(request.values()),
                request.confidenceOrDefault(),
                request.resamplesOrDefault(),
                request.seed()));
    }
}
