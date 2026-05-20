package com.example.catalog.service;

import com.example.catalog.generator.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AIService {

    @Autowired
    private BRDGenerator brdGenerator;

    @Autowired
    private TRDGenerator trdGenerator;

    @Autowired
    private HLDGenerator hldGenerator;

    @Autowired
    private ArchitectureDiagramGenerator diagramGenerator;

    @Autowired
    private ProductEntityGenerator productEntityGenerator;

    @Autowired
    private ProductRepositoryGenerator productRepositoryGenerator;

    @Autowired
    private ProductServiceGenerator productServiceGenerator;

    @Autowired
    private ProductControllerGenerator productControllerGenerator;

    @Autowired
    private GradleGenerator gradleGenerator;

    @Autowired
    private ProductServiceTestGenerator productServiceTestGenerator;

    @Autowired
    private ProductControllerTestGenerator productControllerTestGenerator;

    @Autowired
    private ProductIntegrationTestGenerator productIntegrationTestGenerator;

    @Autowired
    private DeploymentDocumentationGenerator deploymentDocumentationGenerator;

    @Autowired
    private TerraformGenerator terraformGenerator;

    public String generateBRD(String requirement) {

        try {

            brdGenerator.generate(requirement);

            return "BRD generated successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "Error generating BRD: " + e.getMessage();
        }
    }

    public String generateTRD() {

        try {

            trdGenerator.generate();

            return "TRD generated successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "Error generating TRD: " + e.getMessage();
        }
    }

    public String generateHLD() {

        try {

            hldGenerator.generate();

            return "HLD generated successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "Error generating HLD: " + e.getMessage();
        }
    }

    public String generateArchitectureDiagrams() {

        try {

            diagramGenerator.generate();

            return "Architecture diagrams generated successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "Error generating architecture diagrams: " + e.getMessage();
        }
    }
    public String generateProductServiceCode() {

        try {

            gradleGenerator.generate();

            productEntityGenerator.generate();

            productRepositoryGenerator.generate();

            productServiceGenerator.generate();

            productControllerGenerator.generate();

            return "Product Service code generated successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "Error generating Product Service code: " + e.getMessage();
        }
    }
    public String generateUnitTests() {

        try {

            productServiceTestGenerator.generate();

            productControllerTestGenerator.generate();

            return "Unit tests generated successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "Error generating unit tests: " + e.getMessage();
        }
    }
    public String generateIntegrationTests() {

        try {

            productIntegrationTestGenerator.generate();

            return "Integration tests generated successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "Error generating integration tests: " + e.getMessage();
        }
    }

    public String generateDeploymentDocumentation() {

        try {

            deploymentDocumentationGenerator.generate();

            return "Deployment documentation generated successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "Error generating deployment documentation: " + e.getMessage();
        }
    }

    public String generateTerraformScripts() {

        try {

            terraformGenerator.generate();

            return "Terraform scripts generated successfully";

        } catch (Exception e) {

            e.printStackTrace();

            return "Error generating Terraform scripts: " + e.getMessage();
        }
    }



}