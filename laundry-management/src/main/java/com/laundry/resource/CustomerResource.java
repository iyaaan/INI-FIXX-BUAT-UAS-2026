package com.laundry.resource;

import com.laundry.model.Customer;
import com.laundry.model.LaundryOrder;
import io.quarkus.panache.common.Sort;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/customers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CustomerResource {

    @GET
    public List<Customer> list(@QueryParam("q") String query) {
        if (query != null && !query.isBlank()) {
            return Customer.find("lower(name) like lower(?1) or phone like ?1",
                    "%" + query + "%").list();
        }
        return Customer.listAll(Sort.by("name"));
    }

    @GET
    @Path("/{id}")
    public Customer get(@PathParam("id") Long id) {
        return findOrThrow(id);
    }

    @POST
    @Transactional
    public Response create(@Valid Customer customer) {
        if (customer.id != null) {
            customer.id = null;
        }
        customer.persist();
        return Response.status(Response.Status.CREATED).entity(customer).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Customer update(@PathParam("id") Long id, @Valid Customer payload) {
        Customer existing = findOrThrow(id);
        existing.name = payload.name;
        existing.phone = payload.phone;
        existing.address = payload.address;
        return existing;
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        Customer existing = findOrThrow(id);
        long relatedOrders = LaundryOrder.count("customer.id", id);
        if (relatedOrders > 0) {
            throw new BadRequestException("Pelanggan ini masih memiliki " + relatedOrders + " pesanan, tidak bisa dihapus");
        }
        existing.delete();
        return Response.noContent().build();
    }

    private Customer findOrThrow(Long id) {
        Customer customer = Customer.findById(id);
        if (customer == null) {
            throw new NotFoundException("Pelanggan dengan id " + id + " tidak ditemukan");
        }
        return customer;
    }
}
