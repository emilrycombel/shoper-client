package pl.er.shoper.client.message;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MessagePage(
        @JsonProperty("list") List<Message> messages,
        @JsonProperty("count") int count,
        @JsonProperty("pages") int pages,
        @JsonProperty("page") int page
) {}
