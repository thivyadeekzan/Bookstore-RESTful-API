/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bookstore.bookstoreapi.resources;

/**
 *
 * @author mthiv
 */

import com.bookstore.bookstoreapi.models.Order;
import com.bookstore.bookstoreapi.services.OrderService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/customers/{customerId}/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {
    private final OrderService orderService = OrderService.getInstance();

    @POST
    public Response createOrderFromCart(@PathParam("customerId") Long customerId) {
        Order createdOrder = orderService.createOrderFromCart(customerId);
        return Response.status(Response.Status.CREATED).entity(createdOrder).build();
    }

    @GET
    public Response getAllOrders(@PathParam("customerId") Long customerId) {
        List<Order> orders = orderService.getOrdersByCustomerId(customerId);
        return Response.ok(orders).build();
    }

    @GET
    @Path("/{orderId}")
    public Response getOrderById(@PathParam("customerId") Long customerId,
                                 @PathParam("orderId") Long orderId) {
        Order order = orderService.getOrderById(customerId, orderId);
        return Response.ok(order).build();
    }
}
