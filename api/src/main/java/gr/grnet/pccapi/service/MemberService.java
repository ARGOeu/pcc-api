package gr.grnet.pccapi.service;

import gr.grnet.pccapi.dto.member.MemberResponse;
import gr.grnet.pccapi.mapper.MemberMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.UriInfo;
import org.grnet.endpoint.scanner.runtime.endpoints.PageResource;
import org.grnet.endpoint.scanner.runtime.entities.pagination.Page;
import org.grnet.endpoint.scanner.runtime.entities.pagination.PageQueryImpl;

@ApplicationScoped
public class MemberService {

    @Inject
    GroupManagementService groupManagementService;

    /**
     * Retrieves a paginated list of members and their assigned
     * roles for the specified API resource.
     *
     * @param resource the API resource type
     * @param resourceId the resource identifier
     * @param search optional search filter
     * @param page zero-based page index
     * @param size number of records per page
     * @param uriInfo request context for pagination links
     * @return paginated list of resource members
     */
    public PageResource<MemberResponse> getMembers(String resource, String resourceId, String search, int page, int size, UriInfo uriInfo) {

        var authPage = groupManagementService.getResourceMembers(resource, resourceId, search, page, size, uriInfo);

        var content = MemberMapper.INSTANCE.toResponseList(authPage.getContent(), groupManagementService);

        var pageable = new PageQueryImpl<MemberResponse>();
        pageable.list = content;
        pageable.index = page;
        pageable.size = size;
        pageable.count = authPage.getTotalElements();
        pageable.page = Page.of(page, size);

        return new PageResource<>(pageable, content, uriInfo);
    }
}