package com.flatbuffers.evangelion.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.flatbuffers.evangelion.service.BenchmarkService;

@RestController
public class BenchmarkController {

    private final BenchmarkService service;

    public BenchmarkController(BenchmarkService service) {
        this.service = service;
    }

    @GetMapping(value = "/benchmark", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] benchmark() throws Exception {
        return service.runBenchmark();
    }
}
