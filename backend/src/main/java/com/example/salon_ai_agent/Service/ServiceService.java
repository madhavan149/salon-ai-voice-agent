package com.example.salon_ai_agent.Service;

import com.example.salon_ai_agent.ServiceResponseDTO;
import com.example.salon_ai_agent.entity.service.Gender;
import com.example.salon_ai_agent.repository.ServiceRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@AllArgsConstructor
public class ServiceService {

    private final ServiceRepository serviceRepository;

    public List<ServiceResponseDTO> getServices(Gender gender, Long categoryId){

        List<com.example.salon_ai_agent.entity.service.Service> services;

        if (gender == null && categoryId == null) {
            services = serviceRepository.findAll();

        } else if (gender != null && categoryId == null) {
            services = serviceRepository.findByCategory_Gender(gender);

        } else if (gender == null && categoryId != null) {
            services = serviceRepository.findByCategory_Id(categoryId);

        } else {
            services = serviceRepository.findByCategory_IdAndCategory_Gender(categoryId, gender);
        }

        return services.stream()
                .map(service -> new ServiceResponseDTO(
                        service.getName(),
                        service.getCategory().getCategoryName(),
                        service.getCategory().getTargetGender(),
                        service.getPrice(),
                        service.getDurationMinutes(),
                        service.getDescription()
                ))
                .toList();

    }

}
