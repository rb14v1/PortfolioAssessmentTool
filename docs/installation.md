# Installation

### Pre Requisites

1. Please make sure you have reviewed the document repository: [accelerator-cloud-migration-discovery-docs](https://gitlab.version1.com/shared/foundations/accelerators/cloud-migration-discovery-tool/accelerator-cloud-migration-discovery-docs)
2. IaC repo installed and configured in Azure DevOps project: [accelerator-cloud-migration-discovery-iac](https://gitlab.version1.com/shared/foundations/accelerators/cloud-migration-discovery-tool/accelerator-cloud-migration-discovery-iac)
3. Follow this link to setup Java in local [link](docs/local-developer-setup.md).
<!-- 3. SonarCloud Account with an Organization setup. -->
4. Service Connection on Azure DevOps to connect to Azure. (Foundations Azure)
    * An existing service connection can be used which was created while setting up the IaC repo.
5. An Azure app service ready to be deployed.
6. PostgreSql database hosted on Azure.
7. PostgreSql server name, username, password values are stored in Azure Key Vault & ready for app service.
8. Azure Blob storage connection string & container name values are stored in Azure Key Vault & ready for app service.
9. Azure AppInsights Instrumentation key ready for app service.
10. Connection string for each environment, to be inserted in the app service configuration.
11. Two application slots configured for all Azure app service plans.

### 1. Import accelerator-cloud-migration-discovery-api repo to Azure DevOps

* In Azure DevOps, go to Azure Repos and click on "Import repository"
* Select repository type as "Git"
* Provide Gitlab URL for accelerator-cloud-migration-discovery-api repo as clone URL.

    https://gitlab.version1.com/shared/foundations/accelerators/cloud-migration-discovery-tool/accelerator-cloud-migration-discovery-api

* Give a name for the repository and click on "Import".


### 2. Setup branch policies

The branching and merging strategy can be enforced by configuring branch policies in Azure Repos.
We recommend setting up the following branch policies:


| On **release** branch | |
| --- | --- |
| Require a minimum number of reviewers | 1 |
| Check for comment resolution | Required |
| Limit merge types | Recommend adding Squash Merge |
| Build Validation | Choose the non-prod CI/CD pipeline that was set up earlier

| On **master** branch |  |
| --- | --- |
| Require a minimum number of reviewers | 1 |
| Check for comment resolution | Required |
| Build Validation | Choose the non-prod build/release pipeline that was set up earlier |

<!-- 
### 3. Setup a Sonarcloud account for quality gate

To enhance the accelerator workflow with continuous code quality, SonarCloud has been added to the pipeline. To setup up a SonarCloud account follow our [SonarCloud Installation Guide](sonarcloud.md)

### 4. Setup Status Check for code coverage

Import the "Build Quality Checks" package from Microsoft Marketplace to Azure CI/CD pipeline from this link: https://marketplace.visualstudio.com/items?itemName=mspremier.BuildQualityChecks.

1. In the CI/CD pipeline, the build-release.yml file has a "BuildQualityChecks" task.
2. In the task settings, change the coverageThreshold property to a threshold you see fit.
3. Change the coverageType property to lines.
4. Changed settings will reflect in the next pipeline run.

If the source code has any code smells, coverage issues, duplicate lines, or bugs, the quality gate will fail when running the Sonar Cloud task in the pipeline.

### 5. Setup OWASP DC for dependency check

To detect publicly disclosed vulnerabilities contained within the accelerator, OWASP Dependency-Check is implemented, which blocks the pull request by triggering the Azure FunctionApp event. To know more about how to setup OWASP DC, refer to our [OWASP DC Installation Guide](owasp-dc.md)

### 6. Setup End to End Testing

We have already added end-to-end testing using spec flow in the pipeline for UI testing. To know more about how to set up end-to-end testing, refer to our [End to End Testing Guide](e2e-testing-specflow.md).

### 7. Setup Penetration Testing

Penetration testing has been already set up in the pipeline to verify the security vulnerabilities. We have added a provision to block the pull request if the penetration testing score is below a threshold value. To know more about
how to setup penetration testing, refer our [Penetration Testing Guide](pen-testing.md)

### 8. Setup Accessibility Testing

To ensure high accessibility in the application, Google Lighthouse has been implemented as an accessibility tool in our pipeline. To know more about how to set up accessibility testing and block pull requests, refer to our [Accessibility Testing Guide](accessibility.md)
-->
### 3. Deployment to App Service

The below task has been used within the pipeline where an application is deployed to Azure App Service.

```
- task: AzureWebApp@1
            displayName: 'Azure Web App Deploy: cdtool-webapp'
            inputs:
              azureSubscription: $(azureSubscription)
              appType: webAppLinux
              appName: $(webAppName)
              package: '$(Pipeline.Workspace)/drop/**/target/*.?(war|jar)'
```

### 4. Set up CI/CD pipeline

<!-- Before creating the pipeline, make sure "SonarCloud" and "Foundations Azure" service connections are configured. --> 
Follow the below steps to create a new Azure Pipeline
1. Navigate to Azure DevOps Project
2. Go to Azure Pipelines and then click on "New Pipeline"
3. Select "Azure Repos Git" for YAML based pipeline
4. Select the application repository "accelerator-cloud-migration-discovery-api" (name of the source repository)
5. Click on "Existing Azure Pipelines YAML file".
6. Select the "master" branch and "build-release.yml" path from the dropdown and click on continue.
7. Click Continue.
8. Click "Run"|"Save", to create the pipeline.

### 5. Set up Approvals and checks

Approvals and checks can be added to each stage of the pipeline. This will enable control over deployments and other automated tasks. Eg: If Sonar Cloud task fails under the Build stage, the approver can reject the Test stage and cancel the pipeline. We recommend adding approvals for UAT and PRD environments.

1. Go to "Environments" under Azure Pipelines.
2. Select the environment from the list, for which approval needs to be enabled. Create a new environment, if it is not on the list.
3. Go to environment settings next to "Add a resource"
4. Click on "Approvals and Checks"
5. Click on "Add check".
6. Select "Approvals" in the list and click "Next"
7. Enter Approvers (Email IDs) and click on "Create".

### 6. Run the pipelines

The CI/CD pipeline can be triggered in multiple ways.

#### a. Automatic Trigger
If 'Continuous Integration' is enabled on a branch, every commit will trigger the pipeline. It is recommended to enable continuous integration on the feature branch, so that the code quality errors can be identified early.

If "Build Validation" is configured on a branch as Branch policy, a Pull Request will also trigger the pipeline.

#### b. Manual Trigger
Pipelines can be triggered manually by clicking on "Run pipeline" under azure pipelines.


## How to access the discovery tool application

In the Azure Portal

1. Navigate to the resource group containing the discovery tool application (make sure to choose the correct environment).
2. Open the App Service.
3. Click on the Overview and you should see the URL listed.


## How to verify logging and Environments

Accessing telemetry, logging, and custom events will help to troubleshoot the application. 
* To view the telemetry and logging information of the application, go to Application Insights in the Azure App Service. 
* In addition to logging and telemetry information, custom events can also be inspected to track the events sent from the application. 

This feature can be accessed through Azure monitor as well.
