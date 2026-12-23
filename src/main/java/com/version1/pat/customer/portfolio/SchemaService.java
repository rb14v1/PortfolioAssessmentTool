package com.version1.pat.customer.portfolio;

import com.version1.pat.customer.portfolio.excel.SheetType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationDto;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentDto;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.dependency.DependencyDto;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureDto;
import com.version1.pat.util.ExcelColumn;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class SchemaService {

    @Autowired
    private SchemaService _self;

    @Cacheable("sheetNames")
    public Map<Class, String> getSheetNames() {
        Map<Class, String> sheetNames = new HashMap<>();
        sheetNames.put(ApplicationDto.class, SheetType.APPLICATION.getSheetName());
        sheetNames.put(InfrastructureDto.class, SheetType.INFRASTRUCTURE.getSheetName());
        sheetNames.put(ComponentDto.class, SheetType.COMPONENT.getSheetName());
        sheetNames.put(DependencyDto.class, SheetType.DEPENDENCY.getSheetName());
        return sheetNames;
    }

    @Cacheable("columnNames")
    public Map<Class, Map<String, String>> getColumnNames() {
        Map<Class, Map<String, String>> columnNames = new HashMap<>();
        columnNames.put(ApplicationDto.class, getColumnNamesForClass(Application.class));
        columnNames.put(InfrastructureDto.class, getColumnNamesForClass(Infrastructure.class));
        columnNames.put(ComponentDto.class, getColumnNamesForClass(Component.class));
        columnNames.put(DependencyDto.class, getColumnNamesForClass(Dependency.class));
        return columnNames;
    }

    private Map<String, String> getColumnNamesForClass(Class entityClass) {
        List<Field> fields = new ArrayList<>(List.of(entityClass.getDeclaredFields()));
        fields.addAll(List.of(Entity.class.getDeclaredFields()));
        Map<String, String> columnNamesForClass = new HashMap<>();
        for (Field field : fields) {
            if (field.isAnnotationPresent(ExcelColumn.class)) {
                field.setAccessible(true);
                columnNamesForClass.put(field.getName(), field.getAnnotation(ExcelColumn.class).name());
            }
        }
        return columnNamesForClass;
    }

    @Cacheable("columnName")
    public String getColumnName(Class entityClass, String fieldName){
        return _self.getColumnNamesForClass(entityClass).get(fieldName);
    }
}
