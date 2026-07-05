package com.laundry.resource;

import com.laundry.dto.OrderRequest;
import com.laundry.dto.StatusUpdateRequest;
import com.laundry.model.Customer;
import com.laundry.model.LaundryOrder;
import com.laundry.model.LaundryService;
import com.laundry.model.OrderStatus;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Path("/api/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    @GET
    public List<LaundryOrder> list(@QueryParam("status") OrderStatus status) {
        if (status != null) {
            return LaundryOrder.findByStatus(status);
        }
        return LaundryOrder.orderedByDateDesc();
    }

    @GET
    @Path("/{id}")
    public LaundryOrder get(@PathParam("id") Long id) {
        return findOrThrow(id);
    }

    @GET
    @Path("/code/{code}")
    public LaundryOrder getByCode(@PathParam("code") String code) {
        LaundryOrder order = LaundryOrder.findByCode(code);
        if (order == null) {
            throw new NotFoundException("Pesanan dengan kode " + code + " tidak ditemukan");
        }
        return order;
    }

    @POST
    @Transactional
    public Response create(@Valid OrderRequest request) {
        Customer customer = Customer.findById(request.customerId);
        if (customer == null) {
            throw new BadRequestException("Pelanggan dengan id " + request.customerId + " tidak ditemukan");
        }
        LaundryService service = LaundryService.findById(request.serviceId);
        if (service == null) {
            throw new BadRequestException("Layanan dengan id " + request.serviceId + " tidak ditemukan");
        }

        LaundryOrder order = new LaundryOrder();
        order.customer = customer;
        order.service = service;
        order.weightKg = request.weightKg;
        order.totalPrice = service.pricePerKg.multiply(request.weightKg)
                .setScale(0, RoundingMode.HALF_UP);
        order.notes = request.notes;
        order.status = OrderStatus.DITERIMA;
        order.estimatedDate = LocalDate.now().plusDays(service.estimatedDays);
        order.orderCode = generateOrderCode();

        order.persist();
        return Response.status(Response.Status.CREATED).entity(order).build();
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    public LaundryOrder updateStatus(@PathParam("id") Long id, @Valid StatusUpdateRequest request) {
        LaundryOrder order = findOrThrow(id);
        order.status = request.status;
        return order;
    }

    @PATCH
    @Path("/{id}/paid")
    @Transactional
    public LaundryOrder markPaid(@PathParam("id") Long id) {
        LaundryOrder order = findOrThrow(id);
        order.paid = true;
        return order;
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        LaundryOrder order = findOrThrow(id);
        order.delete();
        return Response.noContent().build();
    }

    private LaundryOrder findOrThrow(Long id) {
        LaundryOrder order = LaundryOrder.findById(id);
        if (order == null) {
            throw new NotFoundException("Pesanan dengan id " + id + " tidak ditemukan");
        }
        return order;
    }

    private String generateOrderCode() {
        LocalDate today = LocalDate.now();
        String datePart = today.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long countToday = LaundryOrder.count("orderDate >= ?1", today.atStartOfDay());
        long seq = countToday + 1;
        String code = "LD-" + datePart + "-" + String.format("%04d", seq);
        // Jaga-jaga bila kode sudah dipakai (misal karena penghapusan data), naikkan urutan.
        while (LaundryOrder.findByCode(code) != null) {
            seq++;
            code = "LD-" + datePart + "-" + String.format("%04d", seq);
        }
        return code;
    }
}
