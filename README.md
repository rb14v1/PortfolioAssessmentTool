[![Java](https://img.shields.io/badge/JAVA-11-brightgreen)](https://www.java.com/en/)
[![Maven](https://img.shields.io/badge/Maven-3.8.3-orange)](https://maven.apache.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.5.6-blue)](https://spring.io/projects/spring-boot)
[![Apache-2.0 Licence](https://img.shields.io/github/license/dotnet/aspnetcore?color=%230b0&style=flat-square)](https://www.apache.org/licenses/LICENSE-2.0)
[![Maintenance](https://img.shields.io/badge/Maintained%3F-yes-green.svg)](https://gitlab.version1.com/shared/foundations/accelerators/cloud-migration-discovery-tool/accelerator-cloud-migration-discovery-api)
# Foundations Accelerator : Portfolio Assessment Tool using Spring Boot & Azure

> This is a foundational accelerator that focuses on providing CRUD capabilities for which will help to analyze on cloud migrations of existing on sure servers/applications by using Spring boot, Angular UI & ADF as a base frameworks which were used to create a platform where consultant can upload their data as excel format or add an entry in UI application, then can able to visualtize the migration capeabilities through PowerBI graphs. This particular accelerator caters for a technology stack involving Spring Boot MVC, Angular, Azure services, PowerBI & Azure DevOps

This accelerator is composed of several code packages which internally consist of classes & Repositories, each dealing with particular entity information. 
Where classes are responsible for a model class that represents a database table, interfaces are responsible for database queries for data persistence.

<br>

### Table of Contents
* [In a Nutshell](#overview)
* [Dependencies](#dependencies)
* [How to setup and install](#installation)
* [Contribution](#contribution)
* [Troubleshooting](#troubleshooting)
* [Spring Boot best practices](#best-practices)
* [Changelog](#changelog)
<br>


<a name="repositories"></a>
## Repositories

| Name| Repository | Description |
| ---------- | ---------- | ----------- |
| Documentation | [accelerator-cloud-migration-discovery-docs](https://gitlab.version1.com/shared/foundations/accelerators/cloud-migration-discovery-tool/accelerator-cloud-migration-discovery-docs) | Documentation |
| IaC | [accelerator-cloud-migration-discovery-iac](https://gitlab.version1.com/shared/foundations/accelerators/cloud-migration-discovery-tool/accelerator-cloud-migration-discovery-iac) | Terraform code to create infrastructure |
| **API** | [**accelerator-cloud-migration-discovery-api**](https://gitlab.version1.com/shared/foundations/accelerators/cloud-migration-discovery-tool/accelerator-cloud-migration-discovery-api) | **Spring Boot MVC application** |
<br>

<a name="overview"></a>
## In a Nutshell
![Technical Architecture](docs/images/Cloud_Discovery_Tool_Backend_Architecture.jpg "Title")

This is a bootstrap Spring Boot MVC project which is built on top of the Spring Boot framework to provide CRUD capabilities for Portfolio Assessment tool projects.
By default all APIs in tool is secured with Azure Active Directory, using which only genuine requests will be allowed toaccess tool.
It features logging and telemetry using Azure Application Insights, 
Accessing stored database secrets in Azure Key Vaults,
FileUpload API to store a file in Azure Storage Account Container
The project will be deployed to Azure using YAML pipelines, which includes code quality check, build and release pipeline.
<br>

<a name="dependencies"></a>
## Dependencies

1. Read through the **Documentation** repo
2. Install the **IaC** repo
3. Install the **Api** repo

<a name="installation"></a>
## How to setup and install

Detailed installation instructions can be found in our [Installation Guide](docs/installation.md).
<br>

<a name="contribution"></a>
## Contribution

Once making the changes to the source code the changes can be checked into the git feature branch. It will then be merged with the master branch after
code quality check and reviews. 
* Fork it (https://gitlab.version1.com/shared/foundations/accelerators/cloud-migration-discovery-tool/accelerator-cloud-migration-discovery-api.git)
* Create your feature branch (eg: git checkout -b feature/branch name)
* Commit your changes (git commit -am 'Add some comments')
* Push to the branch (git push origin feature/branch name)
* Create a new Pull Request

<a name="troubleshooting"></a>
## Troubleshooting
View our [troubleshooting guide](docs/troubleshooting.md)

<a name="best-practices"></a>
## Spring Boot best practices

We have followed the best practices recommended by the Java community to name the resources in the Spring Boot MVC application. 

* Java naming conventions. [link](https://www.oracle.com/java/technologies/javase/codeconventions-namingconventions.html)
* Spring Boot best practices [link](https://docs.spring.io/spring-boot/docs/2.0.0.RELEASE/reference/html/using-boot-structuring-your-code.html)

<a name="changelog"></a>
### Changelog
View our [changelog](docs/changelog.md)
