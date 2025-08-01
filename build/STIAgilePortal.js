var domain_init = window.location.href;
var domain = "";
var params = window.location.search;
var op = "";
var user = "";
var pwd = "";
var appID = "";
var head = "Qwe@246";

function init(){
	domain = domain_init.substr(0,domain_init.lastIndexOf("/"));	
}

function logo(){
	document.write("<img border=\"0\" src=\"" + domain +  "/images/LegrandLogoA.jpg\" alt=\"logo,Legrand\" style=\"float:left;display:inline;width:235px;height:67px;\"/>");
}
function plmSite(){
	document.write("<label>STI Agile Portal</label>");
}
function plmSite1(){
	document.write("<label>STI ECO ECN CM Acknowledgement</label>");
}
function plmSite2(){
	document.write("<label>STI Export Bom Mfr 4 PEP</label>");
}
function plmSite3(){
	document.write("<label>STI EIME BOM Wiki Tool</label>");
}
function loaderImage(){
	document.write("<img src=\"loader.gif\"/>");
	//document.write("<img src=\"" + domain +  "/images/loader.gif\" style=\"display:inline;\"/>");
}
function procLogin(){

	showLoader();	
	
	op = "sti_plm_get_login_data";
	var getData = {"op":op, 
				   "username":user,
                   "password":pwd};
	domain = domain_init.substr(0,domain_init.lastIndexOf("/"));
	var url = domain + "/stiagileportalservlet";
	$.ajax({                     
		type: "POST",                     
		url: url,  
		cache: false,                     
		data: getData,
		dataType: "text",
		success: onGetSuccess_login,                     
		error: onGetError_login                 
	});                    					
	return false;
}
function onGetSuccess_login(data, status)         
{	
	hideLoader();
	
    if(data.indexOf("sti_plm_get_login_data")){
        var dep_num = data.substring(data.indexOf("<Data>")+6, data.indexOf("</Data>"))
        if(dep_num=="4"){
           if(appID=="loginbt1"){
                pwd = head + $("#pwd1").val();
                var pwdhex = getStringToHex(pwd);
                location.href = domain + "/AgileECOECNCMAcknowledgement.htm?" + user + ";" + pwdhex;
            }  
			if(appID=="loginbt2"){
                pwd = head + $("#pwd2").val();
                var pwdhex = getStringToHex(pwd);
                location.href = domain + "/AgileExportBomMfr4PEP.htm?" + user + ";" + pwdhex;
            }
			if(appID=="loginbt3"){
                pwd = head + $("#pwd3").val();
                var pwdhex = getStringToHex(pwd);
                location.href = domain + "/AgileEIMEBOMWiki.htm?" + user + ";" + pwdhex;
            }
        }
        else{
			alert("You can not proceed this function");                      
        }   
        
        //alert("dep_num:" + dep_num);    
    }
    //alert("appID:" + appID  + " Response:" + data);

}
function onGetError_login(data, status)         
{    
	hideLoader();		
	// handle an error 
    alert("ERROR");
}

function getStringToHex(str){
    var hex;
    var i;
    var result = "";
    for (i=0; i<str.length; i++) {
        hex = str.charCodeAt(i).toString(16);
        result += ("000"+hex).slice(-4);
    }
    return result;
}

function getHexToString(str){
    var j;
    var hexes = str.match(/.{1,4}/g) || [];
    var back = "";
    for(j = 0; j<hexes.length; j++) {
        back += String.fromCharCode(parseInt(hexes[j], 16));
    }

    return back;
}
function showLoader(){
    $("#loading").show();
    return false; 	
}
function hideLoader(){
    $("#loading").hide();
    return false; 	
}
$(document).ready(function() 
{		
	$("#loginbt1").click(function(){
		appID = "loginbt1";
        user = $("#user1").val();
        pwd = $("#pwd1").val();
        
		if(user=="alaw"){
			procLogin();
			return false; 
		}			
        if(pwd==""){
            alert("Wrong password. Please try again","Error");
		}
		else{
			procLogin();
		}					
        
        return false; 					
	});	
	$("#loginbt2").click(function(){
		appID = "loginbt2";
        user = $("#user2").val();
        pwd = $("#pwd2").val();
        if((user=="vcombs")||(user=="jmcguire")||(user=="epicton")||(user=="nicole.gill")){
			procLogin();
			return false; 
		}		
        if(pwd==""){
            alert("Wrong password. Please try again","Error");
		}
		else{
			procLogin();
		}					
        
        return false; 					
	});
	$("#loginbt3").click(function(){
		appID = "loginbt3";
        user = $("#user3").val();
        pwd = $("#pwd3").val();
        if((user=="vcombs")||(user=="jmcguire")||(user=="epicton")||(user=="nicole.gill")){
			procLogin();
			return false; 
		}		
        if(pwd==""){
            alert("Wrong password. Please try again","Error");
		}
		else{
			procLogin();
		}					
        
        return false; 					
	});
	
});