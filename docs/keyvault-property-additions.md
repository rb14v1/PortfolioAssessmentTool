# Adding properties to Key Vault

### 1. Add property in key vault

* In Azure Portal, go to Key Vault e.g. DEV: cdtool-kv-dev
* Select Secrets under subheading Objects
* Select Generate/Import
* Enter a name for the secret, this will be referenced by the app service
* Enter the secret value e.g. username or url, which you wish to use in your application properties
* Click create

### 2. Add secret to App service configuration
* In Azure Portal, go to your App Service e.g. DEV: cdtool-app-dev 
* Select configuration under subheading
* Select New Application Setting
* Enter the name which will be what you reference in your application.properties file
* Enter the secret value you created for example: @Microsoft.KeyVault(SecretUri=https://cdtool-kv-dev.vault.azure.
  net/secrets/Carbon-Calculator-URL/) Carbon-Calculator-URL references the name for the secret created in step one.
* Click Ok
* Click Save
* The source column for your newly added value will then change to 'Key vault Reference' with a green tick (this 
  many take a few minutes to go from a grey question mark to green tick)

