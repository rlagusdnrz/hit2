package com.example.hit2api.api;

import com.example.hit2api.client.NexonApiClient;
import com.example.hit2api.entity.NexonApiResponse;
import com.example.hit2api.repository.UserRepository;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;

import com.example.hit2api.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@RequiredArgsConstructor
@Slf4j
@Service
public class NexonApi {

    private final NexonApiClient nexonApiClient;
    private final UserRepository userRepository;

    private static final String API_KEY_1 = "test_006a5c4437cd9328a75f32b6bf7b077c9b7141e7bc2d0a88c87b38627467fe65ea80dde98041295488e87e639e00e370";
    private static final String API_KEY_2 = "test_b1e42a92188d6c8cabcfbb1ab5ea6446af96c14c29eda535b52a6e80d9facf37efe8d04e6d233bd35cf2fabdeb93fb0d";
    private static final String API_KEY_3 = "test_386d04237cabe5230a8681c1801eee560195fb604d9f8eab66fbe4bca3747c33efe8d04e6d233bd35cf2fabdeb93fb0d";
    private static final String API_KEY_4 = "test_386d04237cabe5230a8681c1801eee56604662a1f52dde86d299e9060bc48154efe8d04e6d233bd35cf2fabdeb93fb0d";

//
//    public void fetchAndSaveNonOcid(List<String> characterNames) {
//        List<User> users = userRepository.findAll();
//        Set<String> existingNames = users.stream()
//            .map(User::getPreNickname)
//            .collect(Collectors.toSet());
//
//        for (String name : characterNames) {
//            if (!existingNames.contains(name)) {
//                User user = User.builder()
//                    .preNickname(name)
//                    .build();
//                userRepository.save(user);
//                log.info("Saved new user with preNickname: {}", name);
//            } else {
//                log.info("User with preNickname {} already exists. Skipping.", name);
//            }
//        }
//    }
//
//
    public void fetchAndSaveOcid() {
        List<String> apiKeys = List.of(API_KEY_1, API_KEY_2, API_KEY_3, API_KEY_4);
        List<User> users = userRepository.findAll()
            .stream()
            .filter(u -> u.getUserKey() == null)
            .toList();

        int threadCount = apiKeys.size();
        int batchSize = (int) Math.ceil((double) users.size() / threadCount);

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            List<User> partition = users.stream()
                .skip((long) i * batchSize)
                .limit(batchSize)
                .toList();
            final String apiKey = apiKeys.get(i);

            executor.submit(() -> {
                for (User user : partition) {
                    try {
                        String characterName = user.getPreNickname();
                        ResponseEntity<NexonApiResponse> response = nexonApiClient.getCharacterId(characterName, apiKey);

                        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                            String ocid = response.getBody().getOcid();
                            user.setUserKey(ocid);
                            userRepository.save(user);
                            log.info("[{}] {} : {}", apiKey, characterName, ocid);
                        }

                        Thread.sleep(500); // 0.5초 간격
                    } catch (Exception e) {
                        log.warn("[{}] Failed to fetch for {} : {}", apiKey, user.getPreNickname(), e.getMessage());
                    }
                }
            });
        }

        executor.shutdown();
    }


    @Transactional
    public void fetchAndUpdateCharacterInfo() {
        List<String> apiKeys = List.of(API_KEY_1, API_KEY_2, API_KEY_3, API_KEY_4);
        List<User> users = userRepository.findAll()
            .stream()
            .filter(u -> u.getCharacterDateCreate() == null && u.getUserKey() != null)
            .toList();

        int threadCount = apiKeys.size();
        int batchSize = (int) Math.ceil((double) users.size() / threadCount);

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            final String apiKey = apiKeys.get(i);
            List<User> partition = users.stream()
                .skip((long) i * batchSize)
                .limit(batchSize)
                .toList();

            executor.submit(() -> {
                for (User user : partition) {
                    try {
                        Thread.sleep(500); // 0.5초 간격
                        ResponseEntity<NexonApiResponse> response = nexonApiClient.getCharacterBasic(user.getUserKey(), apiKey);

                        System.out.print(user.getPreNickname() + ",  ");

                        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                            NexonApiResponse characterInfo = response.getBody();

                            user.setCharacterDateCreate(characterInfo.getCharacterDateCreate());
                            user.setCharacterDateLastLogout(characterInfo.getCharacterLastLogout());
                            user.setCharacterClassGroupName(characterInfo.getCharacterClassGroupName());

                            // 즉시 저장 (개별 저장이 더 안전할 수 있음)
                            userRepository.save(user);
                            log.info("[{}] Updated user: {}", apiKey, user.getPreNickname());
                        }
                    } catch (Exception e) {
                        log.warn("[{}] Failed to fetch character info for {}: {}", apiKey, user.getPreNickname(), e.getMessage());
                    }
                }
            });
        }

        executor.shutdown();
    }

//
//    @Transactional
//    public void fetchAndSaveOcid2(List<String> characterNames) {
//        // 생성일자가 null인 유저들의 preNickname을 필터링
//        List<User> users = userRepository.findAll();
//
//        List<User> unknownUsers = users.stream().filter(u -> u.getCharacterDateCreate() == null).toList();
//
//        for (User unknownUser : unknownUsers) {
//            String characterName = unknownUser.getPreNickname();
//            // 생성일자가 null이 아닌 유저는 스킵
//            try {
//                // API 호출
//                ResponseEntity<NexonApiResponse> response = nexonApiClient.getCharacterId(unknownUser.getPreNickname(),
//                    API_KEY_1);
//
//                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
//                    String ocid = response.getBody().getOcid();
//
//                    // 1초 대기
//                    Thread.sleep(1000);
//
//                    // User 엔티티 생성 및 저장
//                    User user = User.builder()
//                        .userKey(ocid)  // ocid 값을 userKey 필드에 저장
//                        .characterDateCreate(null)
//                        .characterDateLastLogout(null)
//                        .characterLevel(null)
//                        .characterClassGroupName(null)
//                        .preNickname(characterName)
//                        .build();
//
//                    userRepository.save(user);
//                    log.info("Successfully saved OCID for character: {}", characterName);
//                }
//            } catch (Exception e) {
//                // 오류 발생 시 로그 출력 후 스킵
//                log.error("Failed to fetch OCID for character: {}. Error: {}", characterName, e.getMessage());
//            }
//        }
//    }
//
//
//    @Transactional
//    public void fetchAndSaveOcid2() {
//        // 생성일자가 null인 유저들의 preNickname을 필터링
//        List<User> users = userRepository.findAll();
//
//        List<User> unknownUsers = users.stream().filter(u -> u.getCharacterDateCreate() == null).toList();
//
//        for (User unknownUser : unknownUsers) {
//            String characterName = unknownUser.getPreNickname();
//            // 생성일자가 null이 아닌 유저는 스킵
//            try {
//                // API 호출
//                ResponseEntity<NexonApiResponse> response = nexonApiClient.getCharacterId(unknownUser.getPreNickname(),
//                    API_KEY_1);
//
//                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
//                    String ocid = response.getBody().getOcid();
//
//                    // 1초 대기
//                    Thread.sleep(1000);
//
//                    // User 엔티티 생성 및 저장
//                    User user = User.builder()
//                        .userKey(ocid)  // ocid 값을 userKey 필드에 저장
//                        .characterDateCreate(null)
//                        .characterDateLastLogout(null)
//                        .characterLevel(null)
//                        .characterClassGroupName(null)
//                        .preNickname(characterName)
//                        .build();
//
//                    userRepository.save(user);
//                    log.info("Successfully saved OCID for character: {}", characterName);
//                }
//            } catch (Exception e) {
//                // 오류 발생 시 로그 출력 후 스킵
//                log.error("Failed to fetch OCID for character: {}. Error: {}", characterName, e.getMessage());
//            }
//        }
//    }
}