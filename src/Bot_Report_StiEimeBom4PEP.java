//package Bot;
package com;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import com.agile.api.*;

//import WikiBot.TestWiki;

public class Bot_Report_StiEimeBom4PEP {
	private static final String USERNAME = "duke";
	private static final String PASSWORD = "2RARitan";
	private static final String URL = "https://plmweb.raritan.com/Agile/";
	
	private static final int TitleBlock_PartNumber = 1001;
	private static final int TitleBlock_PartType = 1081;
	private static final int TitleBlock_Description = 1002;
	private static final int PageTwo_UM = 2020;
	private static final int PageTwo_ProductionLine = 1278;
    
	private static final int BOM_ItemNo = 1011;
	private static final int BOM_ItemType  = 3582;
	private static final int BOM_Qty  = 1035;
	private static final int BOM_Substitute = 12508;
	
	private static final int Manufacturer_GeneralInfo_City = 1749;
	private static final int Manufacturer_GeneralInfo_CountryArea = 1751;
	
	private static final int MfrPartTable_MfrName = 1902;
	private static final int MfrPartTable_MfrPartNumber=1946;
	
	private static final int Capacitor_PageThree_PackageCaseSize = 1580;
	private static final int Resistor_PageThree_PackageCaseSize = 1580;
	
	private ArrayList<String> bomItemNos = new ArrayList<String>();
	private ArrayList<String> rank2ItemNos = new ArrayList<String>();
	private double totalQty = 0;
	private boolean skipSubstitute = true;
	private String wikiPageName = "";
	private String wikiContent = "";
	
	public Bot_Report_StiEimeBom4PEP() {
		this.bomItemNos.clear();
		this.rank2ItemNos.clear();
		this.totalQty = 0;
		this.wikiContent = "";
		this.wikiPageName = "";
	};
	
	public static void main(String[] args)  {
		try {
			Bot_Report_StiEimeBom4PEP bot = new Bot_Report_StiEimeBom4PEP();
			SimpleDateFormat sdf = new SimpleDateFormat("yyy-MM-dd HH:mm:ss");
			Calendar cal = Calendar.getInstance();
			String startTime = sdf.format(cal.getTime());
			System.out.println("---- START ----");
			System.out.println(startTime);
			//String ret = bot.Process(USERNAME,PASSWORD, "C3WG36RL-YQJE2MT2/Z5");
			String ret = bot.Process(USERNAME,PASSWORD, "STV-4523K");
			//String ret = bot.Process(USERNAME,PASSWORD, "PX3-4464V");
			//String ret = bot.Process(USERNAME,PASSWORD, "PX3-1493V");
			//String ret = bot.Process(USERNAME,PASSWORD, "DSX2-48");
			//String ret = bot.Process(USERNAME,PASSWORD, "DKX2-864");
			//String ret = bot.Process(USERNAME,PASSWORD, "PX4-531A-E7");
			//System.out.println(ret);
			String endTime = sdf.format(Calendar.getInstance().getTime());
        	System.out.println(endTime);
		} catch (Exception e) {
	        e.printStackTrace();
		}
	}
	public String Process(String userName, String passWord, String modelName) {
		String ret = "";
		String csvFileContent = "\"BOM Rank\",\"Part Number\",\"Qty\",\"UM\",\"Part Type\",\"HasBOM\",\"Description\",\"Manufacturer Name\",\"Manufacturer Part Number\",\"Manufacturer.City\",\"Manufacturer.Country/Area\"\n";
		IAgileSession session = null;
		try {
			//create session
			if((userName.equals("vcombs"))||(userName.equals("jmcguire"))||(userName.equals("nicole.gill"))||(userName.equals("epicton"))){
				userName = getJBossProperty("px_etobto.agile.user");
				passWord = getJBossProperty("px_etobto.agile.password");
				session = connect(userName, passWord);
			}else
				session = connect(userName, passWord);
			
			IItem topLevelItem = null;
			IFolder folder = (IFolder)session.getObject(IFolder.OBJECT_TYPE,"/Global Searches/PLM Tools Searches");
			IQuery p23rdItemNoQuery = (IQuery)folder.getChild("getPartsBy3rdItemNo");
			ITable parts = p23rdItemNoQuery.execute(new Object[] {modelName});
			if (parts.size()==1) { 
				Iterator it = parts.iterator();
				while (it.hasNext()) {
					IRow row = (IRow)it.next();
					topLevelItem = (IItem)row.getReferent();
				}
			}
			IAgileClass partSubclass = session.getAdminInstance().getAgileClass("Parts");
			//if (topLevelItem==null) {
			//	topLevelItem = (IItem) session.getObject(partSubclass, modelName);
			//}
			if (topLevelItem==null || topLevelItem.isDeleted()) {
				System.out.println("Cannot Find "+modelName+" in Agile");
				return "Cannot Find "+modelName+" in Agile";
			}
			String topLevelItemNo = topLevelItem.getName();
			String topLevelItemType = topLevelItem.getCell(TitleBlock_PartType).getValue().toString();
			String mfrLocation = "";
			if (getAttributeValue(topLevelItem, PageTwo_ProductionLine).equals("STI")) mfrLocation = "Mexico";
			System.out.println(modelName+" -> "+topLevelItemNo+" -> "+topLevelItemType+" -> "+mfrLocation);
			
			bomItemNos.clear();
			wikiContent = "";
			wikiPageName = "EIME BOM/"+modelName;
			ArrayList<String> rank2PartTypes = new ArrayList<String>();
			rank2PartTypes.add("PCB Assembly");
			rank2PartTypes.add("STI PCA");
			rank2PartTypes.add("Case Metal");
			IterateFindBomItemNos(topLevelItem, rank2PartTypes);
			
			Collections.sort(bomItemNos);
			bomItemNos.add(0,topLevelItemNo);//add in 1st row
			//System.out.println(bomItemNos);
			
			//rank 1
			for(int i=0;i<bomItemNos.size();i++){
				String itemNo = bomItemNos.get(i);
				IItem item = (IItem) session.getObject(partSubclass, itemNo);
				if (item==null || item.isDeleted()) {continue;}
				String itemType = item.getCell(TitleBlock_PartType).getValue().toString();
				//filter by part type
				if (isSkipPartType(itemType)) continue;
				//filter by part type that has rank2
				if (rank2PartTypes.contains(itemType)) {
					rank2ItemNos.add(itemNo);
					continue;
				}
				totalQty = 0.0;
	        	IterateCalculateBomQty(topLevelItem, itemNo, 1.0);
	        	if (totalQty == 0.0) continue;
	        	//rank 1 has bom -> continue;
	        	ITable bomTable = item.getTable(ItemConstants.TABLE_BOM);
	    		if (!bomTable.isEmpty()) continue;
				csvFileContent += createCSVRows(item,totalQty,"1");
			}
			csvFileContent += ",,,,,,,,,\n";
			csvFileContent += ",,,,,,,,,\n";
			/*
			//rank 2 - show all bom items
			for(int p=0;p<rank2ItemNos.size();p++){
				String pcbaItemNo = rank2ItemNos.get(p);
				IItem pcbaItem = (IItem) session.getObject(partSubclass, pcbaItemNo);
				bomItemNos.clear();
				IterateFindBomItemNos(pcbaItem);
				Collections.sort(bomItemNos);
				bomItemNos.add(0,pcbaItemNo);//add in 1st row
				
				for(int i=0;i<bomItemNos.size();i++){
					String itemNo = bomItemNos.get(i);
					IItem item = (IItem) session.getObject(partSubclass, itemNo);
					if (item==null || item.isDeleted()) {continue;}
					String itemType = item.getCell(TitleBlock_PartType).getValue().toString();
					if (isSkipPartType(itemType)) continue;
					totalQty = 0.0;
					if (i==0) {
						IterateCalculateBomQty(topLevelItem, itemNo, 1.0);
			        	if (totalQty == 0.0) continue;
						csvFileContent += createCSVRows(item,totalQty,"1");
					}
					else {
						IterateCalculateBomQty(pcbaItem, itemNo, 1.0);
						if (totalQty == 0.0) continue;
						//rank 2 has bom -> continue;
						ITable bomTable = item.getTable(ItemConstants.TABLE_BOM);
			    		if (!bomTable.isEmpty()) continue;
						csvFileContent += createCSVRows(item,totalQty,"2");
					}
				}
				csvFileContent += ",,,,,,,,,\n";
			}*/
			//rank 2 - Resistor and Capacitor
			for(int p=0;p<rank2ItemNos.size();p++){
				String pcbaItemNo = rank2ItemNos.get(p);
				IItem pcbaItem = (IItem) session.getObject(partSubclass, pcbaItemNo);
				bomItemNos.clear();
				IterateFindBomItemNos(pcbaItem);
				Collections.sort(bomItemNos);
				bomItemNos.add(0,pcbaItemNo);//add in 1st row
				ArrayList<String> c0201 = new ArrayList<String>();
				ArrayList<String> c0402 = new ArrayList<String>();
				ArrayList<String> c0603 = new ArrayList<String>();
				ArrayList<String> c0805 = new ArrayList<String>();
				ArrayList<String> c1206 = new ArrayList<String>();
				ArrayList<String> c1210 = new ArrayList<String>();
				ArrayList<String> c1808 = new ArrayList<String>();
				ArrayList<String> c1812 = new ArrayList<String>();
				ArrayList<String> c2220 = new ArrayList<String>();
				
				ArrayList<String> r0201 = new ArrayList<String>();
				ArrayList<String> r0402 = new ArrayList<String>();
				ArrayList<String> r0603 = new ArrayList<String>();
				ArrayList<String> r0805 = new ArrayList<String>();
				ArrayList<String> r1206 = new ArrayList<String>();
				ArrayList<String> r1210 = new ArrayList<String>();
				ArrayList<String> r1218	= new ArrayList<String>();
				ArrayList<String> r2010 = new ArrayList<String>();
				ArrayList<String> r2512 = new ArrayList<String>();
				
				for(int i=0;i<bomItemNos.size();i++){
					String itemNo = bomItemNos.get(i);
					IItem item = (IItem) session.getObject(partSubclass, itemNo);
					if (item==null || item.isDeleted()) {continue;}
					String itemType = item.getCell(TitleBlock_PartType).getValue().toString();
					if (isSkipPartType(itemType)) continue;
					if (itemType.equals("Resistor")) {
						String packageSize = getAttributeValue(item, Resistor_PageThree_PackageCaseSize).trim();
						if (packageSize.equals("0201")) {r0201.add(itemNo);continue;}
						if (packageSize.equals("0402")) {r0402.add(itemNo);continue;}
						if (packageSize.equals("0603")) {r0603.add(itemNo);continue;}
						if (packageSize.equals("0805")) {r0805.add(itemNo);continue;}
						if (packageSize.equals("1206")) {r1206.add(itemNo);continue;}
						if (packageSize.equals("1210")) {r1210.add(itemNo);continue;}
						if (packageSize.equals("1218")) {r1218.add(itemNo);continue;}
						if (packageSize.equals("2010")) {r2010.add(itemNo);continue;}
						if (packageSize.equals("2512")) {r2512.add(itemNo);continue;}
					}
					else if (itemType.equals("Capacitor")){
						String packageSize = getAttributeValue(item, Capacitor_PageThree_PackageCaseSize).trim();
						if (packageSize.equals("0201")) {c0201.add(itemNo);continue;}
						if (packageSize.equals("0402")) {c0402.add(itemNo);continue;}
						if (packageSize.equals("0603")) {c0603.add(itemNo);continue;}
						if (packageSize.equals("0805")) {c0805.add(itemNo);continue;}
						if (packageSize.equals("1206")) {c1206.add(itemNo);continue;}
						if (packageSize.equals("1210")) {c1210.add(itemNo);continue;}
						if (packageSize.equals("1808")) {c1808.add(itemNo);continue;}
						if (packageSize.equals("1812")) {c1812.add(itemNo);continue;}
						if (packageSize.equals("2220")) {c2220.add(itemNo);continue;}
					}
					totalQty = 0.0;
					if (i==0) {
						IterateCalculateBomQty(topLevelItem, itemNo, 1.0);
			        	if (totalQty == 0.0) continue;
						csvFileContent += createCSVRows(item,totalQty,"1");
					}
					else {
						IterateCalculateBomQty(pcbaItem, itemNo, 1.0);
						if (totalQty == 0.0) continue;
						//rank 2 has bom -> continue;
						ITable bomTable = item.getTable(ItemConstants.TABLE_BOM);
			    		if (!bomTable.isEmpty()) continue;
						csvFileContent += createCSVRows(item,totalQty,"2");
					}
				}
				//calculate total Resistor and Capacitor
				csvFileContent += calculateTotalCnt(r0201,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(r0402,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(r0603,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(r0805,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(r1206,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(r1210,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(r1218,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(r2010,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(r2512,session,partSubclass,pcbaItem);
				
				csvFileContent += calculateTotalCnt(c0201,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(c0402,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(c0603,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(c0805,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(c1206,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(c1210,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(c1808,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(c1812,session,partSubclass,pcbaItem);
				csvFileContent += calculateTotalCnt(c2220,session,partSubclass,pcbaItem);
				csvFileContent += ",,,,,,,,,\n";
			}
			//rank 2 - Resistor and Capacitor
			//output to wiki
			ret += updateEIMEBomToWiki(mfrLocation);
			//output file
			String csvlFileName = modelName;
			csvlFileName = csvlFileName.replace("/", "_");
			//String csvlFile = "/var/www/files/Duke/Bot_Report_StiEimeBom4PEP/"+csvlFileName+".csv";
			String csvlFile = "/var/www/files/" + csvlFileName + ".csv";
			File newFile = new File(csvlFile);
			BufferedWriter writer = new BufferedWriter(new FileWriter(newFile));
			writer.write (csvFileContent);
			writer.close();
			ret = csvlFileName + ".csv";
			//ret = "File Created: "+csvlFile;
		}
		catch (APIException e) {e.printStackTrace(); ret = "APIException";}
		catch (Exception    e) {e.printStackTrace(); ret = "Exception";}
		finally {session.close();}
		
		return ret;
	}
	private String calculateTotalCnt(ArrayList<String> itemNos, IAgileSession session, IAgileClass partSubclass, IItem pcbaItem) throws APIException {
		if (itemNos.isEmpty()) return "";
		//System.out.println(itemNos);
		ArrayList<ArrayList<String>> mfrTableInfo = new ArrayList<ArrayList<String>>();
		double totalCnt = 0.0;
		IItem firstItem = null;
		for(int i=0;i<itemNos.size();i++){
			String itemNo = itemNos.get(i);
			IItem item = (IItem) session.getObject(partSubclass, itemNo);
			if (item==null || item.isDeleted()) {continue;}
			if (firstItem==null) firstItem = item;
			mfrTableInfo.addAll(getMfrTableInfo(item));
			totalQty = 0.0;
			IterateCalculateBomQty(pcbaItem, itemNo, 1.0);
			if (totalQty == 0.0) continue;
			totalCnt = totalCnt + totalQty;
		}
		
		return createCSVRows(firstItem,totalCnt,"2", mfrTableInfo);
	}
	private String updateEIMEBomToWiki(String mfrLocation) {
		String ret = "";
		wikiContent = "{{CreateEIMEBOM|Location="+mfrLocation+"|BOM=\n"
				+ "<!-------------------------------- BOM List for the EIME calculation --------------------------------\n"
				+ "BOM rank\tArticle number\tqty\tUM\tCountry  -->\n"
				+ wikiContent
				+ "}}\n";
		try {
			//System.out.println(wikiPageName);
			//System.out.println(wikiContent);
			TestWiki wiki = new TestWiki();
			wiki.updateWiki(wikiPageName, wikiContent);
		}catch (Exception    e) {e.printStackTrace(); ret = "Exception";}
		return ret;
	}
	private boolean isSkipPartType(String itemType) throws APIException {
		if (itemType.equals("Calibration Tool")) return true;
		if (itemType.equals("Power Tool")) return true;
		if (itemType.equals("Firmware")) return true;
		if (itemType.equals("Main Firmware")) return true;
		
		if (itemType.equals("RIN Document")) return true;
		if (itemType.equals("Artwork")) return true;
		if (itemType.equals("Drawing")) return true;
		//if (itemType.equals("Drawing ERP")) return true;
		
		if (itemType.equals("ICP")) return true;
		if (itemType.equals("Main Unit")) return true;
		if (itemType.equals("Main Unit Sub Assembly")) return true;
		if (itemType.equals("Module")) return true;
		if (itemType.equals("Phantom BOM")) return true;
		if (itemType.equals("RAR ENA")) return true;
		//if (itemType.equals("")) return true;
		return false;
	}
	/*
	private String createCSVRows(IItem item) throws APIException {
		String ret="";
		String partNo   = getAttributeValue(item, TitleBlock_PartNumber);
		String partType = getAttributeValue(item, TitleBlock_PartType);
		String partDesc = getAttributeValue(item, TitleBlock_Description);
		ArrayList<ArrayList<String>> mfrTableInfo = getMfrTableInfo(item);
		if (mfrTableInfo.isEmpty()) {
			ret += "\""+partType+"\",";
			ret += "\""+partNo+"\",";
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
	}*/
	private String createCSVRows(IItem item, double qty, String bomRank, ArrayList<ArrayList<String>> mfrTableInfo) throws APIException {
		String ret="";
		String partNo   = getAttributeValue(item, TitleBlock_PartNumber);
		String partType = getAttributeValue(item, TitleBlock_PartType);
		String partDesc = getAttributeValue(item, TitleBlock_Description);
		String partUM = getAttributeValue(item, PageTwo_UM);
		String partBOM = "Yes";
		ITable bomTable = item.getTable(ItemConstants.TABLE_BOM);
		if (bomTable.isEmpty()) partBOM = "No";
		String mfrCountryArea = "";
		if (mfrTableInfo.isEmpty()) {
			ret += "\""+bomRank+"\",";
			ret += "\""+partNo+"\",";
			ret += "\""+convertDoubleToStringWoZero(qty)+"\",";
			ret += "\""+partUM+"\",";
			ret += "\""+partType+"\",";
			ret += "\""+partBOM+"\",";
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
				ret += "\""+bomRank+"\",";
				ret += "\""+partNo+"\",";
				ret += "\""+convertDoubleToStringWoZero(qty)+"\",";
				ret += "\""+partUM+"\",";
				ret += "\""+partType+"\",";
				ret += "\""+partBOM+"\",";
				ret += "\""+partDesc+"\",";
				ret += "\""+mfrTableRow.get(0)+"\",";//mfr Name
				ret += "\""+mfrTableRow.get(1)+"\",";//mfr Part Number
				ret += "\""+mfrTableRow.get(2)+"\",";//mfr.City
				ret += "\""+mfrTableRow.get(3)+"\",";//mfr.Country/Area
				ret += "\n";
				
				if (mfrTableRow.get(3).isEmpty()) continue;
				if (mfrCountryArea.contains(mfrTableRow.get(3))) continue;
				if (mfrCountryArea.isEmpty()) mfrCountryArea += mfrTableRow.get(3);
				else mfrCountryArea += ","+mfrTableRow.get(3);
			}
		}
		wikiContent +=bomRank+"\t"+partNo+"\t"+convertDoubleToStringWoZero(qty)+"\t"+partUM+"\t"+mfrCountryArea+"\n";
		return ret;
	}
	private String createCSVRows(IItem item, double qty, String bomRank) throws APIException {
		String ret="";
		String partNo   = getAttributeValue(item, TitleBlock_PartNumber);
		String partType = getAttributeValue(item, TitleBlock_PartType);
		String partDesc = getAttributeValue(item, TitleBlock_Description);
		String partUM = getAttributeValue(item, PageTwo_UM);
		String partBOM = "Yes";
		ITable bomTable = item.getTable(ItemConstants.TABLE_BOM);
		if (bomTable.isEmpty()) partBOM = "No";
		ArrayList<ArrayList<String>> mfrTableInfo = getMfrTableInfo(item);
		//ArrayList<ArrayList<String>> mfrTableInfo = new ArrayList<ArrayList<String>>();
		String mfrCountryArea = "";
		if (mfrTableInfo.isEmpty()) {
			ret += "\""+bomRank+"\",";
			ret += "\""+partNo+"\",";
			ret += "\""+convertDoubleToStringWoZero(qty)+"\",";
			ret += "\""+partUM+"\",";
			ret += "\""+partType+"\",";
			ret += "\""+partBOM+"\",";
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
				ret += "\""+bomRank+"\",";
				ret += "\""+partNo+"\",";
				ret += "\""+convertDoubleToStringWoZero(qty)+"\",";
				ret += "\""+partUM+"\",";
				ret += "\""+partType+"\",";
				ret += "\""+partBOM+"\",";
				ret += "\""+partDesc+"\",";
				ret += "\""+mfrTableRow.get(0)+"\",";//mfr Name
				ret += "\""+mfrTableRow.get(1)+"\",";//mfr Part Number
				ret += "\""+mfrTableRow.get(2)+"\",";//mfr.City
				ret += "\""+mfrTableRow.get(3)+"\",";//mfr.Country/Area
				ret += "\n";
				
				if (mfrTableRow.get(3).isEmpty()) continue;
				if (mfrCountryArea.contains(mfrTableRow.get(3))) continue;
				if (mfrCountryArea.isEmpty()) mfrCountryArea += mfrTableRow.get(3);
				else mfrCountryArea += ","+mfrTableRow.get(3);
			}
		}
		wikiContent +=bomRank+"\t"+partNo+"\t"+convertDoubleToStringWoZero(qty)+"\t"+partUM+"\t"+mfrCountryArea+"\n";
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
            //calculate main only
            if (skipSubstitute) {
            	String bomSubstitute = "";
                if (row.getCell(BOM_Substitute).getValue()!=null) bomSubstitute = row.getCell(BOM_Substitute).getValue().toString();
                if (!bomSubstitute.equals("0.0")) continue;
            }
            String bomItemNo = row.getCell(BOM_ItemNo).toString();
            if (!bomItemNos.contains(bomItemNo)) bomItemNos.add(bomItemNo);
            IterateFindBomItemNos((IItem)row.getReferent());
        }
	}/*
	private void IterateFindBomItemNos(IItem item, String stopPartType) throws APIException {
		Iterator bom = item.getTable(ItemConstants.TABLE_BOM).iterator();
        while (bom.hasNext()) {
            IRow row = (IRow)bom.next();
            //calculate main only
            if (skipSubstitute) {
            	String bomSubstitute = "";
                if (row.getCell(BOM_Substitute).getValue()!=null) bomSubstitute = row.getCell(BOM_Substitute).getValue().toString();
                if (!bomSubstitute.equals("0.0")) continue;
            }
            String bomItemNo = row.getCell(BOM_ItemNo).toString();
            if (!bomItemNos.contains(bomItemNo)) bomItemNos.add(bomItemNo);
            String bomItemType = row.getCell(BOM_ItemType).toString();
            if (bomItemType.equals(stopPartType)) continue;
            IterateFindBomItemNos((IItem)row.getReferent(), stopPartType);
        }
	}*/
	private void IterateFindBomItemNos(IItem item, ArrayList<String> rank2PartTypes) throws APIException {
		Iterator bom = item.getTable(ItemConstants.TABLE_BOM).iterator();
        while (bom.hasNext()) {
            IRow row = (IRow)bom.next();
            //calculate main only
            if (skipSubstitute) {
            	String bomSubstitute = "";
                if (row.getCell(BOM_Substitute).getValue()!=null) bomSubstitute = row.getCell(BOM_Substitute).getValue().toString();
                if (!bomSubstitute.equals("0.0")) continue;
            }
            String bomItemNo = row.getCell(BOM_ItemNo).toString();
            if (!bomItemNos.contains(bomItemNo)) bomItemNos.add(bomItemNo);
            String bomItemType = row.getCell(BOM_ItemType).toString();
            if (rank2PartTypes.contains(bomItemType)) continue;
            IterateFindBomItemNos((IItem)row.getReferent(), rank2PartTypes);
        }
	}
	private void IterateCalculateBomQty(IItem item, String foundItemNo, double upLevelQty) throws APIException {
		Iterator bom = item.getTable(ItemConstants.TABLE_BOM).iterator();
        while (bom.hasNext()) {
            IRow row = (IRow)bom.next();
            //calculate main only
            if (skipSubstitute) {
            	String bomSubstitute = "";
                if (row.getCell(BOM_Substitute).getValue()!=null) bomSubstitute = row.getCell(BOM_Substitute).getValue().toString();
                if (!bomSubstitute.equals("0.0")) continue;
            }
            //get Qty
            String bomQty = "0.0";
            if (row.getCell(BOM_Qty).getValue()!=null) bomQty = row.getCell(BOM_Qty).getValue().toString();
            double qty = Double.parseDouble(bomQty);
            qty = upLevelQty * qty;
            String bomItemNo = row.getCell(BOM_ItemNo).toString();
            if (foundItemNo.equals(bomItemNo)){
            	totalQty = totalQty + qty;
            	//System.out.println(item.getName()+" => "+bomItemNo+" => "+qty);
            }
            IterateCalculateBomQty((IItem)row.getReferent(), foundItemNo, qty);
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
	private String convertDoubleToStringWoZero(double d)
	{
	    if(d == (long) d)
	        return String.format("%d",(long)d);
	    else
	        return String.format("%s",d);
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
