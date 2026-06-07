package com.ex02.service;

import com.ex02.dto.response.ArtworkResponse;
import com.ex02.entity.Artwork;
import com.ex02.repository.ArtworkRepository;
import com.ex02.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtworkService {

    private final ArtworkRepository artworkRepository;

    public List<ArtworkResponse> findArtworksForCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        Long currentAccountId = userDetails.getId();
        boolean isAdmin = userDetails.getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        return artworkRepository.findAll()
                .stream()
                .filter(artwork -> isAdmin || canArtistView(artwork, currentAccountId))
                .map(this::toResponse)
                .toList();
    }

    private boolean canArtistView(Artwork artwork, Long currentAccountId) {
        return Boolean.TRUE.equals(artwork.getPublished())
                || artwork.getOwner().getId().equals(currentAccountId);
    }

    private ArtworkResponse toResponse(Artwork artwork) {
        return new ArtworkResponse(
                artwork.getId(),
                artwork.getTitle(),
                artwork.getDescription(),
                artwork.getPublished(),
                artwork.getOwner().getId(),
                artwork.getOwner().getUsername()
        );
    }
}
