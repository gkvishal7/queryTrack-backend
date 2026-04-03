package com.vishal.queryTrack.services;

import com.vishal.queryTrack.security.UserPrincipal;

public interface JwtService {
    UserPrincipal parseToken(String token);
    boolean isTokenValid(String token);
}
