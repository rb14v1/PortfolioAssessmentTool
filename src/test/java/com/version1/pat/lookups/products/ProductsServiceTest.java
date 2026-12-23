package com.version1.pat.lookups.products;

import com.version1.pat.PATApplication;
import com.version1.pat.customer.portfolio.RAGStatus;
import com.version1.pat.customer.portfolio.infrastructure.ProductSupportStatus;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.util.StringUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = PATApplication.class)
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@Slf4j
public class ProductsServiceTest {

    @Autowired
    private ProductsService service;

    private List<Product> osList;
    private List<Product> dbList;

    @Test
    public void test_getOperatingSystems() {
        osList = service.getProductList(ProductCategory.OS);

        for (Product os : osList) {
            for (Product.MajorVersion majorVersion : os.getVersions()) {
                if (majorVersion.getMinorVersions() != null)
                    for (Product.MinorVersion minorVersion : majorVersion.getMinorVersions()) {
                        log.info(os.getName() + " " + minorVersion.getVersion() + " " + majorVersion.getEndOfSupportDate());
                    }
                else
                    log.info(os.getName() + " " + majorVersion.getVersion() + " " + majorVersion.getEndOfSupportDate());
            }
        }

        assertEquals(18, osList.size());
        assertEquals("windows-server", osList.get(0).getCode());
        assertEquals("windows", osList.get(1).getCode());
        assertEquals("rhel", osList.get(2).getCode());
        assertEquals("esxi", osList.get(osList.size()-2).getCode());
        assertEquals("otherlinux", osList.get(osList.size()-1).getCode());
    }

    @Test
    public void test_getFuzzyMatchedOperatingSystemAndVersion() {
        check(ProductCategory.OS, "Microsoft Windows Server", "2012", "Microsoft Windows Server", "2012");
        check(ProductCategory.OS, "Microsoft Windows Server 2012", "", "Microsoft Windows Server", "2012");
        check(ProductCategory.OS, "Windows Server", "2012", "Microsoft Windows Server", "2012");
        check(ProductCategory.OS, "Windows Server 2012", null, "Microsoft Windows Server", "2012");
        check(ProductCategory.OS, "RHEL", "7", "Red Hat Enterprise Linux", "7");
        check(ProductCategory.OS, "RHEL", "1", "Red Hat Enterprise Linux", null);
        check(ProductCategory.OS, "RHEL", "7.1", "Red Hat Enterprise Linux", "7.1");
        check(ProductCategory.OS, "RHEL", "7.x", "Red Hat Enterprise Linux", "7");
        check(ProductCategory.OS, "Redhat", "6.1", "Red Hat Enterprise Linux", "6.1");
        check(ProductCategory.OS, "Debian", "6.0.1", "Debian", "6.0.1");
        check(ProductCategory.OS, "Debian 6.0.1", null, "Debian", "6.0.1");
        check(ProductCategory.OS, "Debian 6.0.1 64 bit", null, "Debian", "6.0.1");
        check(ProductCategory.OS, "Debian 6 64 bit", null, "Debian", "6");
        check(ProductCategory.OS, "VMWare", "4", "VMWare Photon", "4.0");
        check(ProductCategory.OS, "Photon", "4", "VMWare Photon", "4.0");
        check(ProductCategory.OS, "Photon", "4.1", "VMWare Photon", null); // minor version not matched
        check(ProductCategory.OS, "Android", "11", null, null);
        check(ProductCategory.OS, "Other Linux", "2.6", "Other Linux", "2.6");
        check(ProductCategory.OS, "Other 2.6.x Linux (64-bit)", "", "Other Linux", "2.6");
        check(ProductCategory.OS, "Red Hat Enterprise Linux 6 (64-bit)", "", "Red Hat Enterprise Linux", "6");
        check(ProductCategory.OS, "Red Hat Enterprise Linux", "", "Red Hat Enterprise Linux", "");
        check(ProductCategory.OS, "CentOS 4/5 or later (64-bit)", "", "CentOS", "");
        check(ProductCategory.OS, "Red Hat Enterprise Linux 7 (64-bit)", "", "Red Hat Enterprise Linux", "7");
        check(ProductCategory.OS, "CentOS 6 (64-bit)", "", "CentOS", "6");
        check(ProductCategory.OS, "Red Hat Enterprise Linux 8 (64-bit)", "", "Red Hat Enterprise Linux", "8");
        check(ProductCategory.OS, "SUSE Linux (64-bit)", "", "SUSE Linux Enterprise Server", "");
        check(ProductCategory.OS, "Other 2.6.x Linux (32-bit)", "", "Other Linux", "2.6");
    }

    private void check(ProductCategory category, String userEnteredName, String userEnteredVersion, String expectedName, String expectedVersion) {
        Optional<MatchedProduct> matchedProduct = service.fuzzySearch(category, userEnteredName, userEnteredVersion);
        if (expectedName == null)
            assertTrue(matchedProduct.isEmpty());
        else {
            assertNotNull(matchedProduct.get());
            assertEquals(expectedName, matchedProduct.get().getName());

            if (StringUtils.hasText(expectedVersion)) {
                assertNotNull(matchedProduct.get().getVersion());
                assertEquals(expectedVersion, matchedProduct.get().getVersion().getVersion());
            }
        }
    }

    @Test
    public void test_stripWildcard() throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        checkStripWildcard("RHEL 7.x", "RHEL 7");
        checkStripWildcard("RHEL 7.X", "RHEL 7");
        checkStripWildcard("RHEL 7.x 64 bit", "RHEL 7 64 bit");
        checkStripWildcard("Microsoft Windows Server 2012", "Microsoft Windows Server 2012");
        checkStripWildcard("Microsoft Windows Server 2012. 64 bit", "Microsoft Windows Server 2012. 64 bit");
    }

    private void checkStripWildcard(String input, String expected) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method method = ProductsService.class.getDeclaredMethod("stripWildcardMinorVersion", String.class);
        method.setAccessible(true);
        assertEquals(expected, method.invoke(service, input));
    }

    @Test
    public void test_stripProcessorArchitecture()  throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        checkStripProcessorArchitecture("Windows Server 2012 32 bit", "Windows Server 2012 ");
        checkStripProcessorArchitecture("Windows Server 2012 (32 bit)", "Windows Server 2012 ");
        checkStripProcessorArchitecture("Windows Server 2012 (32-bit)", "Windows Server 2012 ");
        checkStripProcessorArchitecture("Windows Server 2012 32-bit", "Windows Server 2012 ");
        checkStripProcessorArchitecture("Windows Server 2012 64 bit", "Windows Server 2012 ");
        checkStripProcessorArchitecture("Windows Server 2012 (64 bit)", "Windows Server 2012 ");
        checkStripProcessorArchitecture("Windows Server 2012 (64-bit)", "Windows Server 2012 ");
        checkStripProcessorArchitecture("Windows Server 2012 64-bit", "Windows Server 2012 ");
        checkStripProcessorArchitecture("Windows Server 2012", "Windows Server 2012");
        checkStripProcessorArchitecture("Windows Server 2012 32 bits", "Windows Server 2012 s");
        checkStripProcessorArchitecture("Windows Server 2012 32 buts", "Windows Server 2012 32 buts");
    }

    private void checkStripProcessorArchitecture(String input, String expected) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException {
        Method method = ProductsService.class.getDeclaredMethod("stripProcessorArchitecture", String.class);
        method.setAccessible(true);
        assertEquals(expected, method.invoke(service, input));
    }

    @Test
    public void testMiniVersionSupportStatus() {
        Optional<MatchedProduct> matchingOS = service.fuzzySearch(ProductCategory.OS, "Red Hat Enterprise Linux", "7.7");
        assertEquals(matchingOS.isEmpty(), false);
        assertEquals(matchingOS.get().getVersion().getSupportStatus(), ProductSupportStatus.EXTENDED);
        assertEquals(matchingOS.get().getVersion().getSupportStatusRAG(), RAGStatus.AMBER);
    }


    @Test
    public void test_getDatabases() {
        dbList = service.getProductList(ProductCategory.DB);

        for (Product product : dbList) {
            for (Product.MajorVersion majorVersion : product.getVersions()) {
                if (majorVersion.getMinorVersions() != null)
                    for (Product.MinorVersion minorVersion : majorVersion.getMinorVersions()) {
                        log.info(product.getName() + " " + minorVersion.getVersion() + " " + majorVersion.getEndOfSupportDate());
                    }
                else
                    log.info(product.getName() + " " + majorVersion.getVersion() + " " + majorVersion.getEndOfSupportDate());
            }
        }

        assertEquals(9, dbList.size());
        assertEquals("oracle-database", dbList.get(0).getCode());
        assertEquals("mssqlserver", dbList.get(1).getCode());
        assertEquals("apache-cassandra", dbList.get(dbList.size() - 1).getCode());
    }

    @Test
    public void test_getFuzzyMatchedDatabase() {
        check(ProductCategory.DB, "Oracle", "12", "Oracle", null);
        check(ProductCategory.DB, "Oracle", "12c", "Oracle", null);
        check(ProductCategory.DB, "Oracle DB", null, "Oracle", null);
        check(ProductCategory.DB, "Oracle Database Server", null, "Oracle", null);

        check(ProductCategory.DB, "Oracle", "10.2", "Oracle", "10.2");
        check(ProductCategory.DB, "Oracle", "11.1", "Oracle", "11.1");
        check(ProductCategory.DB, "Oracle", "11.2", "Oracle", "11.2");
        check(ProductCategory.DB, "Oracle", "12.1", "Oracle", "12.1");
        check(ProductCategory.DB, "Oracle", "12.2", "Oracle", "12.2");
        check(ProductCategory.DB, "Oracle", "19", "Oracle", "19");

        check(ProductCategory.DB, "PostgreSQL", "", "PostgreSQL", null);
        check(ProductCategory.DB, "Postgres", "", "PostgreSQL", null);
        check(ProductCategory.DB, "Postgres DB", "", "PostgreSQL", null);
        check(ProductCategory.DB, "PostgreSQL", "19", "PostgreSQL", null);
        check(ProductCategory.DB, "PostgreSQL", "15", "PostgreSQL", null);
    }

    @Test
    public void test_getTechnologies() {
        List<Product> techList = service.getProductList(ProductCategory.TECH);

        for (Product product : techList) {
            for (Product.MajorVersion majorVersion : product.getVersions()) {
                if (majorVersion.getMinorVersions() != null)
                    for (Product.MinorVersion minorVersion : majorVersion.getMinorVersions()) {
                        log.info(product.getName() + " " + minorVersion.getVersion() + " " + majorVersion.getEndOfSupportDate());
                    }
                else
                    log.info(product.getName() + " " + majorVersion.getVersion() + " " + majorVersion.getEndOfSupportDate());
            }
        }

        assertEquals(54, techList.size());
        assertEquals("alibaba-dragonwell", techList.get(0).getCode());
        assertEquals("amazon-corretto", techList.get(1).getCode());
        assertEquals("wagtail", techList.get(techList.size() - 1).getCode());
    }

    @Test
    public void test_getFuzzyMatchedTechnology() {
        check(ProductCategory.TECH, "Java", "11", "Java", "11");
        check(ProductCategory.TECH, "Java", "20", "Java", "20");
        check(ProductCategory.TECH, "java", "50", "Java", null);
        check(ProductCategory.TECH, "java", null, "Java", null);
        check(ProductCategory.TECH, "java jdk", "19", "Java", "19");

        check(ProductCategory.TECH, "Dotnet", "7", "Microsoft .NET", "7");
        check(ProductCategory.TECH, "dotnet", "6.0", "Microsoft .NET", "6");
        check(ProductCategory.TECH, "dotnet", null, "Microsoft .NET", null);
        check(ProductCategory.TECH, "dotnet", "6.5", "Microsoft .NET", null);


    }
}
