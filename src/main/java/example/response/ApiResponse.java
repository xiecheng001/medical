package example.response;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serial;

@Data
@Accessors(chain=true)//链式调用
public class ApiResponse<T> {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final int SUCCESS = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int INTERNAL_SERVER_ERROR = 500;

    private int code;
    private String message;
    private T data;

    public ApiResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T>ApiResponse<T> success() {
        return new ApiResponse<>(SUCCESS, "success", null);
    }
    public static <T>ApiResponse<T> success(T data) {
        return new ApiResponse<>(SUCCESS,"success", data);
    }
    public static <T>ApiResponse<T> success(String message,T data) {
        return new ApiResponse<>(SUCCESS, message, data);
    }
    public static <T>ApiResponse<T> success(int code,String message,T data) {
        return new ApiResponse<>(code, message, data);
    }


    public static <T>ApiResponse<T> error() {
        return new ApiResponse<>(INTERNAL_SERVER_ERROR, "error", null);
    }
    public static <T>ApiResponse<T> error(String message) {
        return new ApiResponse<T>(INTERNAL_SERVER_ERROR, message, null);
    }
    public static <T>ApiResponse<T> error(int code,String message) {
        return new ApiResponse<T>(code, message, null);
    }
    public static <T>ApiResponse<T> error(int code,String message,T data) {
        return new ApiResponse<T>(code, message, data);
    }


    public boolean isSuccess() {
        return this.code == SUCCESS;
    }

    public boolean isError() {
        return !this.isSuccess();
    }
}
