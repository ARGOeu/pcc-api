package gr.grnet.pccapi.mapper;

import gr.grnet.pccapi.dto.member.MemberResponse;
import gr.grnet.pccapi.dto.member.MemberRoleResponse;
import gr.grnet.pccapi.service.GroupManagementService;
import org.grnet.endpoint.scanner.runtime.clients.groupmanagement.response.GroupUserResponse;
import org.grnet.endpoint.scanner.runtime.clients.groupmanagement.response.UserGroupInfoDto;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mapper
public interface MemberMapper {

    MemberMapper INSTANCE = Mappers.getMapper(MemberMapper.class);

    @Mapping(target = "memberships", expression = "java(mapMemberships(member.memberships, groupManagementService))")
    MemberResponse toResponse(GroupUserResponse member, @Context GroupManagementService groupManagementService);

    List<MemberResponse> toResponseList(
            List<GroupUserResponse> members,
            @Context GroupManagementService groupManagementService);

    @Mapping(target = "resourceId", source = "membership.name")
    @Mapping(target = "resourceName", expression = "java(groupManagementService.resolveResourceName(resource, membership.name))")
    @Mapping(target = "role", source = "membership.role")
    @Mapping(target = "roleDisplayName", expression = "java(groupManagementService.resolveRoleDisplayName(membership.role))")
    MemberRoleResponse toRoleResponse(UserGroupInfoDto membership, String resource, @Context GroupManagementService groupManagementService);

    default Map<String, List<MemberRoleResponse>> mapMemberships(
            Map<String, List<UserGroupInfoDto>> memberships,
            @Context GroupManagementService groupManagementService) {

        var response = new HashMap<String, List<MemberRoleResponse>>();

        if (memberships == null || memberships.isEmpty()) {
            return response;
        }

        memberships.forEach((resource, roles) -> {

            if (roles == null) {
                return;
            }

            var mappedRoles = roles.stream()
                    .map(role -> toRoleResponse(
                            role, resource, groupManagementService))
                    .toList();

            response.put(resource, mappedRoles);
        });

        return response;
    }
}