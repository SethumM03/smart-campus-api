package com.smartcampus.api.mapper;

import java.util.logging.Level;
import java.util.logging.Logger;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

import com.smartcampus.api.model.ApiError;

@Provider
public class ThrowableExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(ThrowableExceptionMapper.class.getName());

    @Context
    private ContainerRequestContext requestContext;

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof IllegalArgumentException) {
            ApiError badRequest = new ApiError(
                    System.currentTimeMillis(),
                    Response.Status.BAD_REQUEST.getStatusCode(),
                    "Bad Request",
                    exception.getMessage(),
                    requestContext.getUriInfo().getPath()
            );

            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(badRequest)
                    .build();
        }

        LOGGER.log(Level.SEVERE, "Unhandled server error", exception);

        ApiError error = new ApiError(
                System.currentTimeMillis(),
                Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                "Internal Server Error",
                "An unexpected server error occurred. Please contact the API administrator.",
                requestContext != null ? requestContext.getUriInfo().getPath() : "unknown"
        );

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}