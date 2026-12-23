package com.version1.pat.customer.portfolio.excel;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.application.technology.TechnologyToExcelService;
import com.version1.pat.customer.portfolio.datacentre.DataCentreToExcelService;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraRepository;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompRepository;
import com.version1.pat.customer.portfolio.link_tables.LinkRecord;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompRepository;
import com.version1.pat.notifications.DownloadStep;
import com.version1.pat.notifications.NotificationsService;
import lombok.extern.slf4j.Slf4j;
import java.lang.reflect.Method;
import org.apache.poi.ooxml.POIXMLDocumentPart;
import org.apache.poi.xssf.model.CalculationChain;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class PortfolioToExcelService {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private AppInfraRepository appInfraRepository;

    @Autowired
    private AppCompRepository appCompRepository;

    @Autowired
    private InfraCompRepository infraCompRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private NotificationsService notificationsService;

    @Autowired
    private DataCentreToExcelService dataCentreToExcelService;

    @Autowired
    private TechnologyToExcelService technologyToExcelService;

    public SXSSFWorkbook writePortfolioToExcel(Customer customer)
            throws Exception {
        log.info("Inside writePortfolioToExcel service method for customer " + customer.getId());

        SXSSFWorkbook workbook = new SXSSFWorkbook(documentService.downloadWorkbook(customer));
        workbook.setCompressTempFiles(true);

        new AppSheetUpdater(workbook, customer).update();
        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_2_APPS_LOADED);

        new InfraSheetUpdater(workbook, customer).update();
        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_3_INFRA_LOADED);

        new ComponentSheetUpdater(workbook, customer).update();
        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_4_COMPS_LOADED);

        new DependencySheetUpdater(workbook, customer).update();
        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_5_DEPS_LOADED);

        List<? extends LinkRecord> appInfras = appInfraRepository.findLinkRecordsByCustomerId(customer.getId());
        new AppInfraSheetUpdater(workbook, customer, appInfras).update();
        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_6_AI_LOADED);

        List<? extends LinkRecord> appComponents = appCompRepository.findLinkRecordsByCustomerId(customer.getId());
        new AppCompSheetUpdater(workbook, customer, appComponents).update();
        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_7_AC_LOADED);

        List<LinkRecord> appDeps = applicationRepository.findAppDependencyLinkRecordsByCustomerId(customer.getId());
        new AppDepSheetUpdater(workbook, customer, appDeps).update();
        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_8_AD_LOADED);

        List<LinkRecord> InfraComp = infraCompRepository.findLinkRecordsByCustomerId(customer.getId());
        new InfraCompSheetUpdater(workbook, customer, InfraComp).update();
        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_9_IC_LOADED);

        dataCentreToExcelService.writeDataCentresToExcel(customer, workbook);
        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_10_DC_LOADED);

        technologyToExcelService.writeTechnologiesToExcel(customer, workbook);
        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_11_TECH_LOADED);

        removeCalcChain(workbook.getXSSFWorkbook());

        log.info("Exiting writePortfolioToExcel for customer " + customer.getId());
        return workbook;
    }

    private static void removeCalcChain(XSSFWorkbook workbook) throws Exception {
        CalculationChain calcchain = workbook.getCalculationChain();
        Method removeRelation = POIXMLDocumentPart.class.getDeclaredMethod("removeRelation", POIXMLDocumentPart.class);
        removeRelation.setAccessible(true);
        removeRelation.invoke(workbook, calcchain);
    }
}
