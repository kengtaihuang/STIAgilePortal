package com;

import java.util.Properties;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.BodyPart;
import javax.mail.Multipart;
import javax.mail.Message.RecipientType;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMultipart;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;

import java.net.*;
import java.io.*;
import java.util.*;

public class SendMail {

    private String from;
    private String to;
    private String subject;
    private String text;
    private static String mailFrom = getJBossProperty("px_etobto.email.from");
	private static String mailTo = getJBossProperty("px_etobto.email.to");
	
    public SendMail(String from, String to, String subject, String text){
	this.from = from;
	this.to = to;
	this.subject = subject;
	this.text = text;
    }

    public static void sendMail(String subject, String text)
    {
		SendMail sm = new SendMail(mailFrom,mailTo,subject,text);
		//SendMail sm = new SendMail(System.getProperty("px_etobto.email.from"),System.getProperty("px_etobto.email.to"),subject,text);
		sm.send();
    }
    
    public void send(){
	
	Properties props = new Properties();
	props.put("mail.smtp.host", "ram-smtp.raritan.com");
	props.put("mail.smtp.port", "25");

	Session mailSession = Session.getDefaultInstance(props);
	MimeMessage simpleMessage = new MimeMessage(mailSession);
	
	InternetAddress fromAddress = null;
	InternetAddress toAddress = null;
	try {
	    fromAddress = new InternetAddress(from);
	    toAddress = new InternetAddress(to);
	} catch (AddressException e) {
	    // TODO Auto-generated catch block
	    e.printStackTrace();
	}
	
	try {
	    simpleMessage.setFrom(fromAddress);
	    simpleMessage.addRecipient(RecipientType.TO, toAddress);
	    simpleMessage.setSubject(subject);
	    simpleMessage.setText(text);
	    
	    Transport.send(simpleMessage);	    
	} catch (MessagingException e) {
	    // TODO Auto-generated catch block
	    e.printStackTrace();
	}	
    }
	public void sendWithAttachment(String filename){
		
		Properties props = new Properties();
		props.put("mail.smtp.host", "ram-smtp.raritan.com");
		props.put("mail.smtp.port", "25");

		Session mailSession = Session.getDefaultInstance(props);
		MimeMessage simpleMessage = new MimeMessage(mailSession);
		
		InternetAddress fromAddress = null;
		InternetAddress toAddress = null;
		try {
		    fromAddress = new InternetAddress(from);
		    toAddress = new InternetAddress(to);
		} catch (AddressException e) {
		    // TODO Auto-generated catch block
		    e.printStackTrace();
		}
		
		try {
		    simpleMessage.setFrom(fromAddress);
		    simpleMessage.addRecipient(RecipientType.TO, toAddress);
		    simpleMessage.setSubject(subject);
		    //simpleMessage.setText(text);
		    // Create the message part
	        BodyPart messageBodyPart = new MimeBodyPart();
	        // Now set the actual message
	        messageBodyPart.setText(text);
	        // Create a multipar message
	        Multipart multipart = new MimeMultipart();
	        // Set text message part
	        multipart.addBodyPart(messageBodyPart);
	        // Part two is attachment
	        messageBodyPart = new MimeBodyPart();
	        DataSource source = new FileDataSource(filename);
	        messageBodyPart.setDataHandler(new DataHandler(source));
			if(filename.indexOf("/")>0)
				messageBodyPart.setFileName(filename.substring(filename.lastIndexOf("/")+1, filename.length()));
			else
				messageBodyPart.setFileName(filename);
	        multipart.addBodyPart(messageBodyPart);
	        // Send the complete message parts
	        simpleMessage.setContent(multipart);
	        
		    Transport.send(simpleMessage);	    
		} catch (MessagingException e) {
		    // TODO Auto-generated catch block
		    e.printStackTrace();
		}	
    }
	public static void sendMailTo(String from, String to, String subject, String text)
    {
		SendMail sm = new SendMail(from,to,subject,text);
		sm.send();

    }
	private static String getJBossProperty(String str){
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

