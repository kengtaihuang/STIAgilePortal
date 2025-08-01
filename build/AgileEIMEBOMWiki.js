var domain_init = window.location.href;
var domain = "";
var params = window.location.search;
var mID = params.substring(1,params.length);
var op = "";
var user = "";
var pwd = "agile";
var head = "Qwe@246";
var appID = "";
var createType = "one";
var authorization = "YU54OHA3SVZBM2xrSWlFVTpmRzRuTVRuaFpSZEVVbHZu";

function getHexToString(str){
    var j;
    var hexes = str.match(/.{1,4}/g) || [];
    var back = "";
    for(j = 0; j<hexes.length; j++) {
        back += String.fromCharCode(parseInt(hexes[j], 16));
    }

    return back;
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

function init(){
	domain = domain_init.substr(0,domain_init.lastIndexOf("/"));
    user = mID.substring(0, mID.indexOf(";"));
    pwd = mID.substring(mID.indexOf(";")+1,mID.length);
    var pwdback = getHexToString(pwd);
    var pwdneed = pwdback.substr(pwdback.indexOf(head) + head.length);
    pwd = pwdneed;    
    //alert("user:" + user + " pwd=" + pwd, "Error");
}

function logo(){
	document.write("<img border=\"0\" src=\"" + domain +  "/images/LegrandLogoA.jpg\" alt=\"logo,Legrand\" style=\"float:left;display:inline;width:235px;height:67px;\"/>");
}
function loaderImage(){
	document.write("<img src=\"loader.gif\"/>");
	//document.write("<img src=\"" + domain +  "/images/loader.gif\" style=\"display:inline;\"/>");
}
function plmSite(){
	document.write("<label>STI EIME BOM Wiki Tool</label>");
}
function getStringByTag(strTmp, strS, strE){
	var len = strS.length;
	var rStr = strTmp.substring(strTmp.indexOf(strS)+len,strTmp.indexOf(strE));
	return rStr;
}

function procGetQuery(data){
		
	showLoader();	
	
	op = "sti_get_eime_bom_4_PEP_csv_query";
	var authhex = getStringToHex(authorization);
    var pwdhex = getStringToHex(head + pwd);
	var getData = {"op":op, 
				   "items":data,
                   "authorization":authhex,
                   "user":user,
                   "pwd":pwdhex};
    
	var url = domain + "/stiagileportalservlet";
    
	$.ajax({                     
		type: "POST",                     
		url: url,  
		cache: false,                     
		data: getData,
		dataType: "text",
		success: onGetSuccess,                     
		error: onGetError                 
	});                    					
	return false;
}

function onGetSuccess(data, status)         
{	
    var response = "";
	
	hideLoader();
	
	if(data.indexOf("sti_get_eime_bom_4_PEP_csv_query")>-1){
        var partNo = $("#partNo").val();
		response = data.substring(data.indexOf("<Data>")+6, data.indexOf("</Data>"))
		
        if(response.indexOf(".csv")>-1){
            //var urldomain = domain.substr(0,domain.indexOf("com")+3);
            //$("#inform").val("Open File " + response);
            //window.open(urldomain + "/files/" + response);
			$("#inform").val("Done for updating EIME BOM to Wiki, please visit http://rdserver.raritan.com/index.php?title=EIME_BOM/" + partNo);	
			alert("Done for updating EIME BOM to Wiki"); 						
        }
        else{
            alert("Error:" + response); 
            $("#inform").val("Error:" + response);
        }
             
        return false;
        //alert("Response:" + Response);    
    }
}
function onGetError(data, status)         
{             
	hideLoader();
	// handle an error 
    alert("ERROR");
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
    $("#backbn").click(function(){
        //alert(domain + "/AgilePortal.htm");
		location.href = domain + "/STIAgilePortal.htm";
		return false; 					
	});	
    
    $("#submit").click(function(){
        var partNo = $("#partNo").val();
		if(partNo==""){
            alert("Wrong 3rd item number. Please try again","Error");
			return false; 
		}		
		//alert(date);        
        procGetQuery(partNo);
       					
	});
    
	
});