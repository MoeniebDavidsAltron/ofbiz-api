package com.ofbiz.wrapper.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "ofbiz_services")
@Schema(description = "OFBiz Service metadata")
public class OFBizService {

    @Id
    @Schema(description = "Service unique identifier", example = "createPerson")
    private String serviceName;

    @Schema(description = "Service description", example = "Create a new person in the system")
    private String description;

    @Schema(description = "Engine name", example = "entity-auto")
    private String engineName;

    @Schema(description = "Invocation method", example = "create")
    private String invoke;

    @Schema(description = "Requires authentication", example = "true")
    private Boolean auth;

    @Schema(description = "List of service parameters")
    @Builder.Default
    private List<ServiceParameter> parameters = new ArrayList<>();

    @Schema(description = "Last updated timestamp")
    private LocalDateTime lastUpdated;
}