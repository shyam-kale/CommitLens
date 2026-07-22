package com.commitlens.core.repository.dto;

import com.commitlens.core.repository.RepositoryVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateRepositoryRequest(

        @NotBlank(message = "Repository name is required")
        @Size(min = 1, max = 100)
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Repository name may only contain letters, numbers, dots, hyphens, and underscores")
        String name,

        @Size(max = 500)
        String description,

        @NotNull(message = "Visibility must be specified")
        RepositoryVisibility visibility
) {
}
