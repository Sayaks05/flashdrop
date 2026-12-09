package com.flashdrop.catalog;


import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/drops")
@RequiredArgsConstructor
public class DropController {
    private final DropService dropService;

    @PostMapping
    public ResponseEntity<Long>createDrop(@RequestBody CreateDropRequest request){
            Long id = dropService.createDrop(request);
            return ResponseEntity.created(URI.create("/api/drops/" + id)).body(id);
    }

}
