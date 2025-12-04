package com.example.hit2api.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class NexonApiResponse {

    @JsonProperty("ocid")
    private String ocid;



    @JsonProperty("server_name")
    private String serverName;

    @JsonProperty("character_name")
    private String characterName;

    @JsonProperty("character_date_create")
    private LocalDateTime characterDateCreate;

    @JsonProperty("character_last_login")
    private LocalDateTime characterLastLogin;

    @JsonProperty("character_last_logout")
    private LocalDateTime characterLastLogout;

    @JsonProperty("character_class_group_name")
    private String characterClassGroupName;

    @JsonProperty("character_class_name")
    private String characterClassName;

    @JsonProperty("character_level")
    private Integer characterLevel;
}

