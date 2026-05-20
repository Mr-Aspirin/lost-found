package com.lostfound.clue.integration;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service")
public interface UserProfileClient {

    @GetMapping("/users/{id}")
    UserProfileEnvelope getById(@PathVariable("id") Long id);

    class UserProfileEnvelope {
        private boolean success;
        private UserProfile data;

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public UserProfile getData() {
            return data;
        }

        public void setData(UserProfile data) {
            this.data = data;
        }
    }

    class UserProfile {
        private Long id;
        private String username;
        private String nickname;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }
    }
}
