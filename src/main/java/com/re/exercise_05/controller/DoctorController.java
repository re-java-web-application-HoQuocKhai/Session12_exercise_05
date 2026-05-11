package com.re.exercise_05.controller;

import com.re.exercise_05.model.Doctor;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/doctors")
public class DoctorController {

    @Value("${hospital.name:Bệnh viện Đa khoa}")
    private String hospitalName;

    // In-memory database
    private List<Doctor> doctors = new ArrayList<>();

    public DoctorController() {
        // Initialize with some dummy data
        doctors.add(Doctor.builder()
                .id(UUID.randomUUID().toString())
                .name("Dr. House")
                .specialty("Diagnostic Medicine")
                .experienceYears(20)
                .phone("0123456789")
                .address("Princeton-Plainsboro")
                .joinDate(LocalDate.of(2004, 11, 16))
                .avatar("default-avatar.png")
                .build());
    }

    @GetMapping
    public String listDoctors(@RequestParam(required = false) String searchPhone, Model model) {
        List<Doctor> resultList = doctors;
        
        if (searchPhone != null && !searchPhone.trim().isEmpty()) {
            resultList = doctors.stream()
                    .filter(d -> d.getPhone().contains(searchPhone))
                    .collect(Collectors.toList());
        }

        model.addAttribute("doctors", resultList);
        model.addAttribute("searchPhone", searchPhone);
        model.addAttribute("hospitalName", hospitalName);
        return "doctor/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        model.addAttribute("hospitalName", hospitalName);
        return "doctor/form";
    }

    @PostMapping("/add")
    public String addDoctor(@Valid @ModelAttribute("doctor") Doctor doctor,
                            BindingResult bindingResult,
                            @RequestParam("avatarFile") MultipartFile avatarFile,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("hospitalName", hospitalName);
            return "doctor/form";
        }

        // Handle File Upload
        String avatarFilename = handleAvatarUpload(avatarFile);
        if (avatarFilename != null) {
            doctor.setAvatar(avatarFilename);
        } else {
            doctor.setAvatar("default-avatar.png");
        }

        doctor.setId(UUID.randomUUID().toString());
        doctors.add(doctor);
        
        redirectAttributes.addFlashAttribute("successMessage", "Thêm mới bác sĩ thành công!");
        return "redirect:/doctors";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        Doctor doctor = doctors.stream()
                .filter(d -> d.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (doctor == null) {
            return "redirect:/doctors";
        }

        model.addAttribute("doctor", doctor);
        model.addAttribute("hospitalName", hospitalName);
        return "doctor/form";
    }

    @PostMapping("/edit/{id}")
    public String updateDoctor(@PathVariable String id,
                               @Valid @ModelAttribute("doctor") Doctor updatedDoctor,
                               BindingResult bindingResult,
                               @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("hospitalName", hospitalName);
            return "doctor/form";
        }

        for (int i = 0; i < doctors.size(); i++) {
            if (doctors.get(i).getId().equals(id)) {
                Doctor existingDoctor = doctors.get(i);
                updatedDoctor.setId(id);
                
                // Keep old avatar if no new file uploaded
                if (avatarFile != null && !avatarFile.isEmpty()) {
                    String newAvatar = handleAvatarUpload(avatarFile);
                    updatedDoctor.setAvatar(newAvatar);
                } else {
                    updatedDoctor.setAvatar(existingDoctor.getAvatar());
                }
                
                doctors.set(i, updatedDoctor);
                break;
            }
        }

        redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thông tin thành công!");
        return "redirect:/doctors";
    }

    private String handleAvatarUpload(MultipartFile avatarFile) {
        if (avatarFile != null && !avatarFile.isEmpty()) {
            try {
                // Ensure the directory exists
                Path uploadDir = Paths.get("src/main/resources/static/images");
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }

                // Generate a unique filename to avoid overwriting
                String originalFilename = avatarFile.getOriginalFilename();
                String extension = originalFilename != null && originalFilename.contains(".") ? 
                        originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
                String uniqueFilename = UUID.randomUUID().toString() + extension;

                // Save the file
                Path filePath = uploadDir.resolve(uniqueFilename);
                Files.copy(avatarFile.getInputStream(), filePath);

                return uniqueFilename;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }
}
