package com.camisa10.santos.admin.model;

public record ResumoAssinaturasDTO(
        long pendentes,
        long aprovadas,
        long recusadas,
        long total
) {
}
