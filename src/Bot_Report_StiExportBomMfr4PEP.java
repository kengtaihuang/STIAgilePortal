//package Bot;
package com;
import java.io.*;
import java.util.*;
import com.agile.api.*;

public class Bot_Report_StiExportBomMfr4PEP {
	private static final String USERNAME = "duke";
	private static final String PASSWORD = "2RARitan";
	private static final String URL = "https://plmweb.raritan.com/Agile/";
	
	private static final int TitleBlock_PartNumber = 1001;
	private static final int TitleBlock_PartType = 1081;
	private static final int TitleBlock_Description = 1002;
    
	private static final int BOM_ItemNo = 1011;
	//private static final int BOM_Qty  = 1035;
	//private static final int BOM_Substitute = 12508;
	
	private static final int Manufacturer_GeneralInfo_City = 1749;
	private static final int Manufacturer_GeneralInfo_CountryArea = 1751;
	
	private static final int MfrPartTable_MfrName = 1902;
	private static final int MfrPartTable_MfrPartNumber=1946;
	
	private ArrayList<String> bomItemNos = new ArrayList<String>();
	
	public Bot_Report_StiExportBomMfr4PEP() {
		this.bomItemNos.clear();
	};
	
	public static void main(String[] args)  {
		try {
			Bot_Report_StiExportBomMfr4PEP bot = new Bot_Report_StiExportBomMfr4PEP();
			boolean ret = bot.Process(USERNAME,PASSWORD, "STV-4523K");
			System.out.println(ret);
		} catch (Exception e) {
	        e.printStackTrace();
		}
	}
	
	public boolean Process(String userName, String passWord, String stiSkuItemNo) {
		boolean ret = false;
		String csvFileContent = "\"Part Type\",\"Part Number\",\"Description\",\"Manufacturer Name\",\"Manufacturer Part Number\",\"Manufacturer.City\",\"Manufacturer.Country/Area\"\n";
		IAgileSession session = null;
		try {
			//create session
			if((userName.equals("vcombs"))||(userName.equals("jmcguire"))||(userName.equals("nicole.gill"))||(userName.equals("epicton"))){
				userName = getJBossProperty("px_etobto.agile.user");
				passWord = getJBossProperty("px_etobto.agile.password");
				session = connect(userName, passWord);
			}else
				session = connect(userName, passWord);
			
			IAgileClass partSubclass = session.getAdminInstance().getAgileClass("Parts");
			IItem stiSku = (IItem) session.getObject(partSubclass, stiSkuItemNo);
			if (stiSku==null || stiSku.isDeleted()) {
				System.out.println("Cannot Find "+stiSkuItemNo+" in Agile");
				//return "Cannot Find "+stiSkuItemNo+" in Agile";
				return false;
			}
			bomItemNos.add(stiSkuItemNo);
			IterateFindBomItemNos(stiSku);
			for(int i=0;i<bomItemNos.size();i++){
				String itemNo = bomItemNos.get(i);
				IItem item = (IItem) session.getObject(partSubclass, itemNo);
				if (item==null || item.isDeleted()) {continue;}
				csvFileContent += createCSVRows(item);
			}
			//System.out.println(msg);
			String csvlFile = "/var/www/files/StiExportBomMfr4PEP.csv";
			File newFile = new File(csvlFile);
			BufferedWriter writer = new BufferedWriter(new FileWriter(newFile));
			writer.write (csvFileContent);
			writer.close();
			ret = true;
		}
		catch (APIException e) {e.printStackTrace(); ret = false;}
		catch (Exception    e) {e.printStackTrace(); ret = false;}
		finally {session.close();}
		
		return ret;
	}
	private String createCSVRows(IItem item) throws APIException {
		String ret="";
		String partNo   = getAttributeValue(item, TitleBlock_PartNumber);
		String partType = getAttributeValue(item, TitleBlock_PartType);
		String partDesc = getAttributeValue(item, TitleBlock_Description);
		ArrayList<ArrayList<String>> mfrTableInfo = getMfrTableInfo(item);
		if (mfrTableInfo.isEmpty()) {
			ret += "\""+partType+"\",";
			ret += "\""+partNo+"\",";
			ret += "\""+partDesc+"\",";
			ret += "\""+""+"\",";
			ret += "\""+""+"\",";
			ret += "\""+""+"\",";
			ret += "\""+""+"\",";
			ret += "\n";
		}
		else {
			for(int i=0;i<mfrTableInfo.size();i++){
				ArrayList<String> mfrTableRow = mfrTableInfo.get(i);
				ret += "\""+partType+"\",";
				ret += "\""+partNo+"\",";
				ret += "\""+partDesc+"\",";
				ret += "\""+mfrTableRow.get(0)+"\",";//mfr Name
				ret += "\""+mfrTableRow.get(1)+"\",";//mfr Part Number
				ret += "\""+mfrTableRow.get(2)+"\",";//mfr.City
				ret += "\""+mfrTableRow.get(3)+"\",";//mfr.Country/Area
				ret += "\n";
			}
		}
		return ret;
	}
	private ArrayList<ArrayList<String>> getMfrTableInfo(IItem item) throws APIException {
		IAgileSession session = item.getSession();
		ArrayList<ArrayList<String>> ret = new ArrayList<ArrayList<String>>();
		ITable mfrTable = item.getTable(ItemConstants.TABLE_MANUFACTURERS);
        Iterator it = mfrTable.iterator();
        while (it.hasNext()) {
        	IRow row = (IRow)it.next();
        	String mfrName = getCellValue(row, MfrPartTable_MfrName);
        	String mfrPN = getCellValue(row, MfrPartTable_MfrPartNumber);
        	ArrayList<String> tmp = new ArrayList<String>();
        	tmp.add(mfrName);
        	tmp.add(mfrPN);
        	tmp = getMfrInfo(session, mfrName, tmp);
        	//System.out.println(tmp);
        	ret.add(tmp);
        }
		return ret;
	}
	private ArrayList<String> getMfrInfo(IAgileSession session, String mfrName, ArrayList<String> ret) throws APIException {
		HashMap params = new HashMap();
		params.put(ManufacturerConstants.ATT_GENERAL_INFO_NAME, mfrName);
		IManufacturer mfr = (IManufacturer)session.getObject(ManufacturerConstants.CLASS_MANUFACTURER, params);
		if (mfr == null) {ret.add("");ret.add("");return ret;}
		String city = getAttributeValue(mfr,Manufacturer_GeneralInfo_City);
		String countryArea = getAttributeValue(mfr,Manufacturer_GeneralInfo_CountryArea);
		ret.add(city);
		ret.add(countryArea);
		return ret;
	}
	private void IterateFindBomItemNos(IItem item) throws APIException {
		Iterator bom = item.getTable(ItemConstants.TABLE_BOM).iterator();
        while (bom.hasNext()) {
            IRow row = (IRow)bom.next();
            String bomItemNo = row.getCell(BOM_ItemNo).toString();
            if (!bomItemNos.contains(bomItemNo)) bomItemNos.add(bomItemNo);
            IterateFindBomItemNos((IItem)row.getReferent());
        }
	}
	private String getCellValue(IRow row, int attributeId) throws APIException {
		String ret = "";
		if (row.getCell(attributeId).getValue()!=null) {
			ret = row.getCell(attributeId).getValue().toString();
			if (ret.contains("\"")) ret = ret.replaceAll("\"", "\"\"");//avoid wrong CSV file column.
		}
		return ret;
	}
	private String getAttributeValue(IManufacturer mfr, int attributeId) throws APIException {
		String ret = "";
		if (mfr.getCell(attributeId).getValue()!=null) {
			ret = mfr.getCell(attributeId).getValue().toString();
			if (ret.contains("\"")) ret = ret.replaceAll("\"", "\"\"");//avoid wrong CSV file column.
		}
		return ret;
	}
	private String getAttributeValue(IItem item, int attributeId) throws APIException {
		String ret = "";
		if (item.getCell(attributeId).getValue()!=null) {
			ret = item.getCell(attributeId).getValue().toString();
			if (ret.contains("\"")) ret = ret.replaceAll("\"", "\"\"");//avoid wrong CSV file column.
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
