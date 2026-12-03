package gr.grnet.pccapi.dto.member;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Represents a role assigned to a member.")
public class MemberRoleResponse {

    @JsonProperty("resource_id")
    @Schema(
            description = "The identifier of the associated resource.",
            example = "1")
    public String resourceId;

    @JsonProperty("resource_name")
    @Schema(
            description = "The name of the associated resource.",
            example = "GRNET")
    public String resourceName;

    @Schema(
            description = "The internal role identifier.",
            example = "provider_admin")
    public String role;

    @JsonProperty("role_display_name")
    @Schema(
            description = "The human-readable name of the assigned role.",
            example = "Provider Admin")
    public String roleDisplayName;
}