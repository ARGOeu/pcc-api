package gr.grnet.pccapi.dto.member;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;
import java.util.Map;

@Schema(description = "Represents an application member and their assigned roles.")
public class MemberResponse {

    @Schema(description = "The unique identifier of the user.")
    public String id;

    @Schema(description = "The username of the user.")
    public String username;

    @Schema(description = "The first name of the user.")
    public String firstName;

    @Schema(description = "The last name of the user.")
    public String lastName;

    @Schema(description = "The email address of the user.")
    public String email;

    @Schema(description = "The user identifier provided by the identity provider.")
    public String uid;

    @Schema(description = "The user's role assignments grouped by API resource type.")
    public Map<String, List<MemberRoleResponse>> memberships;
}