package com.relacionamento.dto;

import com.relacionamento.model.Interest;
import com.relacionamento.model.User;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PublicProfileDTO {
    private Long id;
    private String name;
    private int age;
    private String city;
    private String state;
    private String bio;
    private String occupation;
    private String photoUrl;
    private List<String> interests;

    public PublicProfileDTO(User u) {
        this.id = u.getId();
        this.name = u.getName();
        this.age = u.getAge();
        this.city = u.getCity();
        this.state = u.getState();
        this.bio = u.getBio();
        this.occupation = u.getOccupation();
        this.photoUrl = u.getPhotoUrl();
        this.interests = new ArrayList<>();
        for (Interest i : u.getInterests()) {
            this.interests.add(i.getName());
        }
        Collections.sort(this.interests);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getBio() {
        return bio;
    }

    public String getOccupation() {
        return occupation;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public List<String> getInterests() {
        return interests;
    }
}
