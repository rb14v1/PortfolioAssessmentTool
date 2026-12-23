package com.version1.pat.customer;

public class ProjectTest {
  public static Project getMockProject() {
    Project project = new Project();
    project.setId(1l);
    project.setAtlasProjectCode(89471285);
    project.setAtlasProjectName("AWS Migration Project");
    project.setType(ProjectType.MIGRATION);
    return project;
  }
}
