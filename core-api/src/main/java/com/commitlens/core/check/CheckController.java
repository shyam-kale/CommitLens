package com.commitlens.core.check;

import com.commitlens.core.check.dto.CheckResponse;
import com.commitlens.core.check.dto.UpsertCheckRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pulls/{pullRequestId}/checks")
@RequiredArgsConstructor
@Tag(name = "Checks", description = "CI status checks reported against a pull request")
public class CheckController {

    private final CheckService checkService;
    private final CheckMapper checkMapper;

    @PutMapping
    public ResponseEntity<CheckResponse> upsert(
            @PathVariable Long pullRequestId,
            @Valid @RequestBody UpsertCheckRequest request) {

        Check check = checkService.upsert(pullRequestId, request);
        return ResponseEntity.ok(checkMapper.toResponse(check));
    }

    @GetMapping
    public ResponseEntity<List<CheckResponse>> list(@PathVariable Long pullRequestId) {
        List<CheckResponse> checks = checkService.listForPullRequest(pullRequestId).stream()
                .map(checkMapper::toResponse)
                .toList();
        return ResponseEntity.ok(checks);
    }
}
