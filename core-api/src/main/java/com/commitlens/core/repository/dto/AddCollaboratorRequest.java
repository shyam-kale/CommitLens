package com.commitlens.core.repository.dto;

import com.commitlens.core.repository.CollaboratorRole;
import jakarta.validation.constraints.NotBlank;

public record AddCollaboratorRequest(
        @NotBlank String username,
        CollaboratorRole role
) {}
