package com;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.agile.api.APIException;
import com.mashape.unirest.http.HttpResponse;
import com.mashape.unirest.http.Unirest;
import com.mashape.unirest.http.JsonNode;
import com.mashape.unirest.http.exceptions.UnirestException;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.json.JSONArray;
import org.json.JSONObject;

public class WikiApi {
	private String apiUrl = "";
	private final int requestPerSecond = 15;
	private int requestCount = 0;
	private long limitStartTime = System.currentTimeMillis();
	//constructor => ip or name
	public WikiApi(String wikiServerIp) {
		this.apiUrl = "https://"+wikiServerIp+"/api.php";
	};
	public static final String [] FILE_HEADER_MAPPING_OF_CLOSED_PROJECT = {
		"Long Part Number",//0
		"BOM Part Number",//1
		"Description",//2
		"Lifecycle Phase",//3
		"Rev",//4
		"New Rev",//5
		
	};
	
	public static void main(String[] args) {
		try {
			//WikiApi bot = new WikiApi("rdserver.raritan.com");
			//ArrayList<String> desc =bot.getPropertyStringOfWikiPage("Part Type - Main Unit","Additional List");
			//System.out.println(desc);
			
			//ArrayList<String> plugType = bot.getPropertyLinkOfWikiPage("PX2-1935YV-E2F7N1V2","Plug Type");
			//System.out.println(plugType);
			
			//ArrayList<String> outletConfigurationPage = bot.getPropertyLinkOfWikiPage("PX2-1935YV-E2F7N1V2","Outlet Configuration Page");
			//System.out.println(outletConfigurationPage);
			/*String out = "";
			int c = 0;
			for (int i=0;i<100000;i++){
				String sequencialNumber = String.format("%05d",i);
        		String ena13 = "0785813"+sequencialNumber+calculateEAN13Checksum("0785813"+sequencialNumber);
        		if (!isValidEAN13(ena13)) {
					System.out.println(ena13);
					c=c+1;
				}
				else {
					out += ena13+"\n";
				}
			}
			System.out.println(c);
			File logFile=new File("D://PLM/ToolsOutputFiles/allRaritanEAN13.txt");
	        BufferedWriter writer = new BufferedWriter(new FileWriter(logFile));
			writer.write (out);
			writer.close();*/
			
			ArrayList<ArrayList<String>> data = getCSVFileContent("D:////PLM//ToolsInputFiles//ean13.csv",FILE_HEADER_MAPPING_OF_CLOSED_PROJECT);
			int c = 0;
			String out = "";
			for (int r=0;r<data.size();r++){
				ArrayList<String> row = data.get(r);
				String ena13 = row.get(5).trim();
				if (!isValidEAN13(ena13)) {
					System.out.println(ena13);
					c=c+1;
				}
				else {
					out += ena13+"\n";
				}
			}
			System.out.println(data.size());
			System.out.println(c);
			File logFile=new File("D://PLM/ToolsOutputFiles/existingEAN13.txt");
	        BufferedWriter writer = new BufferedWriter(new FileWriter(logFile));
			writer.write (out);
			writer.close();
			
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
	
	private static ArrayList<ArrayList<String>> getCSVFileContent(String fileName, String[] headers){
		ArrayList<ArrayList<String>> ret = new ArrayList<ArrayList<String>>();
		FileReader fileReader = null;
	    CSVParser csvFileParser = null;
	    try{
	    	CSVFormat csvFileFormat = CSVFormat.DEFAULT.withHeader(headers);
	        fileReader = new FileReader(fileName);
	        csvFileParser = new CSVParser(fileReader, csvFileFormat);
	        List csvRecords = csvFileParser.getRecords();
	        for (int i = 1; i < csvRecords.size(); i++) {
	        	CSVRecord record = (CSVRecord)csvRecords.get(i);
	            ArrayList<String> tmp = new ArrayList<String>();
	            for (int j=0;j<headers.length;j++){
	            	tmp.add(record.get(headers[j]).trim());
	            }
	            ret.add(tmp);
	        }
	    }catch (Exception e){
	    	e.printStackTrace();
	    } finally {
	        try {
	        	fileReader.close();
	            csvFileParser.close();
	        } catch (IOException e) {
	            System.out.println("Error while closing fileReader/csvFileParser !!!");
	            e.printStackTrace();
	        }
	    }
	    return ret;
	}
	private static boolean isValidEAN13(String ean13Code) throws APIException {
    	if (ean13Code.length()!=13) {System.out.println("1");return false;}
    	if (!ean13Code.matches("\\d{13}")) {System.out.println("2");return false;}
    	String checkSum = calculateEAN13Checksum(ean13Code.substring(0, 12));
    	if (!checkSum.equals(ean13Code.substring(12, 13))) {System.out.println("3");System.out.println(checkSum);System.out.println(ean13Code.substring(12, 13));return false;}
    	return true;
    }
	private static String calculateEAN13Checksum(String ean13CodeWithoutCS) throws APIException {
    	String ret = "";
    	//checksum odd bytes are counting from the right
    	//reverse ean13CodeWithoutCS to reverse index
    	//refer to https://en.wikipedia.org/wiki/Check_digit#UPC
    	//check valid https://www.gs1.org/services/check-digit-calculator
    	//check valid by GTIN-13  https://www.gs1us.org/tools/check-digit-calculator
    	StringBuilder sb=new StringBuilder(ean13CodeWithoutCS);
    	sb.reverse();
    	String reversedEan13CodeWithoutCS = sb.toString();
    	//-----------------------------------------------------
    	int numbers[]={0,0,0,0,0,0,0,0,0,0,0,0};
    	int odd = 0;
		int even = 0;
		for(int i=0;i<reversedEan13CodeWithoutCS.length();i++){
			numbers[i]=Integer.valueOf(reversedEan13CodeWithoutCS.substring(i, i+1));
			if (i%2==0) odd += numbers[i];
			else even += numbers[i];
		}
		//System.out.println(odd);
		//System.out.println(even);
		int total = odd*3 + even;
		int checksum = total%10;
		if (checksum!=0) checksum = 10 - checksum;
		ret = String.valueOf(checksum);
		if (ret.length()!=1) return "";
		return ret;
    }
	public ArrayList<String> queryKeysOfTable(String queryStatement) {
		ArrayList<String> ret = new ArrayList<String>();
		try {
			JsonNode jsonNodeResult = wikiSemanticQuery("[["+queryStatement+"]]");
			if (jsonNodeResult == null) return ret;
			JSONObject res = jsonNodeResult.getObject();
			//System.out.println(res);
			JSONObject results = res.getJSONObject("query").getJSONObject("results");
			for (String key : results.keySet()) {
				ret.add(key);
			}
			
		} catch (Exception e) {
			//TODO: how we know empty array is really empty or exception
	        e.printStackTrace();
	    }
		return ret;
	}
	public ArrayList<String> getPropertyTimeOfWikiPage(String pageName, String property) {
		ArrayList<String> ret = new ArrayList<String>();
		try {
			String queryStatement = "[["+pageName+"]]|?"+property;
			JsonNode jsonNodeResult = wikiSemanticQuery(queryStatement);
			if (jsonNodeResult == null) return ret;
			JSONObject res = jsonNodeResult.getObject();
			//System.out.println(res);
			JSONArray results = res.getJSONObject("query").getJSONObject("results").getJSONObject(pageName).getJSONObject("printouts").getJSONArray(property);
			for (int i=0;i<results.length();i++){
				JSONObject result = results.getJSONObject(i);
				String date = result.getString("raw");
				if (date.contains("/")){//1/2019/1/13
					if (date.split("/").length==4) ret.add(date.substring(2));
				}
			}
		} catch (Exception e) {
			//TODO: how we know empty array is really empty or exception
	        e.printStackTrace();
	    }
		return ret;
	}
	public ArrayList<String> getPropertyLinkOfWikiPage(String pageName, String property) {
		ArrayList<String> ret = new ArrayList<String>();
		try {
			String queryStatement = "[["+pageName+"]]|?"+property;
			JsonNode jsonNodeResult = wikiSemanticQuery(queryStatement);
			if (jsonNodeResult == null) return ret;
			JSONObject res = jsonNodeResult.getObject();
			//System.out.println(res);
			JSONArray results = res.getJSONObject("query").getJSONObject("results").getJSONObject(pageName).getJSONObject("printouts").getJSONArray(property);
			for (int i=0;i<results.length();i++){
				JSONObject result = results.getJSONObject(i);
				ret.add(result.getString("fulltext"));
			}
		} catch (Exception e) {
			//TODO: how we know empty array is really empty or exception
	        e.printStackTrace();
	    }
		return ret;
	}
	public ArrayList<String> getPropertyStringOfWikiPage(String pageName, String property) {
		ArrayList<String> ret = new ArrayList<String>();
		try {
			String queryStatement = "[["+pageName+"]]|?"+property;
			JsonNode jsonNodeResult = wikiSemanticQuery(queryStatement);
			if (jsonNodeResult == null) return ret;
			JSONObject res = jsonNodeResult.getObject();
			//System.out.println(res);
			JSONArray results = res.getJSONObject("query").getJSONObject("results").getJSONObject(pageName).getJSONObject("printouts").getJSONArray(property);
			for (int i=0;i<results.length();i++){
				ret.add(results.getString(i));
			}
		} catch (Exception e) {
			//TODO: how we know empty array is really empty or exception
	        e.printStackTrace();
	    }
		return ret;
	}
	private JsonNode wikiSemanticQuery(String queryStatement) throws UnirestException, InterruptedException  {
		rateLimit();
		HttpResponse<JsonNode> response = Unirest.post(this.apiUrl)
				.header("Content-Type", "application/json")
				.queryString("action", "ask")
				.queryString("query", queryStatement)
				.queryString("format", "json")
				.asJson();
		String retryHeader = response.getHeaders().getFirst("Retry-After");

		if (response.getStatus() == 200) {
			return response.getBody();
		} else if (response.getStatus() == 429 && retryHeader != null) {
			Long waitSeconds = Long.valueOf(retryHeader);
			Thread.sleep(waitSeconds * 1000);
			return wikiSemanticQuery(queryStatement);
		} else {
			throw new IllegalArgumentException("No data at " + this.apiUrl);
		}
	}
	private void rateLimit() throws InterruptedException {
		requestCount++;
		if (requestCount == requestPerSecond) {
			long currentTime = System.currentTimeMillis();
			long diff = currentTime - limitStartTime;
			//if less than a second has passed then sleep for the remainder of the second
			if (diff < 1000) {
				Thread.sleep(1000 - diff);
			}
			//reset
			limitStartTime = System.currentTimeMillis();
			requestCount = 0;
		}
	}
}
