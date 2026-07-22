package com.commitlens.core.user;

import com.commitlens.core.user.dto.UserSummaryDto;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserSummaryDto toSummary(User user) {
        if (user == null) {
            return null;
        }
        return new UserSummaryDto(user.getId(), user.getUsername(), user.getAvatarUrl());
    }
}
