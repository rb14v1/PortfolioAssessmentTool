# Schema Migration

We have configured [Liquibase](https://docs.liquibase.com/home.html) to automatically apply database migrations upon application startup. For detailed information on how to set up and configure Liquibase with a Spring Boot Application, please refer to the following resources:

- [Spring Boot documentation](https://docs.spring.io/spring-boot/docs/current/reference/html/howto.html#howto.data-initialization.migration-tool.liquibase)
- [Liquibase with Spring Boot](https://docs.liquibase.com/tools-integrations/springboot/using-springboot-with-maven.html?Highlight=spring%20boot)

## Pre-requisite

Before proceeding, ensure that you have set up the local development environment as documented in `local-developer-setup`. This should include configuring the connection to your own specific database.

## Changeset
Liquibase provides support for different formats like SQL, XML, JSON, and YAML for the changeset files. 
However, we have chosen SQL as our primary format due to its smaller learning curve. To apply changes to the target database, 
we need to create a changeset in a .sql file located under the `/src/main/resources/db/changelog/changes` folder. 
It's recommended to have one change per changeset and to group related changesets in a single file.

To maintain a consistent naming convention for our change files, we use a 3-digit prefix with leading zeros. 
For instance, the file for the sample change given below could be named `001-create-sample-table.sql`.

```roomsql
--liquibase formatted sql
--changeset smithj:create_sample_table
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name ='sample_table'

CREATE TABLE sample_table (
    a_column VARCHAR(255)
);

--rollback drop table sample_table
```
In the sample above, we have defined a changeset with a unique identifier of `smithj:create_sample_table` (`author:id`). 
We are using the `precondition-sql-check` attribute to ensure that the SQL script is executed only if the defined check passes. 
In the event of a failure, we have chosen to mark the changeset as already executed using the `MARK_RAN` flag. You can learn more about preconditions [here](https://docs.liquibase.com/concepts/changelogs/preconditions.html?Highlight=preconditions).

It is important to include the line `--liquibase formatted sql` at the beginning of the changelog file. 
This line helps Liquibase correctly parse the content of the file, including essential instructions like the changeset ID and preconditions. 
If this line is omitted, Liquibase may not detect the format of the file correctly, resulting in errors or unexpected behavior during execution.

Including `--rollback` statements is recommended to facilitate the reversal of changes if necessary.

## Changelog
After creating your change file, you must add the path to the file within the `<databaseChangeLog>` element in
the `/src/main/resources/db/changelog/changelog-master.xml` file. To avoid conflicts, it's important to communicate the details of your 
change and numbering with other developers on the project. This will help ensure that each change has a unique identifier and prevent any 
unintended conflicts when merging code.

## Apply Changes
### On Startup
When you start up the application, Liquibase will attempt to execute your change file if it is well formatted and meets the precondition checks. 
If the scripts execute successfully or are marked as "ran", you will not only see the changes that have been made to the database but also the 
corresponding change log entries per changeset in the `databasechangelog` table of your database.

### MVN Liquibase Plugin
You also have the option of applying the changes using the `mvn liquibase` plugin. To use this option, you need to ensure that the 
following properties are correctly set in your `/src/main/resources/secrets.properties` file.
```properties
#mvn-liquibase
changeLogFile=src/main/resources/db/changelog/changelog-master.xml
url=jdbc:postgresql://{url}
username=
password=
driver=org.postgresql.Driver
```

Once configured, you can use the `mvn liquibase:update` command to issue updates to the database. 

## Rollback
During local feature development, if you need to roll back changes, with `mvn liquibase` plugin configured, you can use the `mvn liquibase:rollback '-Dliquibase.rollbackCount=1'` command. 
The `-Dliquibase.rollbackCount=1` flag specifies the number of changesets to roll back. Liquibase can revert certain type of
changes automatically, like `create table`, `rename column` and `add column`, but it is recommended to explicitly state the rollback instructions as part of your changeset using the 
`--rollback` attribute. If you need to discard the change altogether then, after issuing `mvn liquibase:rollback` command, please remove the change file and changelog entry from 
`/src/main/resources/db/changelog/changelog-master.xml` as well. You can have a look at the SQL script that Liquibase would run for your updates/rollbacks using the following 
- For yet to be applied changes - `mvn liquibase:updateSQL`
- For a rollback - `mvn liquibase:rollbackSQL '-Dliquibase.rollbackCount=1`
- For a rollback on yet to be applied changes`mvn liquibase:futureRollbackSQL`

For further options to rollback please refer to the documentation [here](https://docs.liquibase.com/tools-integrations/maven/commands/maven-rollback.html?Highlight=rollback)
## Do
- Have one change per changeset to make it easier to track and manage changes.
- Have one change file for related changesets to keep related changes together for better organization.
- Include rollback statements in your changeset to make it easier to revert changes if needed. If you have multiple statements in your changeset, 
ensure the rollback statements are in the reverse order to the change statements.
- Iterate through a series of updates and rollbacks during local development to limit the number of change files per feature(pull/merge request) and ensure that 
everything is working as intended before committing changes.

## Don't
- Modify a changeset that has already been integrated into master and deployed. Instead, add a new changeset and roll it forward.
- Execute Liquibase commands against deployment environments from your local machine. Let the CI/CD take care of deployments to avoid 
issues with version control and unintended changes to the database schema.

## Troubleshooting
| Scenario                   | Possible Cause                                                                   | Action                          |
|---|----------------------------------------------------------------------------------|---| 
| Check sum validation failed | You have one or more changeset which has been modified since it was last applied | `mvn liquibase:clearCheckSums`  |

