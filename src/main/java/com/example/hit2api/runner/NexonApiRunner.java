package com.example.hit2api.runner;
import com.example.hit2api.api.NexonApi;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Component
public class NexonApiRunner implements CommandLineRunner {

    private final NexonApi nexonApi;

    public NexonApiRunner(NexonApi nexonApi) {
        this.nexonApi = nexonApi;
    }

    @Override
    public void run(String... args) {

        // 아이디기반 key 수집
//        nexonApi.fetchAndSaveOcid();
//         key 기반 데이터수집
        nexonApi.fetchAndUpdateCharacterInfo();
    }
}
