package com.laundry.auth;

import com.laundry.model.Admin;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.NewCookie;
import jakarta.ws.rs.core.Response;

@Path("/api/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {

    @POST
    @Path("/login")
    @Transactional
    public Response login(LoginRequest request) {

        if (request == null || request.email == null || request.password == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new LoginResponse(false, "Email dan password wajib diisi"))
                    .build();
        }

        Admin admin = Admin.findByEmail(request.email);

        if (admin == null) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new LoginResponse(false, "Email tidak ditemukan"))
                    .build();
        }

        if (!admin.password.equals(request.password)) {
            return Response.status(Response.Status.UNAUTHORIZED)
                    .entity(new LoginResponse(false, "Password salah"))
                    .build();
        }

        NewCookie cookie = new NewCookie(
                "laundry-login",
                admin.email,
                "/",
                null,
                null,
                60 * 60 * 24,
                false,
                false
        );

        return Response.ok(new LoginResponse(true, "Login berhasil"))
                .cookie(cookie)
                .build();
    }

    @POST
    @Path("/logout")
    public Response logout() {

        NewCookie cookie = new NewCookie(
                "laundry-login",
                "",
                "/",
                null,
                null,
                0,
                false,
                false
        );

        return Response.ok(new LoginResponse(true, "Logout berhasil"))
                .cookie(cookie)
                .build();
    }

    @GET
    @Path("/check")
    public Response check(@CookieParam("laundry-login") String login) {

        if (login == null || login.isBlank()) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        return Response.ok().build();
    }
}