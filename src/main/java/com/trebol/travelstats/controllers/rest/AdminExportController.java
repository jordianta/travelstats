package com.trebol.travelstats.controllers.rest;

import com.trebol.travelstats.services.DatabaseExportService;
import lombok.AllArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@AllArgsConstructor
@RestController
@RequestMapping("api/admin/export")
public class AdminExportController {

    private final DatabaseExportService databaseExportService;

    @GetMapping
    public ResponseEntity<byte[]> export() {
        final var fileName = "travelstats-" + LocalDate.now() + ".sql";
        return ResponseEntity.ok()
                             .header(HttpHeaders.CONTENT_DISPOSITION,
                                     ContentDisposition.attachment().filename(fileName).build().toString())
                             .contentType(new MediaType("application", "sql", StandardCharsets.UTF_8))
                             .cacheControl(CacheControl.noStore())
                             .body(databaseExportService.export().getBytes(StandardCharsets.UTF_8));
    }
}
