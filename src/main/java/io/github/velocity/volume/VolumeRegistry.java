package io.github.velocity.volume;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Setter
@Getter
@Component
@ConfigurationProperties("volume")
public class VolumeRegistry {

    private final List<Volume> registry = new ArrayList<>();

    private final Map<String, Volume> lookupMap = new HashMap<>();

    @PostConstruct
    public void init() {
        for (Volume v : registry) {
            lookupMap.put(v.name(), v);
        }
    }

    public String getPath(String name) {
        var vol = lookupMap.get(name);
        return vol == null ? null : vol.path();
    }

}