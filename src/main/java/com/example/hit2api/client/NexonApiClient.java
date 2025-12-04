package com.example.hit2api.client;

import com.example.hit2api.entity.NexonApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.ResponseEntity;

@FeignClient(name = "nexonApiClient", url = "https://open.api.nexon.com/hit2/v1")
public interface NexonApiClient {

    @GetMapping("/id")
    ResponseEntity<NexonApiResponse> getCharacterId(
        @RequestParam("character_name") String characterName,
        @RequestHeader("x-nxopen-api-key") String apiKey
    );

    @GetMapping("/character/basic")
    ResponseEntity<NexonApiResponse> getCharacterBasic(
        @RequestParam("ocid") String ocid,
        @RequestHeader("x-nxopen-api-key") String apiKey
    );
}
