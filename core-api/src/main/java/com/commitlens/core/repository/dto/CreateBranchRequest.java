package com.commitlens.core.repository.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateBranchRequest(
        @NotBlank(message = "Branch name is required")
        @Size(max = 255)
        @Pattern(regexp = "^[a-zA-Z0-9._/-]+$", message = "Branch name contains invalid characters")
        String name,

        String fromBranch
) {}
