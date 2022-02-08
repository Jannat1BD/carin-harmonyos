//document.body.style.backgroundColor = 'red';



function endChallenge()
{
    sendText()
}

function bothFibers()
{
    sendVal("activity","bothActivity")
}

function slowFibers()
{
	sendVal("activity","lowActivity")
}

function fastFibers()
{
	sendVal("activity","highActivity")
}

function setPro()
{
    window.webkit.messageHandlers.test.postMessage({name:"test", cmd:"selected pro"});
}

function setMini()
{
    window.webkit.messageHandlers.test.postMessage({name:"test", cmd:"selected mini"});
}


function setProgress(txt)
{
    var elemx = document.getElementById("progressbar");
    //var strs = txt.split('%')
    var num = parseInt(txt)
    elemx.value = num;
    var elemy = document.getElementById("percTxt")
    elemy.innerText =  txt + "%"
	console.log("seting progress " + txt)
}

function enableChallengeButton()
{
    var elemx = document.getElementById("start");
    elemx.disabled = false;
    elemx.style.background='#15B4B0'
    elemx.style.bordercolor='#15B4B0'
	console.log("enable challenge button")
}

function disableChallengeButton()
{
    var elemx = document.getElementById("start");
    elemx.disabled = true;
    elemStart.style.background='grey';

}


/* ------------------   android only ------------------ */


 webSocket = new WebSocket("ws://localhost:8080"); 
  webSocket.onopen = function (event) {
  //webSocket.send("Here's some text that the server is urgently awaiting!");
  console.log("webSocket open !")
};

 var elem = document.getElementById("progressbar");
 elem.value = 0;
 var elem2 = document.getElementById("percTxt");
 elem2.innerText = "0%"
 var elemStart = document.getElementById("start");
 elemStart.disabled = true;
 elemStart.style.background='grey';
 elemStart.style.borderColor='white';
 
 function goBack() {
  sendText()
}

 // Send text to all users through the server
function sendText() {
  // Construct a msg object containing the data the server needs to process the message from the chat client.
  var msg = {
    type: "action",
    text: "button_pressed",
  };

  // Send the msg object as a JSON-formatted string.
  Android.setAction(JSON.stringify(msg))
 // webSocket.send(JSON.stringify(msg));
  
} 

function startChallenge() {
  sendText();
}

    webSocket.onmessage = function (event) {
        console.log(event.data);
		var obj = JSON.parse(event.data);
		if (typeof obj.progress != 'undefined') {
		
			var txt = obj.progress;
			var integer = parseInt(txt, 10);
			elem.value = integer;
			elem2.innerText = txt + '%'
		}
		if (typeof obj.activateButton != 'undefined') {
		    var txt = obj.activateButton;
			if (txt == 'true')
			{
				elemStart.disabled = false;
				elemStart.style.background='#15B4B0';
				elemStart.style.bordercolor='#15B4B0';
			}
			else
			{
				elemStart.disabled = true;
				elemStart.style.background='grey';
				elemStart.style.borderColor='white';
			}
		}
    }



async function sendVal(id,value) {
  // Construct a msg object containing the data the server needs to process the message from the chat client.
  var msg = {
    type: "action",
    text: id,
	value: value
  };

  // Send the msg object as a JSON-formatted string.
  webSocket.send(JSON.stringify(msg));
  
}   




