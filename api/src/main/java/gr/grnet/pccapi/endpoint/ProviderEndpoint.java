package gr.grnet.pccapi.endpoint;

import gr.grnet.pccapi.dto.APIResponseMsg;
import gr.grnet.pccapi.dto.InformativeResponse;
import gr.grnet.pccapi.dto.member.MemberResponse;
import gr.grnet.pccapi.dto.pagination.PageResource;
import gr.grnet.pccapi.dto.provider.PartialProviderRequest;
import gr.grnet.pccapi.dto.provider.ProviderRequestDto;
import gr.grnet.pccapi.dto.provider.ProviderResponseDTO;
import gr.grnet.pccapi.dto.statistic.AdminTotalStatistics;
import gr.grnet.pccapi.enums.resources.PrefixResource;
import gr.grnet.pccapi.enums.resources.ProviderResource;
import gr.grnet.pccapi.service.MemberService;
import gr.grnet.pccapi.service.ProviderService;
import gr.grnet.pccapi.service.StatisticsService;
import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeIn;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.grnet.endpoint.scanner.runtime.ParamRef;
import org.grnet.endpoint.scanner.runtime.ParamType;
import org.grnet.endpoint.scanner.runtime.Scope;
import org.grnet.endpoint.scanner.runtime.SecuredEndpoint;

import java.lang.reflect.Member;
import java.util.List;

import static org.eclipse.microprofile.openapi.annotations.enums.ParameterIn.QUERY;

@Tag(name = "Provider", description = "Provider is an organisation that hosts the handle service")
@Path("/providers")
@Authenticated
@SecurityScheme(securitySchemeName = "Authentication",
        description = "JWT token",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER)
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProviderEndpoint {
    @Inject
    ProviderService providerService;

    @Inject
    StatisticsService statisticsService;

    @Inject
    MemberService memberService;

  @GET
  @Operation(summary = "Get all providers",
          description = "Retrieves the list of providers registered in the PID Central Catalogue.")
  @APIResponse(
      responseCode = "200",
      description = "Providers retrieved.",
      content =
          @Content(
              schema =
                  @Schema(type = SchemaType.ARRAY, implementation = ProviderResponseDTO.class)))
  @APIResponse(
          responseCode = "401",
          description = "User has not been authenticated.",
          content = @Content(schema = @Schema(
                  type = SchemaType.OBJECT,
                  implementation = APIResponseMsg.class)))
  @APIResponse(
          responseCode = "403",
          description = "Not permitted.",
          content = @Content(schema = @Schema(
                  type = SchemaType.OBJECT,
                  implementation = APIResponseMsg.class)))
  @APIResponse(
      responseCode = "500",
      description = "Internal Server Error.",
      content = @Content(schema = @Schema(
              type = SchemaType.OBJECT,
              implementation = APIResponseMsg.class)))
  @SecuredEndpoint(
          params = {
                  @ParamRef(
                          param = "id",
                          type = ParamType.PATH,
                          referTo = ProviderResource.class
                  )
          }, scope = {Scope.ALL, Scope.MINE}
  )
  public Response getAll() {

    return Response.ok(providerService.fetchAll()).build();
  }

  @GET
  @Path("/{id}")
  @Operation(summary = "Get provider by id",
          description = "Retrieves the details of a specific provider using its unique identifier.")
  @APIResponse(
      responseCode = "200",
      description = "Provider retrieved.",
      content =
          @Content(
              schema =
                  @Schema(type = SchemaType.OBJECT, implementation = ProviderResponseDTO.class)))
  @APIResponse(
          responseCode = "401",
          description = "User has not been authenticated.",
          content = @Content(schema = @Schema(
                  type = SchemaType.OBJECT,
                  implementation = APIResponseMsg.class)))
  @APIResponse(
          responseCode = "403",
          description = "Not permitted.",
          content = @Content(schema = @Schema(
                  type = SchemaType.OBJECT,
                  implementation = APIResponseMsg.class)))
  @APIResponse(
      responseCode = "404",
      description = "Provider not found.",
      content =
          @Content(
              schema = @Schema(type = SchemaType.OBJECT, implementation = APIResponseMsg.class)))
  @APIResponse(
      responseCode = "500",
      description = "Internal Server Error.",
      content =
          @Content(schema = @Schema(
                  type = SchemaType.OBJECT,
                  implementation = APIResponseMsg.class)))
  @SecuredEndpoint(
          params = {
                  @ParamRef(
                          param = "id",
                          type = ParamType.PATH,
                          referTo = ProviderResource.class
                  )
          }
  )
  public Response getById(@PathParam("id") int id) {

    return Response.ok(providerService.fetchById(id)).build();
  }


    @Operation(summary = "Create Provider",
            description = "Creates a new provider in the PID Central Catalogue using the provided information.")
    @APIResponse(
            responseCode = "201",
            description = "Provider created",
            content = @Content(schema = @Schema(
                    implementation = ProviderResponseDTO.class)))
    @APIResponse(
            responseCode = "401",
            description = "User has not been authenticated.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "403",
            description = "Not permitted.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "404",
            description = "Prefix not found.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "409",
            description = "Prefix already exists",
            content = @Content(schema = @Schema(
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "500",
            description = "Internal Server Error",
            content = @Content(schema = @Schema(
                    implementation = InformativeResponse.class)))
    @POST
    @SecuredEndpoint(
            params = {
                    @ParamRef(
                            param = "id",
                            type = ParamType.PATH,
                            referTo = ProviderResource.class
                    )
            }
    )
    public Response create(   @PathParam("id") int id,
                              @Valid ProviderRequestDto providerRequestDto) {

        var response = providerService.create(providerRequestDto);

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @Operation(summary = "Patch provider",
            description = "Partially updates an existing provider. Only the provided fields are updated, while omitted fields retain their current values.")
    @APIResponse(
            responseCode = "200",
            description = "Provider updated",
            content = @Content(schema = @Schema(
                    implementation = ProviderResponseDTO.class)))
    @APIResponse(
            responseCode = "401",
            description = "User has not been authenticated.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "403",
            description = "Not permitted.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "404",
            description = "Prefix not found",
            content = @Content(schema = @Schema(
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "500",
            description = "Internal Server Error",
            content = @Content(schema = @Schema(
                    implementation = InformativeResponse.class)))
    @PATCH
    @Path("/{id}")
    @SecuredEndpoint(
            params = {
                   @ParamRef(
                            param = "id",
                            type = ParamType.PATH,
                            referTo = ProviderResource.class
                    )
            }
    )
    public Response update(
            @PathParam("id") int id,
            @Valid PartialProviderRequest providerRequestDto) {

        var prefix = providerService.update(id, providerRequestDto);

        return Response.ok(prefix).build();
    }
    @Operation(summary = "Delete provider",
            description = "Deletes an existing provider from the PID Central Catalogue.")
    @APIResponse(
            responseCode = "200",
            description = "Provider deleted",
            content = @Content(schema = @Schema(
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "401",
            description = "User has not been authenticated.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "403",
            description = "Not permitted.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "404",
            description = "Prefix not found.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "500",
            description = "Internal Server Error",
            content = @Content(schema = @Schema(
                    implementation = InformativeResponse.class)))
    @DELETE
    @Path("/{id}")
    @SecuredEndpoint(
            params = {
                    @ParamRef(
                            param = "id",
                            type = ParamType.PATH,
                            referTo = ProviderResource.class
                    )
            }
    )
    public Response deleteById(
            @PathParam("id") Integer providerId) {

        providerService.delete(providerId);

        var informativeResponse = new InformativeResponse();
        informativeResponse.code = 200;
        informativeResponse.message = "Provider has been successfully deleted.";

        return Response.ok().entity(informativeResponse).build();
    }

    @Tag(name = "Provider")
    @Operation(
            summary = "Get  Statistics Results.",
            description = "Returns results of Statistics.")
    @APIResponse(
            responseCode = "200",
            description = "Statistics found",
            content = @Content(schema = @Schema(
                    implementation = AdminTotalStatistics.class)))
    @APIResponse(
            responseCode = "401",
            description = "User has not been authenticated.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "403",
            description = "Not permitted.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "500",
            description = "Internal Server Error.",
            content =
            @Content(
                    schema = @Schema(type = SchemaType.OBJECT, implementation = APIResponseMsg.class)))

    @GET
    @Path("/statistics")
    @Produces(MediaType.APPLICATION_JSON)
   @SecuredEndpoint

    public Response getStatisticsRequest() {

        var statistics = statisticsService.getStatistics();

        return Response.ok().entity(statistics).build();
    }

    @Operation(
            summary = "Get Provider members",
            description = "Retrieves the members and their assigned roles for the specified Provider."
    )
    @APIResponse(
            responseCode = "200",
            description = "Provider members retrieved.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = PageableMembers.class)))
    @APIResponse(
            responseCode = "401",
            description = "User has not been authenticated.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "403",
            description = "Not permitted.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "404",
            description = "Provider not found.",
            content = @Content(schema = @Schema(
                    type = SchemaType.OBJECT,
                    implementation = InformativeResponse.class)))
    @APIResponse(
            responseCode = "500",
            description = "Internal Server Error.",
            content = @Content(schema = @Schema(
                    implementation = InformativeResponse.class)))
    @GET
    @Path("/{id}/members")
    @SecuredEndpoint(
            params = {
                    @ParamRef(
                            param = "id",
                            type = ParamType.PATH,
                            referTo = ProviderResource.class
                    )
            }
    )
    public Response getMembers(
            @Parameter(description = "The unique identifier of the Provider.")
            @PathParam("id")
            Integer id,
            @Parameter(name = "search", in = QUERY,
                    description = "Search members by name or email.")
            @QueryParam("search")
            String search,
            @Parameter(name = "page", in = QUERY,
                    description = "Page number. Must be >= 1.")
            @DefaultValue("1")
            @Min(value = 1, message = "Page number must be >= 1.")
            @QueryParam("page")
            int page,
            @Parameter(name = "size", in = QUERY,
                    description = "Page size.")
            @DefaultValue("10")
            @Min(value = 1, message = "Page size must be between 1 and 100.")
            @Max(value = 100, message = "Page size must be between 1 and 100.")
            @QueryParam("size")
            int size,
            @Context UriInfo uriInfo) {

        var provider = ProviderResource.PROVIDER.resourceName();

        var response = memberService.getMembers(provider, String.valueOf(id), search, page - 1, size, uriInfo);

        return Response.ok(response).build();
    }

    public static class PageableMembers extends PageResource<MemberResponse> {

        private List<MemberResponse> content;

        @Override
        public List<MemberResponse> getContent() {
            return content;
        }

        @Override
        public void setContent(List<MemberResponse> content) {
            this.content = content;
        }
    }

}
