package com.commitlens.core.security;

/**
 * Lightweight representation of the currently authenticated user, attached to
 * the Spring Security context so controllers/services can resolve "who is
 * making this request" without hitting the database on every call.
 */
public record AuthenticatedUser(Long id, String username) {
}
