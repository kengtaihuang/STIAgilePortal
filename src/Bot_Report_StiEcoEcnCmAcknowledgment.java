//package Bot;
package com;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.*;
import java.io.*;

import com.agile.api.*;


public class Bot_Report_StiEcoEcnCmAcknowledgment {
	private static final String USERNAME = "duke";
	private static final String PASSWORD = "2RARitan";
	private static final String URL = "https://plmweb.raritan.com/Agile/";
	private static final int OffsetDays = -30;
	//private static String[] MAIL_TO = {"Duke.Wu@raritan.com"};//"amorita.revels-law@servertech.com"
	//ECO
	private static final int CoverPage_DateReleased = 1051;
	//ECO WorkFlow
	//private static final int Signoff_StatusCode = 3934;
	//private static final int Signoff_WorkflowStatus = 3878;
	private static final int Signoff_Reviewer = 1110;
	private static final int Signoff_Action = 1111;
	private static final int Signoff_User = 3874;
	private static final int Signoff_LocalClientTime = 1113;
	private static final int Signoff_Comments = 1114;
	private static final int Signoff_Duration = 2000009132;
	
	public Bot_Report_StiEcoEcnCmAcknowledgment() {};
	
	public static void main(String[] args)  {
		Bot_Report_StiEcoEcnCmAcknowledgment bot = new Bot_Report_StiEcoEcnCmAcknowledgment();
		try {
			//today and previous offset day
			TimeZone.setDefault(TimeZone.getTimeZone("Asia/Taipei"));
			SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
			Calendar cal = Calendar.getInstance();
			//String timeOfToday = sdf.format(cal.getTime());
			cal.add(Calendar.DAY_OF_MONTH, OffsetDays);
			String timeOfPreviousOffsetDays = sdf.format(cal.getTime());
			
			//
			boolean isFileCreated = bot.Process(USERNAME,PASSWORD, timeOfPreviousOffsetDays);//"MM/dd/yyyy"
			//TODO: download file or show error message
		} catch (Exception e) {
	        e.printStackTrace();
		}
	}
	
	public boolean Process(String userName, String passWord, String timeOfPreviousOffsetDays) {
		boolean isFileCreated = false;
		String ret = "\"Number\",\"Date Released\",\"Reviewer\",\"Signoff User\",\"Local Client Time\",\"Signoff Comments\",\"Signoff Duration\"\n";
		IAgileSession session = null;
		try {
			//create session
			if(userName.equals("alaw")){
				userName = getJBossProperty("px_etobto.agile.user");
				passWord = getJBossProperty("px_etobto.agile.password");
				session = connect(userName, passWord);
			}else
				session = connect(userName, passWord);
			ArrayList<IChange> changes = getNewReleasedStiEcoEcn(session, timeOfPreviousOffsetDays);
			System.out.println("Total STI ECO/ECN = "+changes.size()+" after "+timeOfPreviousOffsetDays);
			for (int i=0;i<changes.size();i++){
				IChange change = changes.get(i);
				ret += getAcknowledgmentInfo(change);
			}
			//System.out.println(msg);
			String csvlFile = "/var/www/files/EcoEcnCmAcknowledgment.csv";
			File newFile = new File(csvlFile);
			BufferedWriter writer = new BufferedWriter(new FileWriter(newFile));
			writer.write (ret);
			writer.close();
			isFileCreated = true;
		}
		catch (APIException e) {e.printStackTrace();}
		catch (Exception    e) {e.printStackTrace();}
		finally {session.close();}
		
		return isFileCreated;
	}
	private String getAcknowledgmentInfo(IChange change) throws APIException {
		String ret = "";
		String changeName = change.getName();
		String changeReleasedDate = change.getCell(CoverPage_DateReleased).getValue().toString();
		ITable workflowTable = change.getTable(ChangeConstants.TABLE_WORKFLOW);
		Iterator it = workflowTable.iterator();
	    while (it.hasNext()) {
	    	IRow row = (IRow)it.next();
	    	String action = row.getCell(Signoff_Action).getValue().toString();
	    	//filter workflow action
	    	if (!action.equals("Acknowledged")&&!action.equals("Awaiting Acknowledgement")) continue;
	    	//get workflow information
	    	String signoffReviewer = getCellValue(row, Signoff_Reviewer);
	    	String signoffUser = getCellValue(row, Signoff_User);
	    	String signoffLocalClientTime = getCellValue(row, Signoff_LocalClientTime);
	    	String signoffComments = getCellValue(row, Signoff_Comments).trim();
	    	String signoffDuration = getCellValue(row, Signoff_Duration);
	    	//create file cow content
	    	ret += "\""+changeName+"\",";
	    	ret += "\""+changeReleasedDate+"\",";
	    	ret += "\""+signoffReviewer+"\",";
	    	ret += "\""+signoffUser+"\",";
	    	ret += "\""+signoffLocalClientTime+"\",";
	    	ret += "\""+signoffComments+"\",";
	    	ret += "\""+signoffDuration+"\",";
	    	//ret += "\""++"\",";
	    	ret += "\n";
	    }
	    return ret;
	}
	private String getCellValue(IRow row, int attributeId) throws APIException {
		String ret = "";
		if (row.getCell(attributeId).getValue()!=null) {
			ret = row.getCell(attributeId).getValue().toString();
			if (ret.contains("\"")) ret = ret.replaceAll("\"", "\"\"");//avoid wrong CSV file column.
		}
		return ret;
	}
	private ArrayList<IChange> getNewReleasedStiEcoEcn(IAgileSession session, String previousDate) throws APIException {
		ArrayList<IChange> ret = new ArrayList<IChange>();
		System.out.println("--- get released changes greater than "+previousDate+" ---");
		IFolder folder = (IFolder)session.getObject(IFolder.OBJECT_TYPE,"/Global Searches/PLM Tools Searches");
		IQuery changeQuery = (IQuery)folder.getChild("stiEcoEcnCmAcknowledgment");
		ITable results = changeQuery.execute(new Object[] {previousDate});
	    Iterator it = results.iterator();
	    while (it.hasNext()) {
	    	IRow row = (IRow)it.next();
	    	ret.add((IChange)row.getReferent());
	    }
	    return ret;
	}
	
	private IAgileSession connect(String U, String P)throws APIException {
		System.setProperty("disable.agile.sessionID.generation","true"); // for ldap issue
		System.setProperty("java.protocol.handler.pkgs","com.sun.net.ssl.internal.www.protocol");
		System.setProperty("ssl.SocketFactory.provider","com.sun.net.ssl.internal.SSLSocketFactoryImpl");
		System.setProperty("UseSunHttpHandler", "true");
		HashMap params = new HashMap();
		params.put(AgileSessionFactory.USERNAME, U);
		params.put(AgileSessionFactory.PASSWORD, P);
		IAgileSession s = AgileSessionFactory.getInstance(URL).createSession(params);
		return s;
	}
	private String getJBossProperty(String str){
         String resp = "";
         try{
			BufferedReader reader = new BufferedReader(new FileReader("/home/rapit/wildfly-10/WILDFLYPROPERTY.txt")); 
            //BufferedReader reader = new BufferedReader(new FileReader("/var/www/files/WILDFLYPROPERTY.txt"));            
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
}
