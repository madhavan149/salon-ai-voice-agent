package com.example.salon_ai_agent.Service;

import com.example.salon_ai_agent.DTO.ServiceResponseDTO;
import com.example.salon_ai_agent.entity.service.Gender;
import com.example.salon_ai_agent.repository.ServiceRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ServiceService {

    private final ServiceRepository serviceRepository;

    public List<ServiceResponseDTO> getServices(Gender gender, String category){

        List<com.example.salon_ai_agent.entity.service.Service> services;

        if (gender != null && category != null) {
            services = serviceRepository.findByCategory_CategoryNameIgnoreCaseAndGender(category, gender);
        } else if (gender != null) {
            services = serviceRepository.findByGender(gender);
        } else if (category != null) {
            services = serviceRepository.findByCategory_CategoryNameIgnoreCase(category);
        } else {
            services = serviceRepository.findAll();
        }
        return services.stream()
                .map(service -> new ServiceResponseDTO(
                        service.getName(),
                        service.getCategory().getCategoryName(),
                        service.getCategory().getGender(),
                        service.getPrice(),
                        service.getDurationMinutes(),
                        service.getDescription()
                ))
                .toList();

    }

}
