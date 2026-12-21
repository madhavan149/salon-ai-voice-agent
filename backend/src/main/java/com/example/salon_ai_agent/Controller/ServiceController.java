package com.example.salon_ai_agent.Controller;

import com.example.salon_ai_agent.DTO.ServiceResponseDTO;
import com.example.salon_ai_agent.Service.ServiceService;
import com.example.salon_ai_agent.entity.service.Gender;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/services")
@AllArgsConstructor
public class ServiceController {

    private final ServiceService serviceService;

    @GetMapping()
    public List<ServiceResponseDTO> getService(@RequestParam(required = false)Gender gender,
                                               @RequestParam(required = false)String category){
        return serviceService.getServices(gender, category);
    }
}
