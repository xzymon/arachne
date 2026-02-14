package com.xzymon.arachne.controller.v1;

import com.xzymon.arachne.dto.ScrappingRuntimeFlagsSnapshot;
import com.xzymon.arachne.service.runtime.ScrappingRuntimeFlagsService;
import com.xzymon.arachne.service.runtime.ScrappingRuntimeFlagsUpdateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/admin/runtime-flags")
public class ScrappingRuntimeFlagsController {

    private final ScrappingRuntimeFlagsService flagsService;
    private final ScrappingRuntimeFlagsUpdateService updateService;

    public record UpdateRequest(Boolean requestsProcessingActive, Boolean articlesProcessingActive) {}

    @GetMapping
    public ScrappingRuntimeFlagsSnapshot get() {
        return flagsService.getFlags();
    }

    @PatchMapping
    public ResponseEntity<Void> patch(@RequestBody UpdateRequest request) {
        updateService.update(request.requestsProcessingActive(), request.articlesProcessingActive());
        return ResponseEntity.noContent().build();
    }
}
