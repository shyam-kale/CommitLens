package com.commitlens.core.check;

import com.commitlens.core.check.dto.CheckResponse;
import org.springframework.stereotype.Component;

@Component
public class CheckMapper {

    public CheckResponse toResponse(Check check) {
        return new CheckResponse(
                check.getId(),
                check.getName(),
                check.getStatus(),
                check.getDetailsUrl(),
                check.getStartedAt(),
                check.getCompletedAt()
        );
    }
}
