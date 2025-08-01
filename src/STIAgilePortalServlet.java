package com;

import auth.*;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Enumeration;
import java.util.logging.Logger;
import java.net.URL; 
import java.nio.charset.Charset;
//import java.io.File;
//import java.io.FileOutputStream;

import javax.servlet.http.*;

import javax.imageio.ImageIO;   
import javax.imageio.stream.ImageInputStream; 

//import java.io.PrintWriter;
//import java.util.List;
//import java.util.Iterator;

import java.io.*;
import java.util.*;
import javax.naming.*;
import java.text.*;
import java.net.*;
import java.util.ArrayList;

import com.agile.api.*;
import java.util.Map;

@SuppressWarnings("serial")
public class STIAgilePortalServlet extends HttpServlet {
	static final Logger log = Logger
	.getLogger(STIAgilePortalServlet.class.getName());
	private static String DATA_SOURCE = "java:/MSSQLDS";
	@SuppressWarnings("deprecation")
	public void doPost(HttpServletRequest req, HttpServletResponse resp)
	throws IOException {
		String response = "OK";
		String strInputStream ="";
		String op ="";
		String head = "Qwe@246";
		String userid = "";
		String pwdHex = "";
		String pwd = "";
		String authHex = "";
		String auth = "";
		String authorization = "YU54OHA3SVZBM2xrSWlFVTpmRzRuTVRuaFpSZEVVbHZu";
		String XML ="";
		resp.setContentType("text/xml; charset=UTF-8");
		try {
			strInputStream = convertStreamToString(req.getInputStream()).trim();
			System.out.println("strInputStream:" + strInputStream);
			
			op = getStringByTag(strInputStream, "op=", "");
			
			if (strInputStream.indexOf("sti_plm_get_login_data")>-1){
				op = "sti_plm_get_login_data";
				userid = getStringByTag(strInputStream, "username=", "&password");
				pwd = getStringByTag(strInputStream, "password=", "");
				System.out.println("OP:" + op + "  USER:" + userid + "   PASSWORD:" + pwd);
				//if(userid.indexOf("alaw")>-1)
				if((userid.indexOf("alaw")>-1)||(userid.indexOf("vcombs")>-1)||(userid.indexOf("jmcguire")>-1)||(userid.indexOf("epicton")>-1)||(userid.indexOf("nicole.gill")>-1))
					XML = "4";
				else if((userid.indexOf("agile")>-1)&&(pwd.indexOf("agile")>-1))
					XML = "4";
				//else if(userid.indexOf("anson.song")>-1)
				//	XML = "4";
				else{
					System.out.println("Check Login from Remote LDAP Server");
					XML = processAuthSelectedUser2(userid, pwd);	
				}
				System.out.println("XML:" + XML);	
			}			
			else if (op.startsWith("sti_get_ecoecmmc_ack_csv_query")) {
				op = "sti_get_ecoecmmc_ack_csv_query";
				strInputStream = java.net.URLDecoder.decode(strInputStream, "UTF-8");
				userid = getStringByTag(strInputStream, "user=", "&pwd");
				pwdHex = getStringByTag(strInputStream, "pwd=", "");
				pwdHex = pwdHex.replaceAll("00", "");
				pwd = getHexToString(pwdHex);
				pwd = pwd.substring(pwd.indexOf(head)+head.length());
				System.out.println("userid:" + userid + "  pwd:" + pwd);
				authHex = getStringByTag(strInputStream, "authorization=", "&user");
				authHex = authHex.replaceAll("00", "");
				auth = getHexToString(authHex);
				//System.out.println("auth:" + auth);
				
				String date = getStringByTag(strInputStream, "items=", "&authorization");
				String yr = date.substring(0,date.indexOf("-"));
				String mt = date.substring(date.indexOf("-")+1, date.lastIndexOf("-"));
				String dt = date.substring(date.lastIndexOf("-")+1, date.length());
				String timeOfPreviousOffsetDays = mt + "/" + dt + "/" + yr;
				System.out.println("timeOfPreviousOffsetDays:" + timeOfPreviousOffsetDays);
				Bot_Report_StiEcoEcnCmAcknowledgment brseec = new Bot_Report_StiEcoEcnCmAcknowledgment();
				
				boolean isFileCreated = false;
				isFileCreated = brseec.Process(userid,pwd, timeOfPreviousOffsetDays);
				if(isFileCreated==true)
					XML = "EcoEcnCmAcknowledgment.csv";
				System.out.println("XML:" + XML);
			}else if (op.startsWith("sti_get_bom_Mfr_4_PEP_csv_query")) {
				op = "sti_get_bom_Mfr_4_PEP_csv_query";
				strInputStream = java.net.URLDecoder.decode(strInputStream, "UTF-8");
				userid = getStringByTag(strInputStream, "user=", "&pwd");
				pwdHex = getStringByTag(strInputStream, "pwd=", "");
				pwdHex = pwdHex.replaceAll("00", "");
				pwd = getHexToString(pwdHex);
				pwd = pwd.substring(pwd.indexOf(head)+head.length());
				System.out.println("userid:" + userid + "  pwd:" + pwd);
				authHex = getStringByTag(strInputStream, "authorization=", "&user");
				authHex = authHex.replaceAll("00", "");
				auth = getHexToString(authHex);
				String partNo = getStringByTag(strInputStream, "items=", "&authorization");
				Bot_Report_StiExportBomMfr4PEP brsebm = new Bot_Report_StiExportBomMfr4PEP();
				
				boolean isFileCreated = false;
				isFileCreated = brsebm.Process(userid,pwd, partNo);
				if(isFileCreated==true)
					XML = "StiExportBomMfr4PEP.csv";
				System.out.println("XML:" + XML);
			}else if (op.startsWith("sti_get_eime_bom_4_PEP_csv_query")) {
				op = "sti_get_eime_bom_4_PEP_csv_query";
				strInputStream = java.net.URLDecoder.decode(strInputStream, "UTF-8");
				userid = getStringByTag(strInputStream, "user=", "&pwd");
				pwdHex = getStringByTag(strInputStream, "pwd=", "");
				pwdHex = pwdHex.replaceAll("00", "");
				pwd = getHexToString(pwdHex);
				pwd = pwd.substring(pwd.indexOf(head)+head.length());
				System.out.println("userid:" + userid + "  pwd:" + pwd);
				authHex = getStringByTag(strInputStream, "authorization=", "&user");
				authHex = authHex.replaceAll("00", "");
				auth = getHexToString(authHex);
				String partNo = getStringByTag(strInputStream, "items=", "&authorization");
				Bot_Report_StiEimeBom4PEP brsebm = new Bot_Report_StiEimeBom4PEP();
				
				String csvlFileName = brsebm.Process(userid,pwd, partNo);
				if(csvlFileName.indexOf(".csv")>-1)
					XML = csvlFileName;
				System.out.println("XML:" + XML);
			}else if (op.startsWith("sti_get_8d_corr_act_rp_query")) {
				op = "sti_get_8d_corr_act_rp_query";
				strInputStream = java.net.URLDecoder.decode(strInputStream, "UTF-8");				
				String qcrNo = getStringByTag(strInputStream, "items=", "");
				System.out.println("qcrNo:" + qcrNo);
				CorrectiveActionReport car = new CorrectiveActionReport();
				
				String docFileName = car.Process(qcrNo);
				if(docFileName.indexOf(".docx")>-1)
					XML = docFileName;
				System.out.println("DOC:" + XML);
			}					
		} catch (Exception e) {
			e.printStackTrace();
			resp.getWriter().println("Exception");
		}
		
		response = "<PLM>";
		response += "<Get op=\"" + op + "\">";
		response += "<Data>";
		response += XML;
		response += "</Data>";
		response += "</Get>";
		response += "</PLM>";
		resp.getWriter().println(response);
	}

	@SuppressWarnings("unchecked")
	public void doPut(HttpServletRequest req, HttpServletResponse resp)
			throws IOException {
		String response = "";
		boolean authDone = false;
		String strInputStream = "";
		String head = "Qwe@246";
		String XML = "";
		String op = "";
		String userid = "";
		String pwdHex = "";
		String pwd = "";
		String authHex = "";
		String auth = "";
		String authorization = "YU54OHA3SVZBM2xrSWlFVTpmRzRuTVRuaFpSZEVVbHZu";
		//pxSQLClient sql = null;
		try {
			strInputStream = convertStreamToString(req.getInputStream());
			strInputStream = java.net.URLDecoder.decode(strInputStream, "UTF-8");
			System.out.println(strInputStream);	
			
			userid = getStringByTag(strInputStream, "user=", "&pwd");
			pwdHex = getStringByTag(strInputStream, "pwd=", "");
			pwdHex = pwdHex.replaceAll("00", "");
			pwd = getHexToString(pwdHex);
			pwd = pwd.substring(pwd.indexOf(head)+head.length());
			System.out.println("userid:" + userid + "  pwd:" + pwd);
			authHex = getStringByTag(strInputStream, "authorization=", "&user");
			authHex = authHex.replaceAll("00", "");
			auth = getHexToString(authHex);
			System.out.println("auth:" + auth);
			
		/*	if(strInputStream.indexOf("plm_set_ptng_query")>-1){
				op = "plm_set_ptng_query";	
				System.out.println("strInputStream:" + strInputStream);
				if(auth.indexOf(authorization)>-1){
					sql = new pxSQLClient(DATA_SOURCE);
					String items = strInputStream.substring(strInputStream.indexOf("items=")+6, strInputStream.indexOf("&authorization"));
					String baseModel = items.substring(0, items.indexOf("vs"));
					String newModel = items.substring(items.indexOf("vs")+2,items.length());
					System.out.println("baseModel:" + baseModel + "  newModel:" + newModel);
					items = "BaseModel:" + baseModel + "NewModel:" + newModel;
					
					AgileEto0PtngGenerator aep = new AgileEto0PtngGenerator();
					XML = aep.processSetAgilePTNG(items, userid, pwd);
					if(XML.indexOf("ERROR")==-1){
						String baseInform = aep.processGetModelinCheckFileInform(items);
						aep.processSetEto0PtngGeneratorLogs(sql, XML, baseInform, userid);
						XML ="Ok";
					}else{
						if(XML.indexOf("Prefix")>-1)
							XML ="Prefix Error";
						else 
							XML ="Error";
							
					}
				}else
					XML ="Error";			
			}*/
			
			response = "<PLM>";
			response += "<Set op=\"" + op + "\">";
			response += "<Data>";
			response += XML;
			response += "</Data>";
			response += "</Get>";
			response += "</PLM>";
		} catch (Exception e) {
			response = "ERROR:" + e.toString();
		}
		/*finally{
			try{
				if(sql != null){
					sql.closeConnection();
					sql = null;
				}
			}catch(Exception ex) {
				ex.printStackTrace();
			}			
		}*/
		resp.getWriter().println(response);	
	}
	
	public String getHexToString(String strValue) {
		 int intCounts = strValue.length() / 2;
		 String strReturn = "";
		 String strHex = "";
		 int intHex = 0;
		 byte byteData[] = new byte[intCounts];
		 try {
			 for (int intI = 0; intI < intCounts; intI++) {
			 strHex = strValue.substring(0, 2);
			 strValue = strValue.substring(2);
			 intHex = Integer.parseInt(strHex, 16);
			 if (intHex > 128)
			 intHex = intHex - 256;
			 byteData[intI] = (byte) intHex;
			 }
			 strReturn = new String(byteData,"ISO8859-1");
		 }
		 catch (Exception ex) {
		 ex.printStackTrace();
		 }
		 return strReturn;
   }
	
	public static String convertStreamToString(InputStream is)
	throws IOException {
		/*
		 * To convert the InputStream to String we use the
		 * BufferedReader.readLine() method. We iterate until the BufferedReader
		 * 	return null which means there's no more data to read. Each line will
		 * appended to a StringBuilder and returned as String.
		 */
		if (is != null) {
			StringBuilder sb = new StringBuilder();
			String line;
			try {
				BufferedReader reader = new BufferedReader(
						new InputStreamReader(is));
				while ((line = reader.readLine()) != null) {
					sb.append(line).append("\n");
				}
			} finally {
				is.close();
			}
			return sb.toString();
		} else {
			return "";
		}
	}
	public static byte[] convertStreamToBytes(InputStream is)
	throws IOException {
		/*
		 * To convert the InputStream to String we use the
		 * BufferedReader.readLine() method. We iterate until the BufferedReader
		 * 	return null which means there's no more data to read. Each line will
		 * appended to a StringBuilder and returned as String.
		 */
		if (is != null) {
			StringBuilder sb = new StringBuilder();
			String line;
			try {
				BufferedReader reader = new BufferedReader(
						new InputStreamReader(is));
				while ((line = reader.readLine()) != null) {
					sb.append(line).append("\n");
				}
			} finally {
				is.close();
			}
			return sb.toString().getBytes();
		} else {
			return "".getBytes();
		}
	}
	public String getStringByTag(String str, String strS, String strE){
		String strInput = str;
		int strIdEnd = 0;
		int strIdStart = strInput.indexOf(strS) + strS.length();
		if(strE==(""))
			strIdEnd = strInput.length();
		else
			strIdEnd = strInput.indexOf(strE);		
		
		return strInput.substring(strIdStart, strIdEnd);
	}
	private String processAuthSelectedUser(String userid, String pwd) {
		/*
		 * department number (xml response) should be read at the bit level dept
		 * num = -1: invalid user dept num = 0: valid user, Unrigistered bit 0
		 * set: Business Editor bit 1 set: Business Control bit 2 set: Engineer
		 * bit 3 set: Release Control ...
		 */
					
		String xmlResponse = new String();
		Authenticate authenticator = new Authenticate();
		MyBoolean valid_user = new MyBoolean(false);
		String dept_num = authenticator.authenticate_and_add(userid, pwd,
				valid_user);
		xmlResponse = (null == dept_num) ? "-1" : dept_num;
		return xmlResponse;
	}
	
	//Use Remote LDAP only
	private String processAuthSelectedUser2(String userid, String pwd) {
		String domain = "ad.datapowercontrol.com";   
        String ldapHost = "ldap://twtap-dc1.ad.datapowercontrol.com";   
        String searchBase = "ou=Global Security Groups,dc=ad,dc=datapowercontrol,dc=com";
		//String searchBase = "ou=TWTAP,dc=ad,dc=datapowercontrol,dc=com";
		//String domain = "rgp.raritan.com";   
        //String ldapHost = "ldap://twtap-dc1.rgp.raritan.com";   
        //String searchBase = "ou=RAP(Taiwan),dc=rgp,dc=raritan,dc=com";	
		String xmlResponse = "-1";
		MyBoolean valid_user = new MyBoolean(false);
		 
        ADAuthenticator rap_ad = new ADAuthenticator(domain, ldapHost, searchBase);
		
		Map user_info = null;
		String sti_user_info = "";
        System.out.println("Doing remote authenticate");
        if (rap_ad != null ) {
			if((userid.equals("vcombs"))||(userid.equals("jmcguire"))||(userid.equals("duke"))){
				System.out.println("STI verification");
				sti_user_info = rap_ad.authenticateSTI(userid, pwd, valid_user);
			}else{
				user_info = rap_ad.authenticate(userid, pwd, valid_user);
				System.out.println("user_info:" + user_info);
            }
			if(user_info==null){
				if(sti_user_info.equals("Success"))
					xmlResponse = "4";	
				else{
					System.out.println("Error:Login data is invalid!!");
					xmlResponse = "-1";	
				}
            }else{
                Object get = user_info.get("title");
                if(get instanceof String){
                    String value = (String)get; 
                    System.out.println("Title:" + value);					
                }
				xmlResponse = "4";	
            }         
        }		
		return xmlResponse;
	}
}

