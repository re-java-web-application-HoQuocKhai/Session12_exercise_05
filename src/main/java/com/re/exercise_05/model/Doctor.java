package com.re.exercise_05.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor {

    private String id;

    @NotBlank(message = "Tên không được để trống")
    private String name;

    @NotBlank(message = "Chuyên khoa không được để trống")
    private String specialty;

    @NotNull(message = "Năm kinh nghiệm không được để trống")
    @Min(value = 0, message = "Năm kinh nghiệm không được âm")
    private Integer experienceYears;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^\\d{10,11}$", message = "Số điện thoại không hợp lệ (10-11 số)")
    private String phone;

    @NotBlank(message = "Địa chỉ không được để trống")
    private String address;

    @NotNull(message = "Ngày vào làm việc không được để trống")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate joinDate;

    private String avatar; // Holds the image filename
}
