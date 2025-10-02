/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.bookstore.bookstoreapi.resources;

/**
 *
 * @author mthiv
 */

import com.bookstore.bookstoreapi.models.Cart;
import com.bookstore.bookstoreapi.models.CartItem;
import com.bookstore.bookstoreapi.services.CartService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/customers/{customerId}/cart")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CartResource {
    private final CartService cartService = CartService.getInstance();

    @POST
    @Path("/items")
    public Response addItemToCart(@PathParam("customerId") Long customerId, CartItem cartItem) {
        Cart updatedCart = cartService.addItemToCart(customerId, cartItem);
        return Response.ok(updatedCart).build();
    }

    @GET
    public Response getCart(@PathParam("customerId") Long customerId) {
        Cart cart = cartService.getCartByCustomerId(customerId);
        return Response.ok(cart).build();
    }

    @PUT
    @Path("/items/{bookId}")
    public Response updateCartItemQuantity(@PathParam("customerId") Long customerId,
                                           @PathParam("bookId") Long bookId,
                                           @QueryParam("quantity") int quantity) {
        Cart updatedCart = cartService.updateCartItemQuantity(customerId, bookId, quantity);
        return Response.ok(updatedCart).build();
    }

    @DELETE
    @Path("/items/{bookId}")
    public Response removeItemFromCart(@PathParam("customerId") Long customerId,
                                       @PathParam("bookId") Long bookId) {
        Cart updatedCart = cartService.removeItemFromCart(customerId, bookId);
        return Response.ok(updatedCart).build();
    }
}
