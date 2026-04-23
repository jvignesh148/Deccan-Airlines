package com.airline.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Data @AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    public static <T> ApiResponse<T> ok(String m, T d) { return new ApiResponse<>(true, m, d); }
    public static <T> ApiResponse<T> ok(String m) { return new ApiResponse<>(true, m, null); }
    public static <T> ApiResponse<T> error(String m) { return new ApiResponse<>(false, m, null); }
}
