package com.example.hit2api.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import org.hibernate.annotations.DynamicUpdate;

@Entity
@Table(name = "user_0714")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamicUpdate
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_key", length = 255)
    private String userKey;

    @Column(name = "character_date_create")
    private LocalDateTime characterDateCreate;

    @Column(name = "character_date_last_logout")
    private LocalDateTime characterDateLastLogout;

    @Column(name = "character_level")
    private Integer characterLevel;

    @Column(name = "character_class_group_name", length = 32)
    private String characterClassGroupName;

    @Column(name = "pre_nickname", length = 255)
    private String preNickname;

    @Column(name = "now_nickname", length = 255)
    private String nowNickname;
}
