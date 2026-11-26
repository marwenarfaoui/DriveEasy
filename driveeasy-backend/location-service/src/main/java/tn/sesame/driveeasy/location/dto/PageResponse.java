package tn.sesame.driveeasy.location.dto;

import java.util.List;

/** Réponse paginée (pagination en mémoire). */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> of(List<T> all, int page, int size) {
        int s = Math.max(1, Math.min(size, 100));
        int p = Math.max(0, page);
        int from = Math.min(p * s, all.size());
        int to = Math.min(from + s, all.size());
        return new PageResponse<>(all.subList(from, to), p, s, all.size(), (int) Math.ceil(all.size() / (double) s));
    }
}
