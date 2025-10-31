package com.mehmetselman.sosyaldeneme.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

    private boolean success;          // true = başarı, false = hata
    private String message;           // açıklama
    private T data;                   // dönen veri (örnek: UserDTO, List<PostDTO>, vs)
    private LocalDateTime timestamp;  // hata/success zamanı

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now());
    }
}
