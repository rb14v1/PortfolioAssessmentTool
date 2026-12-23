# Developer Environment setup procedure

### 1. Clone this repository

* Make sure Java [11](https://www.guru99.com/install-java.html) & [Maven](https://mkyong.com/maven/how-to-install-maven-in-windows/) are installed & respective paths are set under system "Environment variables".

* Once cloned, you can create feature branches from the master.

* Add a secrets.properties file to src/main/resources with values for the dev connection. Please ask another dev for a copy. If unsure, just copy all properties from application.properties that are secrets into this file and set the value for them. This will then override those in application.properties.
    ```
    spring.datasource.url=${dburl}
    spring.datasource.username=${dbuser}
    spring.datasource.password=${dbpassword}
    
    #Azure blob storage
    blob.connection-string=${containerdetails}
    blob.container-name=clouddiscovery
    
    #Instrumentation Key#
    azure.application-insights.instrumentation-key=${instrumentationdetails}
    
    #Azure AD integration
    spring.cloud.azure.active-directory.enabled=true
    spring.cloud.azure.active-directory.credential.client-id=${clientid}
    spring.cloud.azure.active-directory.app-id-uri=${apiurl}
    ```
	
* Replace all values present in the form of "${}" with their actual associated secret value present in Azure key vault. All respective secret's found [here](https://portal.azure.com/#@version1.onmicrosoft.com/resource/subscriptions/3427f6bc-afe3-4c07-8167-74321478dee8/resourceGroups/cloud-discovery-tool/providers/Microsoft.KeyVault/vaults/discoverytool/secrets).

* Once all values under string "${}" are replaced with original values. Add your IP address before starting the application [here](https://portal.azure.com/#@version1.onmicrosoft.com/resource/subscriptions/3427f6bc-afe3-4c07-8167-74321478dee8/resourceGroups/cloud-discovery-tool/providers/Microsoft.DBforPostgreSQL/flexibleServers/clouddiscoverytool/networking).

* Add an application-insights.json file to src/main/resources with the following value. This is needed in case you want to log your local dev env to App Insights. Likely to be unneeded
    ```
    {
      "connectionString": "%value%"
    }
    ```

* Replace %value% with the App Insights Connection String from Dev.

### 1. Install IntelliJ (Community Edition is fine)

* Navigate to this [link](https://www.jetbrains.com/idea/download/#section=windows)
* Download and install.

### 2. Configure IntelliJ 

* Add [JDK](https://www.jetbrains.com/help/idea/sdk.html#jdk) under project settings.
* Create a new Maven Run Configuration with "spring-boot:run" as the goal.
* Under Java Options, click Modify link, then Environment Variables.
* Add new environment variable - APPLICATIONINSIGHTS_CONFIGURATION_FILE=%Value% where %Value% is the file location of application-insights.json.
* For code linter, add google approved [style guide](https://version1.sharepoint.com/sites/foundations/SitePages/How-to-use-google-style-sheet-for-formatting-Java-code.aspx) inorder to format code with respect to industry standards.
* Install [lombok](https://projectlombok.org/setup/intellij).
* For running PAT, click on "Run" > "Edit Configuration" > click on "+" to add "Application" > Provide any name under "Name" > Under "Build and run" select installed JDK's path > on the right search bar select main file which is "com.version1.pat.PATApplication" > click on "Apply" & "Run".
![How_to_run_pat_in_local](../docs/images/How_to_run_pat_in_local.png)

### 3. Setup Postman
* Download & import collection [file](docs/postman_collection/PAT.postman_collection) in postman.
* Once imported, click on the imported collection "Portfolio Assessment Tool" & under the "Authorization" section scroll all the way down & click on the "Get New Access Token" button to generate a token.
![Postman_collection_token_generation_process](../docs/images/Postman_collection_token_generation_process.png)
* Once successfully authenticated, click on the "Use Token" button popped up on postman to include generated tokens across APIs present in the collection.
![Postman_collection_step_to_use_token](../docs/images/Postman_collection_step_to_use_token.png)

### 4. Setup P2S VPN Connections
* This setup is required to access secured connections for respective environments & to access their DBs locally.
* For different environments need to download that particular environment's Virtual Network Gateway.
* Download the "clientcert.pfx" file [here](https://portal.azure.com/#@version1.onmicrosoft.com/asset/Microsoft_Azure_KeyVault/Certificate/https://discoverytool.vault.azure.net/certificates/p2s-pat/f8a692e533df4956ab41d7cbadfbf7c8) & click on "Download in PFX/PEM format".
* From the Search Bar, search for "Manage User Certificates".
![Vnet_local_setp_up_step_1](../docs/images/Vnet_local_setp_up_step_1.png)
* Release the "Personal" folder and "Right-Click"  on Certificates  > All Tasks > Import.
![Vnet_local_setp_up_step_2](../docs/images/Vnet_local_setp_up_step_2.png)
* Click next, and browse the location where "clientcert.pfx" file was downloaded (email attached file).
![Vnet_local_setp_up_step_3](../docs/images/Vnet_local_setp_up_step_3.png)
* Click next, Get the password [here](https://portal.azure.com/#@version1.onmicrosoft.com/asset/Microsoft_Azure_KeyVault/Secret/https://discoverytool.vault.azure.net/secrets/vnet-password/) & click Next.
![Vnet_local_setp_up_step_4](../docs/images/Vnet_local_setp_up_step_4.png)
* Click next & Finish. Once the import is successful, the pop message comes.
![Vnet_local_setp_up_step_5](../docs/images/Vnet_local_setp_up_step_5.png)
* For configuring dev vnet setup locally. Login to Azure Portal and navigate to Virtual Network Gateway under. Login to Azure Portal and navigate to Virtual Network Gateway under [migtool-dev](https://portal.azure.com/#@version1.onmicrosoft.com/resource/subscriptions/7612d256-49e3-45f7-a02f-4a1528d2b269/resourceGroups/migTool-dev/providers/Microsoft.Network/virtualNetworkGateways/cdtool-vng-dev/pointtositeconfiguration) resource group & click on "Download VPN Client" option.
![Vnet_local_setp_up_step_6](../docs/images/Vnet_local_setp_up_step_6.png)
* Double click on the downloaded exe file "VpnClientSetupAmd64.exe" & Click "More Info" >  "Run Anyway".
* Once the VPN is configured, test the connection.
* Click on the "cmdt-vnet-dev" VPN and Click "Connect".
![Vnet_local_setp_up_step_7](../docs/images/Vnet_local_setp_up_step_7.png)
* Once the connection is successful, VPN says Connected.
* Note: Use "10.220.48.4" as the postgresql server name for the dev instance. Different environments has different server names.