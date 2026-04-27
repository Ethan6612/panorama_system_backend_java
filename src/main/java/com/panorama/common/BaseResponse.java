package com.panorama.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaseResponse<T> {
    private String code = "200";
    private String msg = "成功";
    private T data;

    public static <T> BaseResponse<T> success() {
        return new BaseResponse<>("200", "成功", null);
    }

    public static <T> BaseResponse<T> success(T data) {
        return new BaseResponse<>("200", "成功", data);
    }

    public static <T> BaseResponse<T> success(String msg, T data) {
        return new BaseResponse<>("200", msg, data);
    }

    public static <T> BaseResponse<T> error(String msg) {
        return new BaseResponse<>("400", msg, null);
    }

    public static <T> BaseResponse<T> error(String code, String msg) {
        return new BaseResponse<>(code, msg, null);
    }
}
