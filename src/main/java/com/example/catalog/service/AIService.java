package com.example.ainative.service;

import com.example.ainative.generator.ControllerGenerator;
import com.example.ainative.generator.EntityGenerator;
import com.example.ainative.generator.RepositoryGenerator;
import com.example.ainative.generator.ServiceGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AIService {

    @Autowired
    private ControllerGenerator controllerGenerator;

    @Autowired
    private ServiceGenerator serviceGenerator;

    @Autowired
    private EntityGenerator entityGenerator;

    @Autowired
    private RepositoryGenerator repositoryGenerator;

    public String generateProject(String requirement) {

        try {
            entityGenerator.generate(requirement);
            repositoryGenerator.generate(requirement);
            serviceGenerator.generate(requirement);
            controllerGenerator.generate(requirement);

            return "AI project generated successfully";

        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }
}
