package com.commitlens.core.repository.dto;

import com.commitlens.core.repository.CollaboratorRole;
import com.commitlens.core.user.dto.UserSummaryDto;

public record CollaboratorResponse(Long id, UserSummaryDto user, CollaboratorRole role) {}
