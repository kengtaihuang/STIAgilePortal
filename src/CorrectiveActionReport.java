package com;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;

import com.agile.api.*;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.Collections;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CorrectiveActionReport {
	public static IAgileSession       session  = null;
    public static AgileSessionFactory factory;
    
    //- PR -
    private int PageTwo_ModelName = 2011;
    private int PageTwo_CustomerMaterialNumber = 1304;
    private int PageTwo_RMARegion = 2022;
    private int PageTwo_RMANumber = 2008;
    private int PageTwo_Customer = 2009;
    private int CoverPage_Description = 4866;
    private int PageThree_ProblemDiagnosticDetails = 1569;
    //- QCR -
    private int PageTwo_ContainmantActions = 2017;
    private int PageTwo_ICARemark = 2018;
    private int PageTwo_RootCause1 = 2019;
    private int PageTwo_RootCause2 = 1331;
    private int PageTwo_RootCause3 = 1332;
    private int PageThree_CorrectiveAction1EffectiveFrom = 1568;
    private int PageThree_CorrectiveAction2EffectiveFrom = 1573;
    private int PageThree_CorrectiveAction3EffectiveFrom = 2000003300;
    private int PageThree_CorrectiveAction1 = 1567;
    private int PageThree_CorrectiveAction2 = 1572;
    private int PageThree_CorrectiveAction3 = 2000003299;
    private int PageThree_PreventiveAction1EffectiveFrom = 1570;
    private int PageThree_PreventiveAction2EffectiveFrom = 2000003297;
    private int PageThree_PreventiveAction3EffectiveFrom = 2000003302;
    private int PageThree_QAValidation1 = 1571;
    private int PageThree_QAValidation2 = 2000003298;
    private int PageThree_QAValidation3 = 2000003303;
    private int PageThree_PreventiveAction1 = 1569;
    private int PageThree_PreventiveAction2 = 1574;
    private int PageThree_PreventiveAction3 = 2000003301;
    
    //- PR -
    private String PR_PageTwo_ModelName = "";
    private String PR_PageTwo_CustomerMaterialNumber = "";
    private String PR_PageTwo_RMARegion = "";
    private String PR_PageTwo_RMANumber = "";
    private String PR_PageTwo_Customer = "";
    private String PR_CoverPage_Description = "";
    private String PR_PageThree_ProblemDiagnosticDetails = "";   
    //- QCR -
    private String QCR_PageTwo_ContainmantActions = "";
    private String QCR_PageTwo_ICARemark = "";
    private String QCR_PageTwo_RootCause1 = "";
    private String QCR_PageTwo_RootCause2 = "";
    private String QCR_PageTwo_RootCause3 = "";
    private String QCR_PageThree_CorrectiveAction1EffectiveFrom = "";
    private String QCR_PageThree_CorrectiveAction2EffectiveFrom = "";
    private String QCR_PageThree_CorrectiveAction3EffectiveFrom = "";
    private String QCR_PageThree_CorrectiveAction1 = "";
    private String QCR_PageThree_CorrectiveAction2 = "";
    private String QCR_PageThree_CorrectiveAction3 = "";
    private String QCR_PageThree_PreventiveAction1EffectiveFrom = "";
    private String QCR_PageThree_PreventiveAction2EffectiveFrom = "";
    private String QCR_PageThree_PreventiveAction3EffectiveFrom = "";
    private String QCR_PageThree_QAValidation1 = "";
    private String QCR_PageThree_QAValidation2 = "";
    private String QCR_PageThree_QAValidation3 = "";
    private String QCR_PageThree_PreventiveAction1 = "";
    private String QCR_PageThree_PreventiveAction2 = "";
    private String QCR_PageThree_PreventiveAction3 = "";
    
    private String getJBossProperty(String str){
         String resp = "";
         try{
            BufferedReader reader = new BufferedReader(new FileReader("/home/rapit/wildfly-10/WILDFLYPROPERTY.txt")); 
            String line = null;
            while ((line = reader.readLine()) != null){
                if(line.startsWith(str)){
                    resp = line.substring(line.indexOf("=")+1, line.length());
                    break;
                }
            }
            reader = null;
          }catch(Exception e){
            e.printStackTrace();
          }
         return resp;
    }
    private IAgileSession connect(IAgileSession session)
            throws APIException {
        System.setProperty("disable.agile.sessionID.generation","true"); // for ldap issue
        System.setProperty("java.protocol.handler.pkgs","com.sun.net.ssl.internal.www.protocol");
        System.setProperty("ssl.SocketFactory.provider","com.sun.net.ssl.internal.SSLSocketFactoryImpl");
        System.setProperty("UseSunHttpHandler", "true");
        HashMap params = new HashMap();
        String a_user = getJBossProperty("px_etobto.agile.user");
        String a_pwd = getJBossProperty("px_etobto.agile.password");
        String a_url = getJBossProperty("px_etobto.agile.url");			
        params.put(AgileSessionFactory.USERNAME, a_user);
        params.put(AgileSessionFactory.PASSWORD, a_pwd);
        return AgileSessionFactory.getInstance(a_url).createSession(params);
    }
    public String getQCRPageTwoData(String gcrNumber){
        String ret = "";
        try{
            IAgileClass partSubclass = session.getAdminInstance().getAgileClass("QCR");
            IQualityChangeRequest qcr = (IQualityChangeRequest)session.getObject(partSubclass, gcrNumber);
            if(qcr != null){
                ITable table = qcr.getTable(ItemConstants.TABLE_PAGETWO);               
                Iterator pg2Iter = table.getTableIterator();
                while (pg2Iter.hasNext()) {
                    IRow row = (IRow)pg2Iter.next();                   
                    QCR_PageTwo_ContainmantActions = row.getCell(PageTwo_ContainmantActions).getValue().toString();
                    QCR_PageTwo_ICARemark = row.getCell(PageTwo_ICARemark).getValue().toString();
                    QCR_PageTwo_RootCause1 = row.getCell(PageTwo_RootCause1).getValue().toString();
                    QCR_PageTwo_RootCause2 = row.getCell(PageTwo_RootCause2).getValue().toString();
                    QCR_PageTwo_RootCause3 = row.getCell(PageTwo_RootCause3).getValue().toString();
                    System.out.println("QCR_PageTwo_ContainmantActions:" + QCR_PageTwo_ContainmantActions);
                    System.out.println("QCR_PageTwo_ICARemark:" + QCR_PageTwo_ICARemark);
                    System.out.println("QCR_PageTwo_RootCause1:" + QCR_PageTwo_RootCause1);
                    System.out.println("QCR_PageTwo_RootCause2:" + QCR_PageTwo_RootCause2);
                    System.out.println("QCR_PageTwo_RootCause3:" + QCR_PageTwo_RootCause3);
                }                                
                ret = "Done";
            }else{
                ret = "Error:QCR Page Two Data is missing in PLM";
                System.out.println("QCR Data is missing in PLM");
            }
        } catch (Exception e) {
            ret = "Error:getQCRPageTwoData Exception";
            e.getMessage();
        }
        return ret;
    }
    public String getQCRPageThreeData(String gcrNumber){
        String ret = "";
        try{
            IAgileClass partSubclass = session.getAdminInstance().getAgileClass("QCR");
            IQualityChangeRequest qcr = (IQualityChangeRequest)session.getObject(partSubclass, gcrNumber);
            if(qcr != null){
                ITable table = qcr.getTable(ItemConstants.TABLE_PAGETHREE);               
                Iterator pg2Iter = table.getTableIterator();
                while (pg2Iter.hasNext()) {
                    IRow row = (IRow)pg2Iter.next();
    
                    QCR_PageThree_CorrectiveAction1EffectiveFrom = row.getCell(PageThree_CorrectiveAction1EffectiveFrom).getValue().toString();
                    QCR_PageThree_CorrectiveAction2EffectiveFrom = row.getCell(PageThree_CorrectiveAction2EffectiveFrom).getValue().toString();
                    QCR_PageThree_CorrectiveAction3EffectiveFrom = row.getCell(PageThree_CorrectiveAction3EffectiveFrom).getValue().toString();
                    System.out.println("QCR_PageThree_CorrectiveAction1EffectiveFrom:" + QCR_PageThree_CorrectiveAction1EffectiveFrom);
                    System.out.println("QCR_PageThree_CorrectiveAction2EffectiveFrom:" + QCR_PageThree_CorrectiveAction2EffectiveFrom);
                    System.out.println("QCR_PageThree_CorrectiveAction3EffectiveFrom:" + QCR_PageThree_CorrectiveAction3EffectiveFrom);
                    
                    QCR_PageThree_CorrectiveAction1 = row.getCell(PageThree_CorrectiveAction1).getValue().toString();
                    QCR_PageThree_CorrectiveAction2 = row.getCell(PageThree_CorrectiveAction2).getValue().toString();
                    QCR_PageThree_CorrectiveAction3 = row.getCell(PageThree_CorrectiveAction3).getValue().toString();
                    System.out.println("QCR_PageThree_CorrectiveAction1:" + QCR_PageThree_CorrectiveAction1);
                    System.out.println("QCR_PageThree_CorrectiveAction2:" + QCR_PageThree_CorrectiveAction2);
                    System.out.println("QCR_PageThree_CorrectiveAction3:" + QCR_PageThree_CorrectiveAction3);
                    
                    QCR_PageThree_PreventiveAction1EffectiveFrom = row.getCell(PageThree_PreventiveAction1EffectiveFrom).getValue().toString();
                    QCR_PageThree_PreventiveAction2EffectiveFrom = row.getCell(PageThree_PreventiveAction2EffectiveFrom).getValue().toString();
                    QCR_PageThree_PreventiveAction3EffectiveFrom = row.getCell(PageThree_PreventiveAction3EffectiveFrom).getValue().toString();
                    System.out.println("QCR_PageThree_PreventiveAction1EffectiveFrom:" + QCR_PageThree_PreventiveAction1EffectiveFrom);
                    System.out.println("QCR_PageThree_PreventiveAction2EffectiveFrom:" + QCR_PageThree_PreventiveAction2EffectiveFrom);
                    System.out.println("QCR_PageThree_PreventiveAction3EffectiveFrom:" + QCR_PageThree_PreventiveAction3EffectiveFrom);
    
                    QCR_PageThree_QAValidation1 = row.getCell(PageThree_QAValidation1).getValue().toString();
                    QCR_PageThree_QAValidation2 = row.getCell(PageThree_QAValidation2).getValue().toString();
                    QCR_PageThree_QAValidation3 = row.getCell(PageThree_QAValidation3).getValue().toString();
                    System.out.println("QCR_PageThree_QAValidation1:" + QCR_PageThree_QAValidation1);
                    System.out.println("QCR_PageThree_QAValidation2:" + QCR_PageThree_QAValidation2);
                    System.out.println("QCR_PageThree_QAValidation3:" + QCR_PageThree_QAValidation3);
                    
                    QCR_PageThree_PreventiveAction1 = row.getCell(PageThree_PreventiveAction1).getValue().toString();
                    QCR_PageThree_PreventiveAction2 = row.getCell(PageThree_PreventiveAction2).getValue().toString();
                    QCR_PageThree_PreventiveAction3 = row.getCell(PageThree_PreventiveAction3).getValue().toString();
                    System.out.println("QCR_PageThree_PreventiveAction1:" + QCR_PageThree_PreventiveAction1);
                    System.out.println("QCR_PageThree_PreventiveAction2:" + QCR_PageThree_PreventiveAction2);
                    System.out.println("QCR_PageThree_PreventiveAction3:" + QCR_PageThree_PreventiveAction3);
                }
                ret = "Done";
            }else{
                ret = "Error:QCR PageThree Data is missing in PLM";
                System.out.println("QCR Data is missing in PLM");
            }
        } catch (Exception e) {
            ret = "Error:getQCRPageThreeData Exception";
            e.getMessage();
        }
        return ret;
    }
    private String getPRNumber(String gcrNumber){
        String prNumber = "";
        try{
            IAgileClass partSubclass = session.getAdminInstance().getAgileClass("QCR");
            IQualityChangeRequest qcr = (IQualityChangeRequest)session.getObject(partSubclass, gcrNumber);
            if(qcr != null){
                ITable table0 = qcr.getTable(ItemConstants.TABLE_RELATIONSHIPS);               
                Iterator relativeIter = table0.getTableIterator();
                while (relativeIter.hasNext()) {
                    IRow row = (IRow)relativeIter.next();
                    
                    String relativeName = row.getCell(ItemConstants.ATT_RELATIONSHIPS_NAME).getValue().toString();
                    String relativeType = row.getCell(ItemConstants.ATT_RELATIONSHIPS_TYPE).getValue().toString();
                    //String relDesc = rowRel.getCell(ItemConstants.ATT_RELATIONSHIPS_DESCRIPTION).getValue().toString();
                    System.out.println("Type:" + relativeType);//Problem Report
                    if(relativeType.equals("Problem Report")){
                        //System.out.println("Name:" + relativeName);//PR0010642
                        prNumber = relativeName;
                    }
                }                                
            }
        } catch (Exception e) {
            e.getMessage();
            return "Error:getPRNumber Exception";
        }
        return prNumber;
    }
    public String getPRPageTwoData(String prNumber){
        String ret = "";
        try{
            IAgileClass partSubclass = session.getAdminInstance().getAgileClass("Problem Report");
            IServiceRequest pr = (IServiceRequest)session.getObject(partSubclass, prNumber);
            if(pr != null){
                ITable pg2Talbe = pr.getTable(ServiceRequestConstants.TABLE_PAGETWO);
                if(pg2Talbe != null){
                    Iterator pg2Iter = pg2Talbe.getTableIterator();
                    while (pg2Iter.hasNext()) {
                        IRow pg2Pg = (IRow)pg2Iter.next();
                        PR_PageTwo_ModelName = pg2Pg.getCell(PageTwo_ModelName).getValue().toString();
                        PR_PageTwo_CustomerMaterialNumber = pg2Pg.getCell(PageTwo_CustomerMaterialNumber).getValue().toString();
                        PR_PageTwo_RMARegion = pg2Pg.getCell(PageTwo_RMARegion).getValue().toString();
                        PR_PageTwo_RMANumber = pg2Pg.getCell(PageTwo_RMANumber).getValue().toString();
                        PR_PageTwo_Customer = pg2Pg.getCell(PageTwo_Customer).getValue().toString();
                        System.out.println("PR_PageTwo_ModelName:" + PR_PageTwo_ModelName);
                        System.out.println("PR_PageTwo_CustomerMaterialNumber:" + PR_PageTwo_CustomerMaterialNumber);
                        System.out.println("PR_PageTwo_RMARegion:" + PR_PageTwo_RMARegion);
                        System.out.println("PR_PageTwo_RMANumber:" + PR_PageTwo_RMANumber);
                        System.out.println("PR_PageTwo_Customer:" + PR_PageTwo_Customer);
                    }
                }
                ret = "Done";
            }else{
                ret = "Error:PR PageTwo Data is missing in PLM";
                System.out.println("PR Data is missing in PLM");
            }
        } catch (Exception e) {
            ret = "Error:getPRPageTwoData Exception";
            e.getMessage();
        }
        return ret;
    }
    public String getPRCoverPageData(String prNumber){
        String ret = "";
        try{
            IAgileClass partSubclass = session.getAdminInstance().getAgileClass("Problem Report");
            IServiceRequest pr = (IServiceRequest)session.getObject(partSubclass, prNumber);
            if(pr != null){
                ITable covTalbe = pr.getTable(ServiceRequestConstants.TABLE_COVERPAGE);
                if(covTalbe != null){
                    Iterator covIter = covTalbe.getTableIterator();
                    while (covIter.hasNext()) {
                        IRow covPg = (IRow)covIter.next();
                        PR_CoverPage_Description = covPg.getCell(CoverPage_Description).getValue().toString();
                        System.out.println("PR_CoverPage_Description:" + PR_CoverPage_Description);
                    }
                }
                ret = "Done";
            } else{
                ret = "Error:PR Cover Page Data is missing in PLM";
                System.out.println("PR Data is missing in PLM");
            }
        } catch (Exception e) {
            ret = "Error:getPRCoverPageData Exception";
            e.getMessage();
        }
        return ret;
    }
    public String getPRPageThreeData(String prNumber){
        String ret = "";
        try{
            IAgileClass partSubclass = session.getAdminInstance().getAgileClass("Problem Report");
            IServiceRequest pr = (IServiceRequest)session.getObject(partSubclass, prNumber);
            if(pr != null){
                ITable pg3Talbe = pr.getTable(ServiceRequestConstants.TABLE_PAGETHREE);
                if(pg3Talbe != null){
                    Iterator pg3Iter = pg3Talbe.getTableIterator();
                    while (pg3Iter.hasNext()) {
                        IRow pg3Pg = (IRow)pg3Iter.next();
                        PR_PageThree_ProblemDiagnosticDetails = pg3Pg.getCell(PageThree_ProblemDiagnosticDetails).getValue().toString();
                        System.out.println("PR_PageThree_ProblemDiagnosticDetails:" + PR_PageThree_ProblemDiagnosticDetails);
                    }
                } 
                ret = "Done";
            } else{
                ret = "Error:PR PageThree Data is missing in PLM";
                System.out.println("PR Data is missing in PLM");
            }
        } catch (Exception e) {
            ret = "Error:getPRPageThreeData Exception";
            e.getMessage();
        }
        return ret;
    }
    private void setRunData(XWPFParagraph p, String data){
        int count = 0;
        List runs = p.getRuns();
        Iterator<XWPFRun> it = runs.iterator();
        while (it.hasNext()) {
            XWPFRun run = it.next();
            String temp = run.getText(0);
            if (temp != null) {
                if(count==0){
                    System.out.println("temp1:" + temp);
                    run.setText(data, 0);
                    count ++;
                }
                else{
                   System.out.println("temp2:" + temp);
                   run.setText("", 0);
                }
                
            }
        }    
    }
    /*
    private void setRunData(XWPFParagraph p, String data){
        List runs = p.getRuns();
        Iterator<XWPFRun> it = runs.iterator();
        XWPFRun run = it.next();
        String temp = run.getText(0);
        System.out.println("temp:" + temp);
        run.setText(data, 0);     
    }
    */
    private String updateMSWord(String tmpFileName, String outputFileName){
        FileOutputStream fileOut =  null;
        String response = "";
        try{
             XWPFDocument document = new XWPFDocument(new FileInputStream(tmpFileName));
            //XWPFDocument docunment = new XWPFDocument(new FileInputStream(sPath + "/" + templateFilePath));
            Iterator<XWPFTable> itTable = document.getTablesIterator();
            while (itTable.hasNext()) { 
                XWPFTable table = (XWPFTable) itTable.next();
                int count = table.getNumberOfRows(); 
                System.out.println(count);
                for (int i = 0; i < count; i++) {
                    XWPFTableRow row = table.getRow(i);
                    List<XWPFTableCell> cells = row.getTableCells();
                    for (XWPFTableCell tabCell : cells) { 
                       List<XWPFParagraph> list = tabCell.getParagraphs();
                       for (XWPFParagraph p : list) {
                           //System.out.println("p.getText():" + p.getText());
                            if (p.getText().equals("Page Two.Model Name (3rd item Number)")) { 
                              setRunData(p, PR_PageTwo_ModelName);
                            }
                            if (p.getText().equals("Page Two.Customer Material Number")) { 
                               setRunData(p, PR_PageTwo_CustomerMaterialNumber);
                            }
                            if (p.getText().equals("Page Two.RMA Region")) { 
                               setRunData(p, PR_PageTwo_RMARegion);
                            }
                            if (p.getText().equals("Page Two.RMA Number")) {                                                  
                                setRunData(p, PR_PageTwo_RMANumber);
                            }
                            if (p.getText().equals("Page Two.Customer")) {                                                  
                                setRunData(p, PR_PageTwo_Customer);
                            }
                            if (p.getText().equals("Description")) {                                                  
                                setRunData(p, PR_CoverPage_Description);
                            }
                            if (p.getText().equals("Page Three.Problem Diagnostic Details")) {                                                  
                                setRunData(p, PR_PageThree_ProblemDiagnosticDetails);
                            }
                            if (p.getText().equals("Page Two.Containmant Actions")) { 
                                setRunData(p, QCR_PageTwo_ContainmantActions);
                            }
                            if (p.getText().equals("Page Two.ICA Remark")) {
                                setRunData(p, QCR_PageTwo_ICARemark);
                            }
                            if (p.getText().equals("Page Two.Root Cause 1")) {
                               setRunData(p, QCR_PageTwo_RootCause1);
                            }
                            if (p.getText().equals("Page Two.Root Cause 2")) {
                                setRunData(p, QCR_PageTwo_RootCause2);
                            }
                            if (p.getText().equals("Page Two.Root Cause 3")) {
                               setRunData(p, QCR_PageTwo_RootCause3);
                            }
                            if (p.getText().equals("Page Three.Corrective Action 1 Effective From")) {
                                setRunData(p, QCR_PageThree_CorrectiveAction1EffectiveFrom);
                           }
                           if (p.getText().equals("Page Three.Corrective Action 2 Effective From")) {   
                                setRunData(p, QCR_PageThree_CorrectiveAction2EffectiveFrom);
                           }
                           if (p.getText().equals("Page Three.Corrective Action 3 Effective From")) {   
                                setRunData(p, QCR_PageThree_CorrectiveAction3EffectiveFrom);
                           }
                           if (p.getText().equals("Page Three.Corrective Action 1")) { 
                                setRunData(p, QCR_PageThree_CorrectiveAction1);
                           }
                           if (p.getText().equals("Page Three.Corrective Action 2")) { 
                                setRunData(p, QCR_PageThree_CorrectiveAction2);
                           }
                           if (p.getText().equals("Page Three.Corrective Action 3")) { 
                                setRunData(p, QCR_PageThree_CorrectiveAction3);
                           }
                           if (p.getText().equals("Page Three.Preventive Action 1 Effective From")) {                                                  
                                setRunData(p, QCR_PageThree_PreventiveAction1EffectiveFrom);
                           }
                           if (p.getText().equals("Page Three.QA Validation 1")) {                                                  
                                setRunData(p, QCR_PageThree_QAValidation1);
                           }
                           if (p.getText().equals("Page Three.Preventive Action 2 Effective From")) {                                                  
                                setRunData(p, QCR_PageThree_PreventiveAction2EffectiveFrom);
                           }
                           if (p.getText().equals("Page Three.QA Validation 2")) {                                                  
                                setRunData(p, QCR_PageThree_QAValidation2);
                           }
                           if (p.getText().equals("Page Three.Preventive Action 3 Effective From")) {                                                  
                                setRunData(p, QCR_PageThree_PreventiveAction3EffectiveFrom);
                           }
                           if (p.getText().equals("Page Three.QA Validation 3")) {                                                  
                                setRunData(p, QCR_PageThree_QAValidation3);
                           }
                           if (p.getText().equals("Page Three.Preventive Action 1")) {                                                  
                                setRunData(p, QCR_PageThree_PreventiveAction1);
                           }
                           if (p.getText().equals("Page Three.Preventive Action 2")) {                                                  
                                setRunData(p, QCR_PageThree_PreventiveAction2);
                           }
                           if (p.getText().equals("Page Three.Preventive Action 3")) {                                                  
                               setRunData(p, QCR_PageThree_PreventiveAction3);
                           }
                       }                        
                    }
                }
            }
            File outputFile = new File(outputFileName);
            fileOut = new FileOutputStream(outputFile);
            document.write(fileOut);
            fileOut.close();
            response = "Done";
        } catch (Exception e) {
            e.getMessage();
            response = "Error:Exception for Updating Word File";
        }
        return response;
    }
    public String Process(String gcrNumber) {
        String response = "";
        String outputFileName = "";
		String strDate = "";
        try{
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date date = new Date();
            strDate = sdf.format(date);
            
            session = connect(session);
            response = getQCRPageTwoData(gcrNumber);
            if(response.startsWith("Error")){
                System.out.println("response:" + response);
                return response;
            }
            getQCRPageThreeData(gcrNumber);
            String prNumber = getPRNumber(gcrNumber);
            if((prNumber.equals(""))||(prNumber.startsWith("Error"))){
                System.out.println("prNumber:" + prNumber);
                response = "Error:PR Number is missing";
                return response;
            }else
                System.out.println("prNumber:" + prNumber);
            
            response = getPRPageTwoData(prNumber);
            if(response.startsWith("Error")){
                System.out.println("response:" + response);
                return response;
            }
                
            getPRCoverPageData(prNumber);
            getPRPageThreeData(prNumber);
            
            String tmpFolder = "/var/www/files/Ken/JavaApp_MSWordImpl/";
            String outputFolder = "/var/www/files/";
            //String folder = "C:\\kenJava\\JavaApp_MSWordImpl\\";
            String tmpFileName = tmpFolder + "PAC8DTemplateUpdate.docx"; 
            outputFileName = outputFolder + gcrNumber + "-PAC8DCorrectiveActionReport-"+ strDate + ".docx";
            response = updateMSWord(tmpFileName, outputFileName);   
            
        } catch (Exception e) {
            e.getMessage();
            return "Error:Exception for proceeding tool";
        }finally{
            session.close();
        }        
       System.out.println("Done");
       if(response.equals("Done"))
            return gcrNumber + "-PAC8DCorrectiveActionReport-"+ strDate + ".docx";
        else
           return "Error:Exception for proceeding tool"; 
    }
}
