package com.commitlens.core.review;

import com.commitlens.core.review.dto.ReviewResponse;
import com.commitlens.core.user.UserMapper;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    private final UserMapper userMapper;

    public ReviewMapper(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                userMapper.toSummary(review.getReviewer()),
                review.getState(),
                review.getSummary(),
                review.getSubmittedAt()
        );
    }
}
