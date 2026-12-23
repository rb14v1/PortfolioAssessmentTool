# Changelog

* 0.0.310
  * Added - New document status called "PARTIAL_SUCCESS".

* 0.0.309
  * Updated - Notifications condition check to allow applications linked to PAT to send notifications.

* 0.0.308
  * Updated - Carbon emissions summary API by adding new key called "calculatedOn".

* 0.0.307
  * Added - Realtime notifications now support updating bespoke mapping-related files.

* 0.0.306
  * Removed - Primary Technology & its related columns from applications entity.

* 0.0.305
  * Updated - Summary calculations for carbon emissions summary API.

* 0.0.304
  * Added - New API to fetch calculated carbon emission summary figures against customer.

* 0.0.303
  * Added - New column under customers table to store calculated emission figures.

* 0.0.302
  * Updated - Carbon emissions API details to fetch emission figures for customer.

* 0.0.301
  * Added - Support of updating linked Application and sub capabilities Health RAGs whenever addition of new technology happens.

* 0.0.300
  * Bugfix - While populating different technology details associated to application under "Technologies" excel sheet.

* 0.0.299
  * Added - Support for calculating rules for linked technology details while getting list of applications against customer.

* 0.0.298
  * Added - Support for fetching list of linked technology details while getting list of applications against customer.

* 0.0.297
  * Added - Support for linking multiple technologies to each application.

* 0.0.296
  * Added - New GET API endpoint to fetch document log details.

* 0.0.295
  * Updated - Status code for partial entity persistence.

* 0.0.294
  * Added - Support for skipping erred incoming dto's and persisting only non erred records.

* 0.0.293
  * Bugfix - For resetting linked "dataCentre" to null, if "machineType" changed from "Physical" to "Virtual".

* 0.0.292
  * Updated - Document dto object & renamed few existing columns in documents entity.

* 0.0.291
  * Added - support for updating document status to "IN_PROGRESS" after successful submission of userRecommendedMappings message to queue.

* 0.0.290
  * Updated - document type from "unstructured" to "bespoke-discovery-data".

* 0.0.289
  * Added - support of adding customerId, documentId & document_path for the userRecommendedMappings column under documents.

* 0.0.288
  * Added - GET API under documents to fetch schema details from bespoke azure mapping function.

* 0.0.287
  * Added - PATCH API for updating customer-users details.

* 0.0.286
  * Added - support to upload user recommended mapping to storage queue.

* 0.0.285
  * Added - new column "userRecommendedMapping" under documents entity to store user recommended unstructured data mappings.

* 0.0.284
  * Added - Support for writing dataCentres data to excel document.

* 0.0.283
  * Added - New PATCH API for updating document.

* 0.0.282
  * Added - Support for uploading unstructured file type.

* 0.0.281
  * Bugfix - For DELETE customer API.

* 0.0.280
  * Bugfix - For updating existing infrastructure record with new dataCentre object.

* 0.0.279
  * Bugfix - For DELETE dataCentre API.

* 0.0.278
  * Added - Support for associating infrastructure with dataCentre.

* 0.0.277
  * Updated - DELETE customer users API to not to delete last admin present.

* 0.0.276
  * Added - new GET API to fetch the latest document data collection dates associated to customer.

* 0.0.275
  * Updated - "getMigrationWiseSummaryForCustomer" API to include "projectId" under APIs response.

* 0.0.274
  * Added - new columns under documents table to collect server utilization start & end dates for specific customer related data.

* 0.0.273
  * Added - new column under documents table to collect data collection date for specific customer related data.

* 0.0.272
  * Added - new GET API to fetch business capabilities details linked to particular customer.

* 0.0.271
  * Added - new GET API to fetch individual migration details linked to particular customer.

* 0.0.270
  * Added - new GET API to fetch migration details linked to particular customer.

* 0.0.269
  * Updated - "Offline-Portfolio-Template.xml" file to include formula for fetching non-virtual machine Ids under "Host Id" column in infrastructures sheet.

* 0.0.268
  * Updated - Logic for associating virtual machine to physical machine under infrastructure service class.

* 0.0.267
  * Added - Support for associating virtual machine to physical machine under infrastructure entity.

* 0.0.266
  * Bugfix - For calculating "migrationPatternDerived" for application & component entities.

* 0.0.265
  * Added - Customer admin boolean to getCustomerById API & restricted non admin to update/delete customer.

* 0.0.264
  * Updated - Excel column name for "Health Rag (Derived)" to "Technical Debt (Derived)" under application, infrastructure & component entities.

* 0.0.263
  * Added - Check for POST/DELETE customer_users APIs to avoid non admin access.

* 0.0.262
  * Updated - POST customer_users API response to include newly added column in API response.

* 0.0.261
  * Updated - GET customer_users API response to include newly added column in API response.

* 0.0.260
  * Added - New column "is_customer_admin" in customer_users table.

* 0.0.259
  * Added - DELETE API to delete list of sub capabilities associated to business capability.

* 0.0.258
  * Added - DELETE API to delete list of business capabilities associated to customer.

* 0.0.257
  * Added - GET API to fetch list of customer user details.

* 0.0.256
  * Added - DELETE API to delete list of customer user details.

* 0.0.255
  * Added - POST API to save list of customer user details.

* 0.0.254
  * Added - Normalization to calculate "cores" & "threads" under infrastructureDto class for "AWS-MIGRATION-EVALUATOR" filetype.

* 0.0.253
  * Added - New column "migration_pattern_reconciliation_notes" in application, infrastructure & component entities.

* 0.0.252
  * Removed - Rules for calculating "RPO", "RTO" & "AvailabilitySLA" under application rules.

* 0.0.251
  * Updated - Excel column name "Migration Pattern (Derived) to "System Recommended Migration Pattern" across application, infrastructure & component entities.

* 0.0.250
  * Added - New request param for uploadDocument() API to accept sub file type value.

* 0.0.249
  * Updated - API response for getApplicationsForCustomer() to return ApplicationDto object instead Application.

* 0.0.248
  * Added - Rule to update "migration_status" column value for sub_capabilities table.

* 0.0.247
  * Added - Rule to update "health_rag" column value for sub_capabilities table.

* 0.0.246
  * Added - New columns "health_rag" & "migration_status" to sub_capabilities table.

* 0.0.245
  * Added - Linked business capabilities data to CustomerDtoMapper payload.

* 0.0.244
  * Added - Linked server's "healthRAGDerived" values while calculating health RAGs for component under component rules.

* 0.0.243
  * Added - Linked component's "migrationPatternDerived" value while calculating migration pattern under application rules.

* 0.0.242
  * Added - Rule to calculate "migrationPatternDerived" value under component rules.

* 0.0.241
  * Added - Rule to calculate "migrationPatternDerived" value under application rules.

* 0.0.240
  * Added - Rule to calculate "migrationPatternDerived" value under infrastructure rules.

* 0.0.239
  * Added - API's to delete caches.

* 0.0.238
  * Added - API to upload offline business lens template excel to Azure blob storage.

* 0.0.237
  * Added - new column "planning_status" under migrations table.

* 0.0.236
  * Bugfix - Data not being populated in "Records" sheet for offline migration template excel.

* 0.0.235
  * Added - API to upload offline migration template excel to Azure blob storage.

* 0.0.234
  * Added - API to download offline migration template excel.

* 0.0.233
  * Bugfix - for accessing swagger document over browser.

* 0.0.232
  * Added - code to fetch associated "waveName" & "migrationStatus" details for each entity.

* 0.0.231
  * Added - new column "environment" under applications entity.

* 0.0.230
  * Bugfix - Recalculating dataCompleteness whenever any column value in given entity is changed.

* 0.0.229
  * Added - new column "primaryTechnologyHealthRagDerived" under applications to store Primary Technology health RAG status.

* 0.0.228
  * Bugfix - for deleting customer entity when there are any linked customer_user records associated to it.

* 0.0.227
  * Removed - "environment" column from application entity.

* 0.0.226
  * Bugfix - for resetting "dataCompletenessDerived" value to 0 when "inScope" is reset to false.

* 0.0.225
  * Bugfix - excluding notification APIs from ApiAuthorizationAspect check.

* 0.0.224
  * Bugfix - for allowing API calls generated through ADF to access APIs only if their roles are matched.

* 0.0.223
  * Added - support to save customer_user entry when there is a creation of new customer.

* 0.0.222
  * Added - user based customer access support.

* 0.0.221
  * Added - new table "pat_features" to store all PAT feature flags.

* 0.0.220
  * Bugfix - for getting average dataCompleteness using

* 0.0.219
  * Bugfix - for inScope column being ignored whenever it's updated as part of entity update.

* 0.0.218
  * Updated - inScope condition check at EntityCompleteness interface & removed "@RequiredForCompleteness" for "supportStatusDerived" column under component entity.

* 0.0.217
  * Updated - code to save "dataCompleteness" column value whenever there is create/update entity API call happens.

* 0.0.216
  * Bugfix - For fetching mini versions for related OS & OS version.

* 0.0.215
  * Bugfix - For eager loading of customer data.

* 0.0.214
  * Added - API to link sub capability with application.

* 0.0.213
  * Added - Linked and unlinked APIs to fetch sub capabilities and app details.

* 0.0.212
  * Updated - API endpoint for downloading portfolio as Excel.

* 0.0.211
  * Updated - "@ExcelColumn" names for few columns in infrastructure entity & updated respective names in Excel template file, unit test cases.

* 0.0.210
  * Added - POST APIs for Business & Sub capabilities, updated respective unit tests.

* 0.0.209
  * Bugfix - for changelog getting added even when there is no update to the specific record. 

* 0.0.208
  * Added - Business & Sub capabilities support for PAT, with respective unit tests.

* 0.0.207
  * Removed - Unused tables present in DEV, SIT & PROD schema.

* 0.0.206
  * Bugfix - Added String replace functionality for replacing any special characters present in files under cleaned container.

* 0.0.205
  * Bugfix - Added "try/catch" logic under"getListOfChanges()" method in ChangeLogService class.

* 0.0.204
  * Bugfix - Updated config name for "healthRAGDerived" column in InfrastructureDto class.

* 0.0.203
  * Added - functionality to remove all the documents which are present under "clean" container.

* 0.0.202
  * Added - GET requests for fetching changeLog details & unit tests.

* 0.0.201
  * Removed - column "cloud_readiness_derived" across entities & updated broken unit tests.

* 0.0.200
  * Updated - SQL commands in "015-rename-cloud-readiness-to-health-rag.sql" file.

* 0.0.199
  * Added - "otherlinux" as a new os type & updated respective unit tests.

* 0.0.198
  * Updated - column "cloudReadiness" to "healthRAG" to hold RAG values across Application, Infrastructure & Component entities.

* 0.0.197
  * Bugfix - to remove already removed entity details from respective sheets while downloading excel template file.

* 0.0.196
  * Removed - "projectName" column from customer entity & updated unit test cases.

* 0.0.195
  * Updated - "Infrastructures" sheet in "Offline-Portfolio-Template" file based on Azure Migrate Data testing feedback.

* 0.0.194
  * Updated - All API URIs from discoveries to customers under postman collection file.

* 0.0.193
  * Major change to move from portfolio being associated with a discovery to a customer
  
* 0.0.192
  * Updated - "local-developer-setup" file for updated local PAT setup steps.

* 0.0.191
  * Added - api information section at swaggerConfig class.

* 0.0.190
  * Added - new column "targetCloud" under discovery table & updated respective integration test.

* 0.0.189
  * Added - DELETE API support - for deleting dependency records & respective unit, integration tests.

* 0.0.188
  * Added - DELETE API support - for deleting component records & respective unit, integration tests.

* 0.0.187
  * Added - DataCentre package to expose the existing data_centre table.

* 0.0.186
  * Added - DELETE infrastructure API.
  * Added - "removeInfrastructure()" method under infrastructure entity.
  * Updated - DELETE infrastructure unit test cases.
  * Updated - added "CascadeType" for "OneToOne" mapped entities under Application, Component entity class.
  * Updated - "ApplicationServiceIntegrationTest" & "InfrastructureServiceIntegrationTest" class.

* 0.0.185
  * Updated - "setCloudReadiness()" rule and replaced method "setDataComplete()" & "setCloudReadiness()" calls under "apply()" method in InfrastructureRules.

* 0.0.184
  * Bugfix - for DELETE discovery API - added orphan removal for component and infrastructure tables.
  * Updated - all broken unit tests.
  * Added - Integration test for discoveryService for deleteDiscovery operation.

* 0.0.183
  * Updated - DELETE application API response type and message.
  * Added - "removeApplication()" method under application entity.
  * Updated - DELETE application unit test cases.

* 0.0.182
  * Updated the OS related rules for Application and Infrastructure records

* 0.0.181
  * Removed - config drop down value for "Reason Out Of Scope" column under Infrastructures sheet.

* 0.0.180
  * Updated - POST & DELETE API responses in discoveryConfig controller.

* 0.0.179
  * Addition of ability to auto correct Operating System name and version. This correction is recorded so the user can review
  * Renamed validation_errors table to accommodate auto corrections also
  * Addition of validation that rejects operating systems that are unknown
  * Addition of Windows OS to approved list
  * Some code tidyup

* 0.0.178
  * Updated - mappings for infrastructure-Component relationship from ManyToMany to ManyToOne as we now have custom intermediate class.
  * Updated - DiscoveryToExcelService, Infrastructure, Component, InfraComp, InfraCompId, InfraCompRepository, InfrastructureRepository, ComponentRepository, InfrastructureService & InfrastructuresToComponentLinkingDto & changelog-master.xml classes based on mapping change.
  * Updated - Respective test cases to support mapping change.
  * Added - sql file "006-update-component-infrastructure-table.sql" for updating existing table.

* 0.0.177
  * Updated - unit test code under "ApplicationServiceTest" & "ComponentRepositoryTest" class.

* 0.0.176
  * Updated - mappings for application-Component relationship from ManyToMany to ManyToOne as we now have custom intermediate class.
  * Updated - ApplicationRules, DiscoveryController, DiscoveryService, Application, Component, AppComp, AppCompId, AppCompRepository, ApplicationRepository, ComponentRepository, ApplicationService & ApplicationToComponentLinkingDto & changelog-master.xml classes based on mapping change.
  * Updated - Respective test cases to support mapping change.
  * Added - sql file "005-update-component-application-table.sql" for updating existing table.

* 0.0.175
  * Updated - mappings for application-Infrastructure relationship from ManyToMany to ManyToOne as we now have custom intermediate class.
  * Updated - ApplicationRules, DiscoveryController, DiscoveryService, Application, Infrastructure, ApplicationToInfrastructureLinkingDto, ApplicationInfrastructure, ApplicationInfrastructureId, ApplicationInfrastructureRepository, ApplicationRepository, InfrastructureRepository, ApplicationService & ApplicationToInfrastructureLinkingDto & changelog-master.xml classes based on mapping change.
  * Updated - Respective test cases to support mapping change.
  * Added - sql file "004-update-application-infrastructure-table.sql" for updating existing table

* 0.0.174
  * Refactor of packages and removal of unused code. No functional changes
  
* 0.0.173
  * Changed notifications API timeout to one hour and created the DOWNLOAD_FAILURE notification on exception

* 0.0.172
  * Changed datatype of components.clustered to boolean
  * Amended baseline config based on TP ICAP data
  * Fixed broken implementation of DateUtils.calculateAgeInMonths.

* 0.0.171
  * Updated - config value for "dataClassification" in applicationDto class.
  * Added - a new sql file "update-data-classification-rating-config-type.sql" - to rename existing "data-classification-rating" config type to "data-classification" across other environments.
  * Updated - "changelog-master.xml" to include newly added sql file.

* 0.0.170
  * Removed - call to "setMigrationPatternScore()" rule in "apply()" method in applicationRules class.

* 0.0.169
  * Updated - existing discovery configs under "discovery_configs_dataseed.sql" file.
  * Updated - "Business Benefit" column config value in "Ofline-Discovery-Template.xlsx" file present under "src/resources".

* 0.0.168
  * Added - Logic to auto calculate End of Support date for servers
  
* 0.0.167
  * Added - Carbon Calculator Functionality
    * Models for request and response added
    * Service added to handle all API request to CarbonCalculator
  * Added - Carbon Footprint package added to handle CRUD for associated table
    * Model, repo, service, controller added

* 0.0.166
  * Bugfix - Added null check in writeRow() method in EntitySheetUpdater class to avoid NPE for newly added columns in entities.

* 0.0.165
  * Added LiquiBase functionality
  * Required SQL scripting for database changes to integrate with carbon calculator
  * Schema reference

* 0.0.164
  * Added - New Environment and Region columns on Application

* 0.0.163
  * Update - Added cell default dropdown values for environment column in infrastructure sheet.
  
* 0.0.162
  * Update - Added cell default dropdown values for dataComplete and dataCompleteDerived columns in dependencies sheet.

* 0.0.161
  * Bugfix - GET applications API - added null in getAssociatedTotalStorage() method under application entity.
  
* 0.0.160
  * Added - Swagger support for PAT.

* 0.0.159
  * Bugfix - for apply rules API - Added null check while fetching "dbComponent" in setMigrationPatternScore() in applicationRules class.

* 0.0.158
  * Updated all linked & unlinked API URLs
  * Updated all controller test files with latest URL change.
  * Updated method names under ApplicationController & ApplicationComponentController class.

* 0.0.157
  * Bugfix - for saving application records - removed "updatedApplication()" method in applicationService.

* 0.0.156
  * Updated PAT flow diagram & information present in readme, installation files present under docs folder.

* 0.0.155
  * Code refactor - for saving application-dependencies records - Updated logic and removed nested looping in "linkDependenciesToApplications()" method.

* 0.0.154
  * Code refactor - for saving application-components records - Updated logic and removed nested looping in "linkApplicationsToComponents()" method.

* 0.0.153
  * Code refactor - for saving application-infrastructure records - Updated logic and removed nested looping in "linkApplicationsToInfrastructures()" method.

* 0.0.152
  * Bugfix - for saving infrastructure-component records - Updated logic and removed nested looping in "linkInfrastructuresToComponents()" method.

* 0.0.151
  * Bugfix - hotfix for disovery rules

* 0.0.150
  * Bugfix - for duplicate records in downloaded linked sheets
  
* 0.0.149
  * Bugfix - for handling null records for linked sheets.

* 0.0.148
  * Updated - document type for "MOVERE" as "movere-infrastructure"
  
* 0.0.147
  * Added - Health score rule
  
* 0.0.146
  * Updated - Effort (Complexity) rule  
  
* 0.0.145
  * Bugfix - for error when converting databaseSize in Movere data
  
* 0.0.144
  * Added support for reupload of files. API attempts to match data to existing records based on a Natural Key, as
    defined in the DTOs. This should prevent duplicate records being created when updated data is imported a second
    time.

* 0.0.143
  * Removed default V1 Reference values from entity sheets in "Offline-Discovery-Template" file present under resources.

* 0.0.142
  * Bugfix - for download excel issue - added all missing excel columns in "Offline-Discovery-Template" present under
    resources.
  * Added versions for "jacoco" and "pitest" plugins.

* 0.0.141
  * Bugfix - for date format issue - converted all "endOfDate" present across entities to support UTC format.

* 0.0.140
  * Added - Business Benefit rule

* 0.0.139
  * Updated - Infrastructure cloud rag rule
  * 
* 0.0.138
  * Added - new sheet "Infrastructure-Components" in excel template also added methods to write InfraComp data to this sheet.

* 0.0.137
  * Updated - Dto Tests and Validation Service Tests

* 0.0.136
  * Add Discovery To Excel Service Test unit tests

* 0.0.135
  * Add persistence layer tests

* 0.0.134
  * Updated - business_criticality config values.
  * 
* 0.0.133
  * Removed - drools engine from application.

* 0.0.132
  * Added - support for adding lastModifiedDate and lastModified values to get updated on new discovery creation.

* 0.0.131
  * Addition of realtime notifications service using Google Guava Event Bus. 
  * Includes change to delete UserAuthenticationService and move to a static method

* 0.0.130
  * Bugfix - for deleting discovery when there are some validations errors present for that discovery.

* 0.0.129
  * Change to remove explicit telemetry client calls in codebase, and move from JBoss logger to SLF4J

* 0.0.128
  * Standardised usage of date format dd/MM/yyyy across the codebase, for both APIs and file download

* 0.0.127
  * Added Unit Test coverage for:
    * Discovery Service & Controller
    * DiscoveryConfig Service & Controller
    * Application Service & Controllers
    * Component Service & Controller
    * Dependency Service & Controller
    * Document Service & Controller
    * Infrastructure Service & Controllers
    * Technology Support Schedule Service
    * Rules package
    * Error Response
  * Bug Fix addComponent/addInfrastructure exception on no entries 

* 0.0.126
  * Added condition to replace all empty strings to null in Dto class.
  * Added unit test cases for date validation.

* 0.0.125
  * Made date to support empty string.

* 0.0.124
  * Made V1 Reference optional in validation

* 0.0.123
  * Updated - Sheet names in loadSheetNames() method in validationService.

* 0.0.122
  * Added - NULL check to avoid NPE while deleting a discovery.
  * Added - Unit test case for checking whether document name created is having proper naming or not.
  * Updated - column "errorMessage" to "adfErrorMessage" in Document entity.
  * Bugfix - For proper formatting of document name.

* 0.0.121
  * Added - API "/download/template" to download excel template from blob storage.

* 0.0.120
  * Added - API "/dependenciesToApplications" to map list of dependencies to list of applications.

* 0.0.119
  * Changed all Dto variable types to String
  * Updated controllers to use Dtos for Patch and Post
  * Added validation to Dtos and persistence of errors when called from ADF
  * Added ability to strip #N/A and #REF! from requests
  * Added check to ignore empty Dto records. Issue with ADF currently

* 0.0.118
  * Updated - reverted the use of XSSFWorkbook to SXSSFWorkbook for reading and writing data into respective sheet in download excel template code.

* 0.0.117
  * Added - support for downloading and updating data in previously uploaded Excel document.

* 0.0.116
  * Bugfix - for writing component data to excel template - Updated "@ExcelColumn" value for "supportContact" and "supportStatusOriginal" columns in component entity.

* 0.0.115
  * Bugfix - for writing infrastructure data to excel template - Added Short and Float type of values which were missing earlier under "createCell()" method.

* 0.0.114
  * API - /api/discoveries/{discoveryId}/documents/status - Added new column "errorMessage" to store error message while processing document in ADF.

* 0.0.113
  * Bugfix - while writing component data into excel template - Removed unwanted space present in @ExcelColumn() for componentTypeOriginal variable in component entity.

* 0.0.112
  * Bugfix - for linking application to infrastructure code in application service class - Updated code in "linkApplicationsToInfrastructures()" method for linking application to infrastructure.

* 0.0.111
  * Bugfix - for "createdDate" & "lastModifiedDate" fields in API response - Added Json formatter to format returned date.

* 0.0.110
  * Bugfix - for new discovery configs - Updated "copyDefaultDiscoveryConfig" query with "rating" column.

* 0.0.109
  * Rules - Bugfix for performance issue - Removed unwanted looping in some application rules for userRanking & vmRanking.
  * Rules - Bugfix for performance issue - Removed unwanted looping in infrastructure rule for cloudReadinessRating.
  * Added properties in pom.xml to support batch processing in database.

* 0.0.108
  * Rules - Bugfix for application rules - removed hardcoded value check in "userRankingRule", "vmRankingRule" service methods present in ApplicationRules class.

* 0.0.107
  * API - /api/discoveries/{discoveryId}/InfrastructuresToComponents - Added new controller class - to link list of infrastructures to list of components.

* 0.0.106
  * API - /api/discoveries/{discoveryId}/applicationsToInfrastructures - Bugfix - for linking only those ID's which are incoming as a JSON request.

* 0.0.105
  * API - /api/discoveries/{discoveryId}/applicationsToComponents - Added new controller class - to link list of applications to list of components.

* 0.0.104
  * Rules - for application entity - Added "UserRanking", "VmRanking", "RTO", "RPO" rules for application entity.
  * Updated "discovery_configs_dataseed.sql" - removed system generated spacings.

* 0.0.103
  * Bugfix - for update application API call - removed unused "orphanRemoval" for mapped dependency entity.

* 0.0.102
  * Added new package "rules" to hold all rules related API and service.

* 0.0.101
  * Bugfix - for empty row present in excel template - Updated rowCount value in writeDiscoveryToExcel method.

* 0.0.100
  * Bugfix - updated code and sheet name in mapApplicationWithInfrastructureDataToExcel method to align with updated excel template.

* 0.0.99
  * API - /api/discoveries/{discoveryId}/applicationsToInfrastructures - Added new controller class - to link list of applications to list of infrastructures.

* 0.0.98
  * Added support for adding linked application to infrastructure data to download excel file.

* 0.0.97
  * API - /{applicationId}/infrastructures -  Added new API to link application with infrastructures.

* 0.0.96
  * Bugfix - downloadDiscoveryAsExcel API -  Improved performance of download excel by keeping 100 rows in memory instead of the entire row present in the sheet.

* 0.0.95
  * Bugfix - update application API -  Updated ModelMapperConfig class for ignoring null values & added strict matching strategy to map exact variable in the respective entity.

* 0.0.94
  * Bugfix - download Excel file API -  re structured mapComponentDataToExcel() code with updated template columns.

* 0.0.93
  * Bugfix - download Excel file API -  re structured mapDependencyDataToExcel() code with updated template columns.

* 0.0.92
  * Bugfix - download Excel file API -  re structured mapApplicationDataToExcel() code with updated template columns.

* 0.0.91
  * Bugfix - download Excel file API -  re structured mapInfrastructureDataToExcel() code with updated template columns.

* 0.0.90
  * Bugfix - download Excel file API -  reduced overall time taken for downloading large Excel file.

* 0.0.89
  * Added component records to offline discovery, related to 0.0.86.

* 0.0.88
  * Added dependency records to offline discovery, related to 0.0.86.

* 0.0.87
  * Added infrastructure records to offline discovery, related to 0.0.86.

* 0.0.86
  * Added ability to download offline discovery spreadsheet with all application records preloaded onto sheet. The way this works is that we maintain a template in blob storage and when the API is called, we retrieve that template and populate with the discovery records. This will serve as the basis for our custom spreadsheet template that consultants can use to populate offline and then re-upload via the UI.

* 0.0.85
  * Added NULL check to verify whether specific document present or not. This issue is to address a bug that previously existed which uploaded files without prefixing with the discovery id. That issue has been fixed and so this issue should not occur anymore. But if it does, the system will now correctly return an error code rather than stating that the non-existent document was updated successfully.

* 0.0.84
  * Added "editable" variable in "copyDefaultDiscoveryConfig" query under "DiscoveryConfigRepository" which was missing earlier.

* 0.0.83
  * Changed response body when creating a discovery to return the created discovery rather than a String message. 

* 0.0.82
  * Updated "getUserDetailsFromToken()" method present in "UserAuthenticationService" class to handle ADF generated tokens.

* 0.0.81
  * Updated Audit class variables "createdDate", "lastModifiedDate" type to "LocalDateTime".

* 0.0.80
  * Created GET API in dependency controller to fetch a particular dependency record.

* 0.0.79
  * Created GET API in component controller to fetch a particular component record.

* 0.0.78
  * Created GET API in infrastructure controller to fetch a particular infrastructure record.

* 0.0.77
  * Created GET API in application controller to fetch a particular application record.

* 0.0.76
  * Created DELETE API in discovery controller to delete a specific discovery.
  * Removed Spring Data Rest dependency in pom.

* 0.0.75
  * Created PATCH API in discovery controller to update discovery record using incoming discoveryDto object.

* 0.0.74
  * Created POST API in discovery controller to create new discovery record.

* 0.0.73
  * Created GET APIs in discovery controller to fetch a list of & a particular discovery record.

* 0.0.72
  * Created PATCH API in dependency controller to update dependency using incoming dependencyDto object.

* 0.0.71
  * Created GET APIs in dependency controller to fetch list of linked & unlinked dependencies based on respective entity.

* 0.0.70
  * Created PATCH API in component controller to update component using incoming componentDto object.

* 0.0.69
  * Created GET APIs in component controller to fetch list of unlinked components based on respective entity.

* 0.0.68
  * Created GET APIs in component controller to fetch list of linked components based on respective entity.

* 0.0.67
  * Created PUT API in infrastructure controller to update infrastructure using incoming infrastructureDto object.

* 0.0.66
  * Created GET APIs in infrastructure controller to fetch list of unlinked infrastructure based on respective entity.

* 0.0.65
  * Created GET APIs in infrastructure controller to fetch list of linked infrastructures based on respective entity.

* 0.0.64
  * Created DELETE API in application controller to delete a specific application.

* 0.0.63
  * Created PUT API in application controller to update application using incoming applicationDto object.

* 0.0.62
  * Created GET APIs in application controller to fetch list of unlinked applications based on respective entity.

* 0.0.61
  * Created GET APIs in application controller to fetch list of linked applications based on respective entity.

* 0.0.60
  * Updated dependencies to the latest version.


* 0.0.59
  * Updated "createdDate" & "lastModifiedDate" to save UTC format.

* 0.0.58
  * Added an API "/api/discoveries/{discoveryId}/dependencies" - to save list of dependency records in database.

* 0.0.57
  * Added an API "/api/discovery/{discoveryId}/component" - to save list of component records in database.

* 0.0.56
    * Updated API "/discovery/{discoveryId}/document/status" URI in DocumentController.
    * Updated "updateDocumentStatusForDiscovery" in DocumentService & "updateDocumentStatusForDiscovery" in DocumentRepository - based on updated incoming document object.

* 0.0.55
    * Updated Application schema.
    * Added new method "setPrimaryTechnologyForApplication" in TechnologySupportScheduleService - to fetch technologySupportScheduleService for particular primaryTechnology name and version.
    * Updated rules file - based on updated Application schema.

* 0.0.54
    * Removed ReferenceTable package.
    * Added TechnologyService class and TechnologyRepository interface under Technology package - for fetching "endOfSupportDate" value for respective entities.

* 0.0.53
    * Added an API "/api/discovery/{discoveryId}/application" - to save list of application records in database.

* 0.0.52
    * Added support - for deleting all documents associated with the discovery when the associated discovery gets deleted.

* 0.0.51
    * Added an API "/discovery/{discoveryId}/document/upload" to upload a file to Azure blob storage.

* 0.0.50
    * Added an API "/discovery/{discoveryId}/document" to fetch all documents associated with the discovery

* 0.0.49
    * Added an API "/discovery/{discoveryId}/document/{documentId}/status" to update status of document uploaded against discovery

* 0.0.48
    * Added support - for saving "consultantName" & "createdBy" details for particular discovery 

* 0.0.47
    * Added POST,PUT & DELETE API's "/discovery/{discoveryId}/config" to support CRUD operations in discoveryConfig entity

* 0.0.46
    * Added an API "/discovery/{discoveryId}/config" to return the config for a given discovery

* 0.0.45
    * Added support for associating a copy of default discovery config values to newly created Discovery

* 0.0.44
    * Code clean-up - removed unwanted spaces present in code & restructured it

* 0.0.43
    * Updated "Discovery" table - removed unused "name" section in @Column and added "Audit" information

* 0.0.42
    * Added new API "/api/discovery/{discoveryId}/infrastructure" - to save list of Infrastructure records

* 0.0.41
    * Updated Infrastructure entity - renamed all variables named "azure" to "cloud"

* 0.0.40
    * Renamed RulesEventHandler to EventHandler
    * Added new API "/discovery/{discoveryId}/rules" - for applying rules to all entities which are linked to that particular Discovery
    * Added "DiscoveryService" class - to handle all repository calls & business logic written for the Discovery entity 

* 0.0.39
    * Updated Infrastructure schema.
    * Renamed Lookup to DiscoveryConfig
    * Added new DiscoveryConfigRepository interface, DiscoveryConfigService class - used for fetching DiscoveryConfig value based on type, key and range
    * Added new AduitInfo class - used to store auditing fields when there is CRUD for any entities happen

* 0.0.38
    * Updated Lookup table.
    
* 0.0.37
   * Added new table - "rating".

* 0.0.36
   * Added role-based authorization for all Entities in the cloud discovery tool application.

* 0.0.35
   * Added role-based access for appToServer API in Discovery controller.

* 0.0.34
   * Added role-based access for Infrastructure & Application entities.

* 0.0.33
   * Secured All APIs which are present in the discovery tool using Oauth 2.0 & Azure active directory.

* 0.0.32
   * Added new API - /discovery/:{discoveryId}/relationships to link all applications with infrastructures that are part of the excel file

* 0.0.31
    * Bugfix for delete discovery API - for deleting all associated entities for that discovery. 

* 0.0.30
    * Bugfix for getting all unlinked entity APIs that are associated with every entity present in the discovery tool application. 

* 0.0.29
    * Bugfix for Discovery association APIs present in Application & Infrastructure Entities.

* 0.0.28
    * Added rules to set "CloudReadinessRag" based on "operatingSystem" value in incoming Infrastructure Entity.

* 0.0.27
    * Added custom methods under InfrastructureRepository, ComponentRepository & DependencyRepository to fetch unliked Entity details for respective Entities

* 0.0.26
    * Added custom methods under ApplicationRepository to fetch unliked application details for respective Entities


* 0.0.25
    * Added bi-directional mapping support for ManyToMany mapping from Infrastructure to Component Entity to add associations

* 0.0.24
    * Updated API endpoints for discovery Entity

* 0.0.23
    * Added bi-directional mapping support for ManyToMany mapping from Application to Component & Infrastructure Entities to add associations

* 0.0.22
    * Added new API - "/{discoveryId}/summary" to get count of entities associated with particular discoveryId
    
* 0.0.21
    * Updated multipart file size limit for fileupload API to 5MB in order to support larger files
    
* 0.0.20
    * Updated Azure blob storage file path in fileupload API to include the file type so that ADF can trigger the right pipeline
    
* 0.0.19
    * Updated column size for "description" & "comment" columns in every entities
    
* 0.0.18
    * Added custom error response for file upload api
    
* 0.0.17
    * Updated file name for incoming multipart file in "/fileupload" API
    * Added server compression properties for content-encoding in "application.properties" file
    
* 0.0.16
    * Updated "HealthRag" rules for infrastructure & component entities in "rules.drl" file
    
* 0.0.15
    * Added Pagination support across all entities
    
* 0.0.14
    * Added Application Insights support in discovery tool
    * Added Application Insights property in "application-properties" file
    * Added Application Insights dependency in "pom.xml" file
    * Added trackEvent() & trackException() methods in "FileUploadController" class
    * Added trackEvent() method in "RulesEventHandler" class
    
* 0.0.13
    * Added new class - "DiscoveryService" to update "version1Reference" key when there is DB persist call
    * Renamed "siteName" to "department" in Discovery entity
    * Removed "versionId" in Discovery entity
    * Removed unused variables in "DiscoveryToolApplication" class
    * Updated "@NotBlank" annotation with "@NotNull" in "FileUploadController" class
    * Removed unused imports
    
* 0.0.12
    * Added new class - "FileUploadController" to handle file upload to Azure blob storage
    
* 0.0.11
    * Moved logic to set calculated end of support date fields from RulesEventHandler into service classes 
    * Added additional rule to drools file
    * Added two new columns - "application_group" & "application_type" to Application class 
    * Modified column "primary_tech" to "type" & "os" to "name" in ReferenceTable class 
    * Modified hibernate configuration in application.properties because to avoid booting postgresql errors due to updated entity class
    * Added two new classes - "ReferenceTableService" & "ApplicationService" to handle all repository calls
    
* 0.0.10
    * Added support for exposing "id" key in API response
    
* 0.0.9
    * Added support to ignore entity mappings in all entity classes
    * Removed server.port from the application.properties file
    * Removed security vulnerabilities from DiscoveryToolApplication class
    * Updated Naming convention in ApplicationRepository interface
    
* 0.0.8
    * Added keyvault support for accessing DB details
    * Code change at ApplicationRepository.class & EventRuleHandler.class
    * Updated application.properties file with keyvault support
    * Pom.xml file change, added azure properties, updated "log4j" version
    * Updated Readme.md file
    
* 0.0.7
    * Added new packages "lookup" & "referencetable"
    * Added exclusion for "log4j" library
    * Updated "rules.drl" file
    * Updated "RulesEventHandler.class" with support for calling Repository
    * Added new API's for type based access of "lookup" & "referencetable" in repository interface
    * Added queries for respective entities for fetching respective data from database
    * Updated Readme.md file
    
* 0.0.6
    * Added Dockerfile support for the discoverytool API
    * Updated Readme.md file
    
* 0.0.5
    * Added rule engine support, which uses drools plugin for configuring rules
    * Updated pom.xml with drools dependency
    * Added configuration files, eventHandler file under configuration package
    * Updated Readme.md file
    
* 0.0.4
    * Updated Readme.md file with new .jar name
    * Updated pom.xml file details
    
* 0.0.3
    * Updated Readme.md file, added how to execute in spring boot and through command prompt steps
    * Updated table name in "discovery" entity
    * Updated mapped by details in all 4 entities
    
* 0.0.2
    * Updated Readme.md file
    * Changed "Customer" entity name to "Discovery"
    * Updated mappings present between each entities
    
* 0.0.1
    * First draft checked in
    * Steps to execute pre-commit hooks with updated Readme.md file