package com.laundry.auth;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthFilter implements ContainerRequestFilter {

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {

        String path = requestContext.getUriInfo().getPath();

        // DEBUG: biar kita lihat path aslinya di terminal
        System.out.println("AuthFilter path = [" + path + "]");

        if (path.contains("auth/login") ||
            path.contains("auth/check") ||
            path.contains("auth/logout")) {
            return;
        }

        Cookie session = requestContext.getCookies().get("laundry-login");

        if (session == null || session.getValue() == null || session.getValue().isBlank()) {
            requestContext.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"message\":\"Unauthorized, silakan login\"}")
                        .build()
            );
        }
    }
}   