package com.xzymon.arachne.controller.v1;

import com.xzymon.arachne.service.ListEntryEnhancingManagementService;
import com.xzymon.arachne.service.enhance.Enhancer;
import com.xzymon.arachne.service.enhance.ListEntryEnhancer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/enhance")
@RequiredArgsConstructor
@Slf4j
public class EnhancerController {

    private final List<Enhancer> enhancers = List.of(ListEntryEnhancer.getInstance());
    private final ListEntryEnhancingManagementService listEntryEnhancingManagementService;

    @GetMapping("/{name}")
    public ResponseEntity<Void> trigger(@PathVariable String name, @RequestParam int maxId) {
        Enhancer enhancer = enhancers.stream()
                .filter(e -> e.getName().equals(name))
                .findFirst()
                .orElse(null);

        if (enhancer == null) {
            log.warn("No enhancer found with name '{}'", name);
            return ResponseEntity.notFound().build();
        }

        log.info("Triggering enhancer '{}' with maxId={}", name, maxId);
        listEntryEnhancingManagementService.runEnhancer(enhancer, maxId);
        return ResponseEntity.ok().build();
    }
}
