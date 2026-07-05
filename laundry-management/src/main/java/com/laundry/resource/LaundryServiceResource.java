package com.laundry.resource;

import com.laundry.model.LaundryOrder;
import com.laundry.model.LaundryService;
import io.quarkus.panache.common.Sort;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/services")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LaundryServiceResource {

    @GET
    public List<LaundryService> list(@QueryParam("activeOnly") boolean activeOnly) {
        if (activeOnly) {
            return LaundryService.list("active", Sort.by("name"), true);
        }
        return LaundryService.listAll(Sort.by("name"));
    }

    @GET
    @Path("/{id}")
    public LaundryService get(@PathParam("id") Long id) {
        return findOrThrow(id);
    }

    @POST
    @Transactional
    public Response create(@Valid LaundryService service) {
        if (service.id != null) {
            service.id = null;
        }
        service.persist();
        return Response.status(Response.Status.CREATED).entity(service).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public LaundryService update(@PathParam("id") Long id, @Valid LaundryService payload) {
        LaundryService existing = findOrThrow(id);
        existing.name = payload.name;
        existing.description = payload.description;
        existing.pricePerKg = payload.pricePerKg;
        existing.estimatedDays = payload.estimatedDays;
        existing.active = payload.active;
        return existing;
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        LaundryService existing = findOrThrow(id);
        long relatedOrders = LaundryOrder.count("service.id", id);
        if (relatedOrders > 0) {
            throw new BadRequestException("Layanan ini masih dipakai di " + relatedOrders + " pesanan, tidak bisa dihapus. Nonaktifkan saja.");
        }
        existing.delete();
        return Response.noContent().build();
    }

    private LaundryService findOrThrow(Long id) {
        LaundryService service = LaundryService.findById(id);
        if (service == null) {
            throw new NotFoundException("Layanan dengan id " + id + " tidak ditemukan");
        }
        return service;
    }
}
