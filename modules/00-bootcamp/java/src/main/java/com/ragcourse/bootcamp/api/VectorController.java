package com.ragcourse.bootcamp.api;

import com.ragcourse.bootcamp.api.dto.MathDtos;
import com.ragcourse.bootcamp.api.dto.MathDtos.SimilarityRequest;
import com.ragcourse.bootcamp.api.dto.MathDtos.SimilarityResponse;
import com.ragcourse.bootcamp.domain.model.SimilarityMetric;
import com.ragcourse.bootcamp.domain.service.VectorMath;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vectors")
public class VectorController {

    @PostMapping("/similarity")
    public SimilarityResponse similarity(@Valid @RequestBody SimilarityRequest request) {
        SimilarityMetric metric = SimilarityMetric.fromWireValue(request.metricOrDefault());
        double value = VectorMath.similarity(MathDtos.toArray(request.a()), MathDtos.toArray(request.b()), metric);
        return new SimilarityResponse(metric.wireValue(), value);
    }
}
