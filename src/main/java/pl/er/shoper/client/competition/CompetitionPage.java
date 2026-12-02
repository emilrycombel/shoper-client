package pl.er.shoper.client.competition;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompetitionPage(
        @JsonProperty("list") List<CompetitionOffer> offers,
        @JsonProperty("count") int count,
        @JsonProperty("pages") int pages,
        @JsonProperty("page") int page
) {}
