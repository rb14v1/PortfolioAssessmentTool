# Troubleshooting

Refer to our troubleshooting guide to find out the issues in the application.

| Sl No. | Symptoms | Cause | Solution |
| --- | --- | --- | --- |
| 1 | Not able to create a service connection | This may be due to a service connection already existing | Always search if the connection already exists. Make sure the filter is disabled for the search to find proper Service connections.  |
| 2 | An error occurs in the application  | There might be some code error. | Application can be troubleshot by using Spring tool suite and Azure data studio for connecting database hosted in Azure. <br/> Breakpoint can be applied to application source code in Debug mode will help the developers to troubleshoot the application locally.  |
| 3 | An error occurs in the application | An internal error might be occurred | Access the application insights to see the error occurred in the application. Then fix the error using development tools like Spring tool suite or eclipse|
